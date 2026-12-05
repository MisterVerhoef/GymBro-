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
        assertTrue("Expected at least 20 exercises", exercises.size >= 20)

        val uniqueIds = exercises.map { it.id }.toSet()
        assertEquals("Exercise IDs must be unique", exercises.size, uniqueIds.size)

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
        val presets = com.example.ui.theme.GymBroThemePreset.entries
        assertTrue("Expected at least 6 curated themes", presets.size >= 6)
        assertEquals(
            "Every theme preset must have a distinct primary color",
            presets.size,
            presets.map { it.palette.primary }.toSet().size
        )
        presets.forEach { preset ->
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
}
