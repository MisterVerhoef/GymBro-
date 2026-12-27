package com.example.ai

import android.util.Log
import com.example.data.model.Exercise
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutPlanWithItems
import com.example.data.model.WorkoutSessionSummary
import com.example.ui.MuscleVolumeSummary
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "GymBroAiService"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class GymBroAiService {

    private val coachSystemInstruction: Content = content {
        text(
            """
            Je bent de GymBro AI Coach: een deskundige, motiverende Nederlandse krachttrainings- en biomechanica-coach in de GymBro Android-app.
            Regels:
            - Antwoord altijd in helder, natuurlijk Nederlands.
            - Houd ALTIJD rekening met het profiel van de sporter: blessurezones, eigen blessurenotities, focus-spiergroepen, leeftijd, geslacht, gewicht, huidige schema's en weekvolume.
            - Vermijd risicovolle oefeningen voor actieve blessurezones of stel direct veilige alternatieven uit de GymBro-oefeningencatalogus voor.
            - Geef concrete, praktische antwoorden met korte alinea's en duidelijke opsommingstekens (geen overbodige opvulling).
            - Geef bij medische/acute pijnklachten altijd kort aan om bij aanhoudende pijn een fysiotherapeut of arts te raadplegen.
            """.trimIndent()
        )
    }

    private val workoutPlanSchema: Schema = Schema.obj(
        properties = mapOf(
            "planName" to Schema.string(description = "Korte, motiverende Nederlandse naam voor het trainingsschema"),
            "planGoal" to Schema.string(description = "Korte omschrijving van focus, split en trainingsdoel in het Nederlands"),
            "rationale" to Schema.string(description = "2-3 zinnen Nederlandse uitleg waarom dit schema past bij het profiel, blessures en focus-spiergroepen"),
            "exercises" to Schema.array(
                description = "Lijst van 4 tot 7 oefeningen die EXACT voorkomen in de opgegeven GymBro-catalogus",
                items = Schema.obj(
                    properties = mapOf(
                        "exerciseId" to Schema.string(description = "Exacte exerciseId uit de GymBro-catalogus"),
                        "exerciseName" to Schema.string(description = "Exacte naam van de oefening uit de GymBro-catalogus"),
                        "variation" to Schema.enumeration(
                            values = listOf("BARBELL", "DUMBBELL", "CABLE", "MACHINE", "KETTLEBELL", "BODYWEIGHT"),
                            description = "Materiaalvariatie die bij deze oefening past"
                        ),
                        "sets" to Schema.integer(description = "Aantal werksets tussen 2 en 6"),
                        "reps" to Schema.integer(description = "Aantal herhalingen per set tussen 5 en 20"),
                        "suggestedWeightKg" to Schema.double(description = "Startgewicht in kg (0.0 voor lichaamsgewicht)"),
                        "restSeconds" to Schema.integer(description = "Rusttijd in seconden (bijv. 60, 90, 120)"),
                        "note" to Schema.string(description = "Korte techniek- of veiligheidstip in het Nederlands")
                    ),
                    optionalProperties = listOf("suggestedWeightKg", "note")
                )
            )
        )
    )

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = coachSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createPlanModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = coachSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = workoutPlanSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    // Lazy initialization prevents Firebase.ai evaluation before App Check is configured in MainActivity.
    private val primaryChatModel by lazy {
        createChatModel(modelName = PRIMARY_MODEL_NAME, level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(modelName = FALLBACK_MODEL_NAME, level = ThinkingLevel.MINIMAL)
    }

    private val primaryPlanModel by lazy {
        createPlanModel(modelName = PRIMARY_MODEL_NAME, level = ThinkingLevel.LOW)
    }

    private val fallbackPlanModel by lazy {
        createPlanModel(modelName = FALLBACK_MODEL_NAME, level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun buildAthleteContextBlock(
        profile: UserProfile,
        plans: List<WorkoutPlanWithItems>,
        catalog: List<Exercise>,
        weeklyVolumes: List<MuscleVolumeSummary>,
        recentSessions: List<WorkoutSessionSummary>
    ): String = buildString {
        appendLine("=== SPORTERPROFIEL ===")
        appendLine("Geslacht: ${profile.gender.displayName}, Leeftijd: ${profile.age} jaar, Gewicht: ${profile.weightKg} kg")
        val injuriesText = if (profile.injuredZones.isEmpty()) {
            "Geen geselecteerde blessurezones"
        } else {
            profile.injuredZones.joinToString(", ") { it.displayName }
        }
        appendLine("Blessurezones: $injuriesText")
        if (profile.injuryNotes.isNotBlank()) {
            appendLine("Blessurenotitie sporter: ${profile.injuryNotes}")
        }
        val focusText = if (profile.focusMuscles.isEmpty()) {
            "Geen specifieke focus-spiergroepen"
        } else {
            profile.focusMuscles.joinToString(", ") { it.displayName }
        }
        appendLine("Focus-spiergroepen: $focusText")

        appendLine()
        appendLine("=== HUIDIGE TRAININGSSCHEMA'S (${plans.size}) ===")
        if (plans.isEmpty()) {
            appendLine("Nog geen schema's aangemaakt.")
        } else {
            plans.forEach { plan ->
                val itemsSummary = plan.items.joinToString("; ") { item ->
                    "${item.exercise.name} (${item.selectedVariation.shortLabel}) ${item.sets}x${item.reps} @ ${item.weightKg}kg"
                }
                appendLine("- ${plan.name} [${plan.goal}]: $itemsSummary")
            }
        }

        appendLine()
        appendLine("=== WEEKVOLUME PER SPIERGROEP (GEPLANDE SETS) ===")
        weeklyVolumes.forEach { vol ->
            val focusFlag = if (vol.isFocusMuscle) " [FOCUS]" else ""
            appendLine("- ${vol.muscle.displayName}$focusFlag: ${vol.plannedSets} sets/week")
        }

        appendLine()
        appendLine("=== RECENTE AFGERONDE WORKOUTS (${recentSessions.size}) ===")
        if (recentSessions.isEmpty()) {
            appendLine("Nog geen gelogde workouts.")
        } else {
            recentSessions.take(5).forEach { s ->
                appendLine("- ${s.planName}: ${s.totalCompletedSets} sets, ${s.totalVolumeKg.toInt()} kg totaalvolume")
            }
        }

        appendLine()
        appendLine("=== BESCHIKBARE GYMBRO OEFENINGENCATALOGUS ===")
        catalog.forEach { ex ->
            val vars = ex.variations.joinToString("/") { it.equipment.name }
            val risk = "${ex.overloadZone.displayName}(${ex.overloadLevel.name})"
            val lowBack = if (ex.isLowerBackFriendly) "onderrug-vriendelijk" else "belast onderrug"
            appendLine("- id=${ex.id} | naam=${ex.name} | primair=${ex.primaryMuscle.displayName} | risico=$risk | $lowBack | variaties=$vars")
        }
    }

    /**
     * Streams a multi-turn coaching reply while preserving full athlete context and failover.
     */
    suspend fun sendChatMessageStream(
        previousMessages: List<AiCoachMessage>,
        userMessage: String,
        athleteContextBlock: String,
        onStreamingText: (String) -> Unit
    ): String {
        // Keep history concise (last 10 completed turns) while anchoring the latest athlete context.
        val history = mutableListOf<Content>()
        history.add(
            content("user") {
                text("Hier zijn mijn actuele GymBro-gegevens als context voor dit gesprek:\n$athleteContextBlock")
            }
        )
        history.add(
            content("model") {
                text("Begrepen! Ik houd rekening met jouw profiel, blessures, focus-spiergroepen, schema's en oefeningencatalogus.")
            }
        )

        previousMessages
            .filter { !it.isStreaming && it.text.isNotBlank() }
            .takeLast(10)
            .forEach { msg ->
                history.add(
                    content(if (msg.isUser) "user" else "model") {
                        text(msg.text)
                    }
                )
            }

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = history.toList())
            val accumulated = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onStreamingText(accumulated.toString())
                }
            }
            accumulated.toString().trim()
        }
    }

    /**
     * Streams structured JSON matching [workoutPlanSchema] and parses it into a validated [GeneratedPlanPreview].
     */
    suspend fun generateStructuredPlan(
        request: AiPlanRequest,
        athleteContextBlock: String,
        catalog: List<Exercise>
    ): GeneratedPlanPreview {
        val prompt = buildString {
            appendLine("Maak een compleet, realistisch en blessureveilig GymBro trainingsschema in exact het gevraagde JSON-formaat.")
            appendLine("Doel: ${request.goal}")
            appendLine("Focus / Split: ${request.splitFocus}")
            appendLine("Gewenste trainingsduur: ~${request.durationMinutes} minuten")
            if (request.extraNotes.isNotBlank()) {
                appendLine("Extra wens van sporter: ${request.extraNotes}")
            }
            appendLine()
            appendLine("BELANGRIJKE EISEN:")
            appendLine("1. Kies 4 tot 6 oefeningen UITSLUITEND uit de GymBro oefeningencatalogus hieronder en gebruik de exacte exerciseId en exerciseName.")
            appendLine("2. Vermijd oefeningen met HOOG risico op de actieve blessurezones van de sporter; kies veilige alternatieven of stabiele variaties (zoals CABLE of MACHINE).")
            appendLine("3. Geef extra aandacht aan de focus-spiergroepen indien passend bij de gevraagde split.")
            appendLine()
            appendLine(athleteContextBlock)
        }

        val jsonString = runWithFallback(primaryPlanModel, fallbackPlanModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString().trim()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI Coach gaf een leeg antwoord terug. Probeer het opnieuw.")
        }

        return AiPlanParser.parseGeneratedPlan(jsonString = jsonString, catalog = catalog)
    }
}
