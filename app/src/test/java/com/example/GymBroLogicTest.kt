package com.example

import com.example.data.local.ExerciseCatalogSeeder
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.AnimationMotionType
import com.example.data.model.EquipmentVariation
import com.example.data.model.Exercise
import com.example.data.model.ExerciseVariationInfo
import com.example.data.model.Gender
import com.example.data.model.MuscleGroup
import com.example.data.model.OverloadRiskLevel
import com.example.data.model.OverloadZone
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutPlanItem
import com.example.data.model.WorkoutPlanWithItems
import com.example.ui.GymBroAnalytics
import com.example.ui.animation3d.Exercise3DKinematics
import com.example.ui.animation3d.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GymBroLogicTest {

    @Test
    fun `seeded exercise catalog covers all muscle groups with valid data`() {
        val exercises = ExerciseCatalogSeeder.buildDefaultExercises().map { it.toDomain() }
        assertTrue("Expected 100 exercises, found ${exercises.size}", exercises.size >= 100)

        val uniqueIds = exercises.map { it.id }.toSet()
        assertEquals("Exercise IDs must be unique", exercises.size, uniqueIds.size)

        listOf(
            "leg_extension",
            "leg_curl",
            "calf_raise",
            "hack_squat",
            "preacher_curl",
            "skull_crusher",
            "overhead_tricep_extension",
            "rear_delt_fly",
            "chest_supported_row",
            "glute_kickback",
            "pallof_press",
            "cable_chest_press",
            "single_arm_cable_lat_pulldown",
            "single_arm_cable_row",
            "cable_upright_row",
            "cable_y_raise",
            "bayesian_cable_curl",
            "cable_reverse_curl",
            "cable_tricep_kickback",
            "cable_pull_through",
            "cable_woodchopper",
            "machine_chest_press",
            "pendulum_squat",
            "belt_squat",
            "front_squat",
            "sumo_deadlift",
            "bulgarian_split_squat",
            "pendlay_row",
            "chin_up",
            "pistol_squat",
            "nordic_hamstring_curl",
            "farmers_walk",
            "turkish_get_up",
            "external_rotation",
            "bird_dog",
            "side_plank",
            "copenhagen_plank"
        ).forEach { expectedId ->
            assertTrue("Expected built-in exercise '$expectedId' in catalog", expectedId in uniqueIds)
        }

        EquipmentVariation.entries.forEach { equipment ->
            val count = exercises.count { ex -> ex.variations.any { it.equipment == equipment } }
            assertTrue("Expected at least 10 exercises for ${equipment.name}, found $count", count >= 10)
        }

        val representedMuscles = exercises.map { it.primaryMuscle }.toSet()
        assertEquals("All 8 muscle groups must have exercises", MuscleGroup.entries.toSet(), representedMuscles)

        exercises.forEach { exercise ->
            assertTrue("${exercise.id} must have name", exercise.name.isNotBlank())
            assertTrue("${exercise.id} must have overloadWarning", exercise.overloadWarning.isNotBlank())
            assertTrue("${exercise.id} must have safetyTip", exercise.safetyTip.isNotBlank())
            assertTrue("${exercise.id} must have >= 2 variations", exercise.variations.size >= 2)
            assertTrue("${exercise.id} must have >= 3 steps", exercise.steps.size >= 3)
            assertTrue("${exercise.id} default sets > 0", exercise.defaultSets > 0)
            assertTrue("${exercise.id} default reps > 0", exercise.defaultReps > 0)
            assertTrue("${exercise.id} default rest >= 30s", exercise.defaultRestSeconds >= 30)
        }
    }

    @Test
    fun `user profile entity roundtrip preserves all fields and clamps bounds`() {
        val original = UserProfile(
            gender = Gender.MALE,
            age = 31,
            weightKg = 84.5,
            injuredZones = setOf(OverloadZone.LOWER_BACK, OverloadZone.SHOULDERS),
            injuryNotes = "Gevoelige onderrug",
            focusMuscles = setOf(MuscleGroup.CHEST, MuscleGroup.BACK),
            isConfigured = true
        )

        val restored = original.toEntity().toDomain()
        assertEquals(original, restored)

        val outOfBounds = UserProfile(age = 5, weightKg = 999.0).toEntity().toDomain()
        assertEquals(12, outOfBounds.age)
        assertEquals(250.0, outOfBounds.weightKg, 0.01)
    }

    @Test
    fun `user profile injury and focus matching works accurately`() {
        val exercises = ExerciseCatalogSeeder.buildDefaultExercises().map { it.toDomain() }.associateBy { it.id }
        val deadlift = exercises.getValue("deadlift")
        val pullUp = exercises.getValue("pull_up")
        val benchPress = exercises.getValue("bench_press")

        val profile = UserProfile(
            injuredZones = setOf(OverloadZone.LOWER_BACK),
            focusMuscles = setOf(MuscleGroup.CHEST)
        )

        assertTrue(profile.conflictsWithInjury(deadlift))
        assertFalse(profile.conflictsWithInjury(pullUp))
        assertFalse(profile.conflictsWithInjury(benchPress))

        assertTrue(profile.matchesFocusMuscle(benchPress))
        assertFalse(profile.matchesFocusMuscle(deadlift))
    }

    @Test
    fun `3D kinematics produce finite coordinates for all motion types`() {
        val phases = listOf(0f, 0.25f, 0.5f, 0.75f, 1f)
        fun assertFinite(v: Vec3) {
            assertTrue(v.x.isFinite() && v.y.isFinite() && v.z.isFinite())
        }

        AnimationMotionType.entries.forEach { motion ->
            phases.forEach { phase ->
                val pose = Exercise3DKinematics.computePose(motion, phase)
                listOf(
                    pose.head, pose.neck, pose.chest, pose.lowerBack, pose.pelvis,
                    pose.leftShoulder, pose.rightShoulder, pose.leftElbow, pose.rightElbow,
                    pose.leftHand, pose.rightHand, pose.leftHip, pose.rightHip,
                    pose.leftKnee, pose.rightKnee, pose.leftFoot, pose.rightFoot
                ).forEach(::assertFinite)
            }
        }
    }

    @Test
    fun `findSafeAlternatives suggests same-muscle exercises avoiding injured zones`() {
        val catalog = ExerciseCatalogSeeder.buildDefaultExercises().map { it.toDomain() }
        val deadlift = catalog.first { it.id == "deadlift" }
        val profile = UserProfile(injuredZones = setOf(OverloadZone.LOWER_BACK))

        val alternatives = GymBroAnalytics.findSafeAlternatives(deadlift, catalog, profile)
        assertTrue("Expected at least one safe back alternative", alternatives.isNotEmpty())
        alternatives.forEach { alt ->
            assertEquals(deadlift.primaryMuscle, alt.primaryMuscle)
            assertTrue(alt.id != deadlift.id)
            assertFalse(
                "Safe alternative ${alt.name} should not conflict with lower back injury",
                profile.conflictsWithInjury(alt)
            )
        }
    }

    @Test
    fun `calculateWeeklyMuscleVolume prioritizes focus muscles with higher target`() {
        val catalog = ExerciseCatalogSeeder.buildDefaultExercises().map { it.toDomain() }.associateBy { it.id }
        val bench = catalog.getValue("bench_press")
        val pullUp = catalog.getValue("pull_up")

        val plan = WorkoutPlanWithItems(
            id = 1L,
            name = "Upper Body",
            goal = "Kracht",
            updatedAt = 0L,
            items = listOf(
                WorkoutPlanItem(
                    id = 1L,
                    planId = 1L,
                    exercise = bench,
                    selectedVariation = EquipmentVariation.BARBELL,
                    sets = 4,
                    reps = 8,
                    weightKg = 80.0,
                    restSeconds = 120,
                    sortOrder = 0
                ),
                WorkoutPlanItem(
                    id = 2L,
                    planId = 1L,
                    exercise = pullUp,
                    selectedVariation = EquipmentVariation.BODYWEIGHT,
                    sets = 3,
                    reps = 10,
                    weightKg = 0.0,
                    restSeconds = 90,
                    sortOrder = 1
                )
            )
        )
        val profile = UserProfile(focusMuscles = setOf(MuscleGroup.BACK))

        val volumes = GymBroAnalytics.calculateWeeklyMuscleVolume(listOf(plan), profile)
        assertEquals(MuscleGroup.entries.size, volumes.size)
        assertEquals(MuscleGroup.BACK, volumes.first().muscle)
        assertTrue(volumes.first().isFocusMuscle)
        assertEquals(14, volumes.first().targetSets)
        assertEquals(3, volumes.first().plannedSets)
        assertTrue(volumes.first().needsMoreVolume)

        val chestSummary = volumes.first { it.muscle == MuscleGroup.CHEST }
        assertEquals(10, chestSummary.targetSets)
        assertEquals(4, chestSummary.plannedSets)
        assertFalse(chestSummary.isFocusMuscle)
    }

    @Test
    fun `custom exercise entity roundtrip preserves isCustom flag and metadata`() {
        val custom = Exercise(
            id = "custom_12345678",
            name = "Bulgarian Split Squat",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = listOf(MuscleGroup.GLUTES),
            overloadZone = OverloadZone.KNEES,
            overloadLevel = OverloadRiskLevel.MODERATE,
            overloadWarning = "Let op knie-uitlijning boven je tenen.",
            safetyTip = "Houd romp licht voorover voor balans.",
            variations = listOf(
                ExerciseVariationInfo(EquipmentVariation.DUMBBELL, "Met dumbbells naast lichaam."),
                ExerciseVariationInfo(EquipmentVariation.KETTLEBELL, "Goblet-greep voor core.")
            ),
            steps = listOf("Stap 1", "Stap 2", "Stap 3"),
            motionType = AnimationMotionType.LUNGE,
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 16.0,
            defaultRestSeconds = 90,
            isCustom = true
        )

        val restored = custom.toEntity().toDomain()
        assertEquals(custom, restored)
        assertTrue(restored.isCustom)
    }

    @Test
    fun `theme presets have unique accents, valid lookup, and update dynamic tokens`() {
        val presets = com.example.ui.theme.GymBroThemePreset.builtInPresets
        assertTrue("Expected at least 6 built-in themes", presets.size >= 6)
        assertEquals(
            "Every built-in theme preset must have a distinct primary color",
            presets.size,
            presets.map { it.palette.primary }.toSet().size
        )
        com.example.ui.theme.GymBroThemePreset.entries.forEach { preset ->
            assertEquals(preset, com.example.ui.theme.GymBroThemePreset.fromCode(preset.name))
            assertTrue(preset.displayName.isNotBlank())
        }
        assertEquals(
            com.example.ui.theme.GymBroThemePreset.CYBER_VOLT,
            com.example.ui.theme.GymBroThemePreset.fromCode("UNKNOWN_THEME")
        )
        assertTrue(com.example.ui.theme.GymBroThemePreset.ARCTIC_FROST.palette.isLight)
        assertFalse(com.example.ui.theme.GymBroThemePreset.CYBER_VOLT.palette.isLight)

        com.example.ui.theme.currentGymBroPalette = com.example.ui.theme.GymBroThemePreset.TITAN_GOLD.palette
        assertEquals(
            com.example.ui.theme.GymBroThemePreset.TITAN_GOLD.palette.primary,
            MuscleGroup.CHEST.accentColor
        )
        com.example.ui.theme.currentGymBroPalette = com.example.ui.theme.GymBroThemePreset.CYBER_VOLT.palette
    }

    @Test
    fun `custom theme colors derive crisp onPrimary contrast and activate via theme state`() {
        val brightCustom = com.example.ui.theme.CustomThemeColors(
            baseStyle = com.example.ui.theme.CustomThemeBase.OLED_BLACK,
            primaryArgb = 0xFFFFFF00.toInt(),
            secondaryArgb = 0xFF00E5FF.toInt(),
            tertiaryArgb = 0xFFFF2E93.toInt()
        )
        val brightPalette = brightCustom.toPalette()
        assertFalse(brightPalette.isLight)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF080A00), brightPalette.onPrimary)

        val deepCustom = com.example.ui.theme.CustomThemeColors(
            baseStyle = com.example.ui.theme.CustomThemeBase.LIGHT_FROST,
            primaryArgb = 0xFF1D4ED8.toInt(),
            secondaryArgb = 0xFF059669.toInt(),
            tertiaryArgb = 0xFF7C3AED.toInt()
        )
        val state = com.example.ui.theme.GymBroThemeState(
            preset = com.example.ui.theme.GymBroThemePreset.CUSTOM,
            customColors = deepCustom
        )
        val active = state.activePalette
        assertTrue(active.isLight)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF1D4ED8), active.primary)
        assertEquals(androidx.compose.ui.graphics.Color(0xFFFFFFFF), active.onPrimary)
    }

    @Test
    fun `semVer comparator detects newer releases and validates GitHub repo slugs`() {
        assertTrue(com.example.update.SemVerComparator.isNewerVersion("1.0", "1.1"))
        assertTrue(com.example.update.SemVerComparator.isNewerVersion("1.0", "v1.1.0"))
        assertTrue(com.example.update.SemVerComparator.isNewerVersion("1.0", com.example.BuildConfig.VERSION_NAME))
        assertTrue(com.example.BuildConfig.VERSION_CODE >= 2)
        assertTrue(com.example.update.SemVerComparator.isNewerVersion("1.0", "v1.0.1"))
        assertTrue(com.example.update.SemVerComparator.isNewerVersion("1.2.0-beta.1", "v1.2.0"))
        assertFalse(com.example.update.SemVerComparator.isNewerVersion("1.2.0", "v1.2.0"))
        assertFalse(com.example.update.SemVerComparator.isNewerVersion("1.2.0", "v1.2.0-rc1"))
        assertFalse(com.example.update.SemVerComparator.isNewerVersion("2.0.0", "v1.9.9"))
        assertFalse(com.example.update.SemVerComparator.isNewerVersion("1.0", "invalid-tag"))

        assertEquals(
            "octocat/gymbro-android",
            com.example.update.SemVerComparator.normalizeGitHubRepo("octocat/gymbro-android")
        )
        assertEquals(
            "octocat/gymbro-android",
            com.example.update.SemVerComparator.normalizeGitHubRepo("https://github.com/octocat/gymbro-android.git")
        )
        assertEquals(
            null,
            com.example.update.SemVerComparator.normalizeGitHubRepo("not a valid repo")
        )
        assertEquals(
            null,
            com.example.update.SemVerComparator.normalizeGitHubRepo("onlyowner")
        )

        val validSha = "a1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        assertEquals(
            validSha,
            com.example.update.InAppApkUpdater.parseSha256Hex("$validSha  GymBro-v1.1.0.apk\n")
        )
        assertEquals(
            null,
            com.example.update.InAppApkUpdater.parseSha256Hex("not-a-sha256")
        )
        assertEquals(
            "A1:B2:C3:D4:E5:F6:07:18",
            com.example.update.InAppApkUpdater.formatShortFingerprint(validSha)
        )
    }

    @Test
    fun `ai plan parser maps valid catalog exercises, clamps metrics, and deduplicates`() {
        val catalog = ExerciseCatalogSeeder.buildDefaultExercises().map { it.toDomain() }
        val sampleJson = """
            {
              "planName": "Onderrug-vriendelijke Upper",
              "planGoal": "Borst & Rug zonder onderrugbelasting",
              "rationale": "Selectie met stabiele ondersteuning.",
              "exercises": [
                {
                  "exerciseId": "bench_press",
                  "exerciseName": "Bench Press",
                  "variation": "DUMBBELL",
                  "sets": 4,
                  "reps": 10,
                  "suggestedWeightKg": 24.0,
                  "restSeconds": 90,
                  "note": "Schouderbladen samenknijpen"
                },
                {
                  "exerciseId": "bench_press",
                  "exerciseName": "Bench Press",
                  "variation": "BARBELL",
                  "sets": 3,
                  "reps": 8,
                  "restSeconds": 90
                },
                {
                  "exerciseId": "unknown_id",
                  "exerciseName": "Pull-Up / Lat Pulldown",
                  "variation": "CABLE",
                  "sets": 99,
                  "reps": 12,
                  "restSeconds": 10
                }
              ]
            }
        """.trimIndent()

        val preview = com.example.ai.AiPlanParser.parseGeneratedPlan(sampleJson, catalog)
        assertEquals("Onderrug-vriendelijke Upper", preview.name)
        assertEquals(2, preview.exercises.size)
        assertEquals("bench_press", preview.exercises[0].exerciseId)
        assertEquals(EquipmentVariation.DUMBBELL, preview.exercises[0].variation)
        assertEquals(4, preview.exercises[0].sets)

        // Second exercise matched by name with clamped bounds (sets max 10, rest min 30)
        assertEquals("pull_up", preview.exercises[1].exerciseId)
        assertEquals(10, preview.exercises[1].sets)
        assertEquals(30, preview.exercises[1].restSeconds)
    }

    @Test
    fun `estimated 1RM and barbell plate calculator compute accurate metric values`() {
        assertEquals(100.0, GymBroAnalytics.calculateEstimated1Rm(100.0, 1), 0.01)
        assertEquals(120.0, GymBroAnalytics.calculateEstimated1Rm(100.0, 6), 0.05)
        assertEquals(0.0, GymBroAnalytics.calculateEstimated1Rm(0.0, 10), 0.01)

        val plates100 = GymBroAnalytics.calculateBarbellPlates(targetWeightKg = 100.0, barWeightKg = 20.0)
        assertEquals(listOf(25.0, 15.0), plates100.platesPerSide)
        assertEquals(100.0, plates100.achievedWeightKg, 0.01)

        val plates625 = GymBroAnalytics.calculateBarbellPlates(targetWeightKg = 62.5, barWeightKg = 20.0)
        assertEquals(listOf(20.0, 1.25), plates625.platesPerSide)
        assertEquals(62.5, plates625.achievedWeightKg, 0.01)
    }

    @Test
    fun `progressive overload suggestion ignores warmups and reacts to RPE`() {
        val easyLogs = listOf(
            com.example.data.model.LoggedSetEntry(
                id = 1L, sessionId = 10L, exerciseId = "bench_press", exerciseName = "Bench Press",
                variation = EquipmentVariation.BARBELL,
                setNumber = 1, reps = 10, weightKg = 40.0, completedAt = 1_000L, isWarmup = true, rpe = null
            ),
            com.example.data.model.LoggedSetEntry(
                id = 2L, sessionId = 10L, exerciseId = "bench_press", exerciseName = "Bench Press",
                variation = EquipmentVariation.BARBELL,
                setNumber = 2, reps = 8, weightKg = 80.0, completedAt = 2_000L, isWarmup = false, rpe = 7
            )
        )
        val easySuggestion = GymBroAnalytics.computeOverloadSuggestion(easyLogs)
        assertTrue(easySuggestion != null)
        assertEquals(80.0, easySuggestion!!.previousWeightKg, 0.01)
        assertEquals(82.5, easySuggestion.suggestedWeightKg, 0.01)

        val hardLogs = listOf(
            com.example.data.model.LoggedSetEntry(
                id = 3L, sessionId = 11L, exerciseId = "bench_press", exerciseName = "Bench Press",
                variation = EquipmentVariation.BARBELL,
                setNumber = 1, reps = 8, weightKg = 80.0, completedAt = 3_000L, isWarmup = false, rpe = 9
            )
        )
        val hardSuggestion = GymBroAnalytics.computeOverloadSuggestion(hardLogs)
        assertEquals(80.0, hardSuggestion!!.suggestedWeightKg, 0.01)
        assertEquals(8, hardSuggestion.suggestedReps)
    }

    @Test
    fun `detectBrokenPrs catches new weight records and excludes warmups`() {
        val history = listOf(
            com.example.data.model.LoggedSetEntry(
                id = 1L, sessionId = 1L, exerciseId = "squat", exerciseName = "Back Squat",
                variation = EquipmentVariation.BARBELL,
                setNumber = 1, reps = 5, weightKg = 100.0, completedAt = 1_000L, isWarmup = false
            )
        )
        val today = listOf(
            com.example.data.model.LoggedSetEntry(
                id = 2L, sessionId = 2L, exerciseId = "squat", exerciseName = "Back Squat",
                variation = EquipmentVariation.BARBELL,
                setNumber = 1, reps = 5, weightKg = 105.0, completedAt = 5_000L, isWarmup = false
            ),
            com.example.data.model.LoggedSetEntry(
                id = 3L, sessionId = 2L, exerciseId = "bench_press", exerciseName = "Bench Press",
                variation = EquipmentVariation.BARBELL,
                setNumber = 1, reps = 10, weightKg = 60.0, completedAt = 5_000L, isWarmup = true
            )
        )

        val broken = GymBroAnalytics.detectBrokenPrs(today, history)
        assertEquals(1, broken.size)
        assertEquals("squat", broken.first().exerciseId)
        assertEquals(105.0, broken.first().newWeightKg, 0.01)
        assertEquals(100.0, broken.first().previousBestKg, 0.01)
    }

    @Test
    fun `workout consistency builds 84-day heatmap and counts streaks accurately`() {
        val dayMs = 24L * 60L * 60L * 1000L
        val now = 1_750_000_000_000L
        val sessions = listOf(
            com.example.data.model.WorkoutSessionSummary(1L, 1L, "Push", now - 2_700_000L, now, 5000.0, 12),
            com.example.data.model.WorkoutSessionSummary(2L, 2L, "Pull", now - dayMs - 2_400_000L, now - dayMs, 4200.0, 10),
            com.example.data.model.WorkoutSessionSummary(3L, 3L, "Legs", now - 2 * dayMs - 3_000_000L, now - 2 * dayMs, 6500.0, 14)
        )

        val summary = GymBroAnalytics.computeWorkoutConsistency(sessions, nowMillis = now, totalDays = 84)
        assertEquals(84, summary.heatmapDays.size)
        assertEquals(3, summary.totalWorkouts)
        assertEquals(3, summary.currentDayStreak)
        assertTrue(summary.activeWeeksStreak >= 1)
        assertTrue(summary.heatmapDays.last().isToday)
        assertEquals(1, summary.heatmapDays.last().workoutCount)
    }

    @Test
    fun `backup JSON serializer roundtrips snapshot cleanly`() {
        val snapshot = com.example.data.backup.GymBroBackupSnapshot(
            schemaVersion = 1,
            exportedAt = 123_456_789L,
            userProfile = UserProfile(
                gender = Gender.MALE,
                age = 29,
                weightKg = 82.5,
                injuredZones = setOf(OverloadZone.LOWER_BACK),
                injuryNotes = "Let op onderrug",
                focusMuscles = setOf(MuscleGroup.CHEST, MuscleGroup.BACK),
                isConfigured = true
            ).toEntity(),
            bodyWeightLogs = listOf(
                com.example.data.backup.BackupBodyWeightDto(weightKg = 82.5, note = "Ochtend", recordedAt = 123_456_000L)
            ),
            plans = listOf(
                com.example.data.backup.BackupPlanDto(
                    name = "Push Day",
                    goal = "Kracht",
                    updatedAt = 123_456_000L,
                    scheduledDays = listOf("MONDAY", "THURSDAY"),
                    items = listOf(
                        com.example.data.backup.BackupPlanItemDto(
                            exerciseId = "bench_press",
                            selectedVariation = "BARBELL",
                            sets = 4,
                            reps = 8,
                            weightKg = 80.0,
                            restSeconds = 120,
                            sortOrder = 0
                        )
                    )
                )
            ),
            sessions = listOf(
                com.example.data.backup.BackupSessionDto(
                    planId = 1L,
                    planName = "Push Day",
                    startedAt = 123_453_300L,
                    completedAt = 123_456_000L,
                    totalVolumeKg = 2560.0,
                    totalCompletedSets = 4,
                    setLogs = listOf(
                        com.example.data.backup.BackupSetLogDto(
                            exerciseId = "bench_press",
                            exerciseName = "Bench Press",
                            variation = "BARBELL",
                            setNumber = 1,
                            reps = 8,
                            weightKg = 80.0,
                            completedAt = 123_456_000L,
                            isWarmup = false,
                            rpe = 8
                        )
                    )
                )
            ),
            theme = com.example.data.backup.BackupThemeDto(
                presetName = "CYBER_VOLT",
                customBaseName = "OLED_BLACK",
                primaryArgb = 0xFFD9FF00.toInt(),
                secondaryArgb = 0xFF00E5FF.toInt(),
                tertiaryArgb = 0xFF6C63FF.toInt()
            )
        )

        val json = com.example.data.backup.GymBroBackupSerializer.toJson(snapshot)
        val restored = com.example.data.backup.GymBroBackupSerializer.fromJson(json)
        assertEquals("Push Day", restored.plans.first().name)
        assertEquals(listOf("MONDAY", "THURSDAY"), restored.plans.first().scheduledDays)
        assertEquals(82.5, restored.bodyWeightLogs.first().weightKg, 0.01)
        assertEquals(8, restored.sessions.first().setLogs.first().rpe)
        assertEquals("CYBER_VOLT", restored.theme?.presetName)
    }

    @Test
    fun `background rest timer stays accurate across elapsed time jumps, pause, +15s, and single completion alert`() {
        var fakeElapsedMs = 10_000L
        com.example.timer.RestTimerController.resetForTest(
            elapsedProvider = { fakeElapsedMs },
            wallProvider = { 1_700_000_000_000L + fakeElapsedMs }
        )

        com.example.timer.RestTimerController.start("Bench Press", 90)
        assertEquals(90, com.example.timer.RestTimerController.state.value.remainingSeconds)
        assertTrue(com.example.timer.RestTimerController.state.value.isRunning)

        // Simulate 65 seconds passing while app is backgrounded / phone screen is off
        fakeElapsedMs += 65_000L
        assertFalse(com.example.timer.RestTimerController.syncTick())
        assertEquals(25, com.example.timer.RestTimerController.state.value.remainingSeconds)

        // Pause timer and verify time passing while paused does NOT reduce remaining seconds
        com.example.timer.RestTimerController.toggleRunning()
        assertFalse(com.example.timer.RestTimerController.state.value.isRunning)
        fakeElapsedMs += 40_000L
        assertFalse(com.example.timer.RestTimerController.syncTick())
        assertEquals(25, com.example.timer.RestTimerController.state.value.remainingSeconds)

        // Add +15s while paused -> 40s, then resume
        assertFalse(com.example.timer.RestTimerController.addSeconds(15))
        assertEquals(40, com.example.timer.RestTimerController.state.value.remainingSeconds)
        com.example.timer.RestTimerController.toggleRunning()
        assertTrue(com.example.timer.RestTimerController.state.value.isRunning)

        // Advance 40 seconds -> finishes cleanly and fires completion alert token exactly once
        fakeElapsedMs += 40_000L
        assertTrue(com.example.timer.RestTimerController.syncTick())
        val finishedState = com.example.timer.RestTimerController.state.value
        assertEquals(0, finishedState.remainingSeconds)
        assertFalse(finishedState.isRunning)
        assertTrue(finishedState.isFinished)
        assertEquals(1, finishedState.completionCount)

        // Deduplicated alert consumption prevents double beep between Service and Compose UI
        assertTrue(com.example.timer.RestTimerController.consumeAlertIfNeeded(1))
        assertFalse(com.example.timer.RestTimerController.consumeAlertIfNeeded(1))
    }

    @Test
    fun `weekday CSV roundtrip and rest-inclusive plan duration reflect rest pauses and transitions`() {
        val days = setOf(
            com.example.data.model.Weekday.THURSDAY,
            com.example.data.model.Weekday.MONDAY
        )
        val csv = com.example.data.model.Weekday.toCsv(days)
        assertEquals("MONDAY,THURSDAY", csv)
        assertEquals(days, com.example.data.model.Weekday.parseCsv(csv))

        val catalog = ExerciseCatalogSeeder.buildDefaultExercises().map { it.toDomain() }.associateBy { it.id }
        val bench = catalog.getValue("bench_press")
        val pullUp = catalog.getValue("pull_up")

        val shortRestPlan = WorkoutPlanWithItems(
            id = 1L,
            name = "Korte rust",
            goal = "Conditie",
            updatedAt = 0L,
            scheduledDays = days,
            items = listOf(
                WorkoutPlanItem(1L, 1L, bench, EquipmentVariation.BARBELL, sets = 4, reps = 8, weightKg = 70.0, restSeconds = 60, sortOrder = 0),
                WorkoutPlanItem(2L, 1L, pullUp, EquipmentVariation.BODYWEIGHT, sets = 4, reps = 8, weightKg = 0.0, restSeconds = 60, sortOrder = 1)
            )
        )
        val longRestPlan = shortRestPlan.copy(
            items = shortRestPlan.items.map { it.copy(restSeconds = 180) }
        )

        // Short rest: 8*45s active (360s) + (3*60 + 3*60) intra-set rest (360s) + 120s transition = 480s rest (8m), + 120s setup = 960s -> 16m
        assertEquals(8, shortRestPlan.estimatedRestMinutes)
        assertEquals(16, shortRestPlan.estimatedMinutes)

        // Long rest: 8*45s active (360s) + (3*180 + 3*180) intra-set rest (1080s) + 180s transition = 1260s rest (21m), + 120s setup = 1740s -> 29m
        assertEquals(21, longRestPlan.estimatedRestMinutes)
        assertEquals(29, longRestPlan.estimatedMinutes)
        assertTrue(longRestPlan.estimatedMinutes > shortRestPlan.estimatedMinutes)
    }

    @Test
    fun `weekly workout overview maps Monday through Sunday with planned, completed, missed, and rest days`() {
        // Choose a fixed Wednesday noon timestamp
        val wedCal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.MAY, 13, 12, 0, 0) // Wednesday May 13, 2026
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val wedNoon = wedCal.timeInMillis
        val dayMs = 24L * 60L * 60L * 1000L
        val monEvening = wedNoon - 2 * dayMs
        val tueEvening = wedNoon - dayMs

        val pushPlan = WorkoutPlanWithItems(
            id = 1L,
            name = "Push Day",
            goal = "Borst",
            updatedAt = 0L,
            items = emptyList(),
            scheduledDays = setOf(
                com.example.data.model.Weekday.MONDAY,
                com.example.data.model.Weekday.TUESDAY,
                com.example.data.model.Weekday.THURSDAY
            )
        )
        val sessions = listOf(
            com.example.data.model.WorkoutSessionSummary(
                id = 10L,
                planId = 1L,
                planName = "Push Day",
                startedAt = monEvening - 42 * 60_000L,
                completedAt = monEvening,
                totalVolumeKg = 6200.0,
                totalCompletedSets = 16
            )
        )

        val overview = GymBroAnalytics.computeWeeklyOverview(
            plans = listOf(pushPlan),
            sessions = sessions,
            nowMillis = wedNoon
        )

        assertEquals(7, overview.days.size)
        assertEquals(com.example.data.model.Weekday.MONDAY, overview.days.first().weekday)
        assertEquals(com.example.data.model.Weekday.SUNDAY, overview.days.last().weekday)
        assertEquals(com.example.ui.WeeklyDayStatus.COMPLETED, overview.days[0].status) // Monday
        assertEquals(com.example.ui.WeeklyDayStatus.MISSED_PLANNED, overview.days[1].status) // Tuesday (past, not logged)
        assertTrue(overview.days[2].isToday) // Wednesday
        assertEquals(com.example.ui.WeeklyDayStatus.REST, overview.days[2].status)
        assertEquals(com.example.ui.WeeklyDayStatus.PLANNED, overview.days[3].status) // Thursday (upcoming)
        assertEquals(1, overview.completedWorkoutsThisWeek)
        assertEquals(3, overview.plannedWorkoutDaysThisWeek)
        assertEquals(1, overview.completedPlannedDaysThisWeek)
        assertEquals(42, overview.totalMinutesThisWeek)
        assertEquals(16, overview.totalSetsThisWeek)
        assertTrue(tueEvening > monEvening)
    }

    @Test
    fun `active workout monotonic clock preserves elapsed seconds across background rest pauses`() {
        val state = com.example.ui.ActiveWorkoutState(
            planId = 1L,
            planName = "Full Body",
            startedAt = 1_750_000_000_000L,
            startedElapsedRealtimeMs = 100_000L,
            elapsedSeconds = 45
        )
        // Simulate 18 minutes (1080s) passing while phone screen is locked during rest pauses
        val afterBackgroundRest = state.computeElapsedSeconds(nowElapsedRealtimeMs = 100_000L + 1_080_000L)
        assertEquals(1080, afterBackgroundRest)
    }
}
