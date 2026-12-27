package com.example.ai

import com.example.data.model.EquipmentVariation
import com.example.data.model.Exercise
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.UUID

data class AiPlanExerciseSuggestion(
    val exerciseId: String,
    val exerciseName: String,
    val variation: EquipmentVariation,
    val sets: Int,
    val reps: Int,
    val weightKg: Double,
    val restSeconds: Int,
    val note: String
)

data class GeneratedPlanPreview(
    val name: String,
    val goal: String,
    val rationale: String,
    val exercises: List<AiPlanExerciseSuggestion>
)

data class AiPlanRequest(
    val goal: String,
    val splitFocus: String,
    val durationMinutes: Int,
    val extraNotes: String = ""
)

data class AiCoachMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val generatedPlan: GeneratedPlanPreview? = null,
    val savedPlanId: Long? = null,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class AiCoachUiState(
    val messages: List<AiCoachMessage> = emptyList(),
    val isStreaming: Boolean = false,
    val isGeneratingPlan: Boolean = false,
    val errorMessage: String? = null,
    val lastFailedPrompt: String? = null
)

internal data class AiGeneratedExerciseDto(
    val exerciseId: String? = null,
    val exerciseName: String? = null,
    val variation: String? = null,
    val sets: Int? = null,
    val reps: Int? = null,
    val suggestedWeightKg: Double? = null,
    val restSeconds: Int? = null,
    val note: String? = null
)

internal data class AiGeneratedPlanDto(
    val planName: String? = null,
    val planGoal: String? = null,
    val rationale: String? = null,
    val exercises: List<AiGeneratedExerciseDto>? = null
)

/**
 * Pure Kotlin JSON parser for structured Gemini workout plans using Moshi.
 * Validates every exercise against the user's real GymBro Room catalog.
 */
object AiPlanParser {

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val planAdapter by lazy {
        moshi.adapter(AiGeneratedPlanDto::class.java)
    }

    fun parseGeneratedPlan(
        jsonString: String,
        catalog: List<Exercise>
    ): GeneratedPlanPreview {
        val dto = planAdapter.fromJson(jsonString)
            ?: throw IllegalStateException("Kon het AI-trainingsschema niet verwerken.")

        val planName = dto.planName.orEmpty().trim()
            .ifBlank { "AI Trainingsschema" }
        val planGoal = dto.planGoal.orEmpty().trim()
            .ifBlank { "Persoonlijk schema afgestemd op jouw profiel" }
        val rationale = dto.rationale.orEmpty().trim()

        val byId = catalog.associateBy { it.id.lowercase() }
        val byName = catalog.associateBy { it.name.lowercase() }

        val suggestions = mutableListOf<AiPlanExerciseSuggestion>()
        dto.exercises.orEmpty().forEach { obj ->
            val rawId = obj.exerciseId.orEmpty().trim()
            val rawName = obj.exerciseName.orEmpty().trim()

            val matchedExercise = byId[rawId.lowercase()]
                ?: byName[rawName.lowercase()]
                ?: catalog.firstOrNull { ex ->
                    rawName.isNotBlank() &&
                        (ex.name.contains(rawName, ignoreCase = true) ||
                            rawName.contains(ex.name, ignoreCase = true))
                }
                ?: return@forEach

            val requestedVariation = parseVariation(obj.variation.orEmpty())
            val validVariation = matchedExercise.variations
                .firstOrNull { it.equipment == requestedVariation }?.equipment
                ?: matchedExercise.variations.firstOrNull()?.equipment
                ?: EquipmentVariation.DUMBBELL

            val sets = (obj.sets ?: 3).coerceIn(1, 10)
            val reps = (obj.reps ?: 10).coerceIn(1, 50)
            val restSeconds = (obj.restSeconds ?: 90).coerceIn(30, 300)
            val weightKg = (obj.suggestedWeightKg ?: 0.0)
                .takeIf { !it.isNaN() && !it.isInfinite() }
                ?.coerceIn(0.0, 300.0)
                ?: 0.0
            val note = obj.note.orEmpty().trim()

            // Avoid accidental duplicate exercise entries in the same generated workout
            if (suggestions.none { it.exerciseId == matchedExercise.id }) {
                suggestions.add(
                    AiPlanExerciseSuggestion(
                        exerciseId = matchedExercise.id,
                        exerciseName = matchedExercise.name,
                        variation = validVariation,
                        sets = sets,
                        reps = reps,
                        weightKg = weightKg,
                        restSeconds = restSeconds,
                        note = note
                    )
                )
            }
        }

        if (suggestions.isEmpty()) {
            throw IllegalStateException("Geen geldige oefeningen uit jouw GymBro-catalogus gevonden in het AI-voorstel.")
        }

        return GeneratedPlanPreview(
            name = planName,
            goal = planGoal,
            rationale = rationale,
            exercises = suggestions
        )
    }

    private fun parseVariation(raw: String): EquipmentVariation {
        val cleaned = raw.trim().uppercase()
        return EquipmentVariation.entries.firstOrNull {
            it.name == cleaned ||
                it.displayName.equals(raw.trim(), ignoreCase = true) ||
                it.shortLabel.equals(raw.trim(), ignoreCase = true)
        } ?: EquipmentVariation.DUMBBELL
    }
}
