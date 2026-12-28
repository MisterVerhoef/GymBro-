package com.example.ui.animation3d

import com.example.data.model.AnimationMotionType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(scalar: Float) = Vec3(x * scalar, y * scalar, z * scalar)

    fun lerp(target: Vec3, t: Float): Vec3 = Vec3(
        x + (target.x - x) * t,
        y + (target.y - y) * t,
        z + (target.z - z) * t
    )

    fun rotateY(angleRad: Float): Vec3 {
        val c = cos(angleRad)
        val s = sin(angleRad)
        return Vec3(x * c + z * s, y, -x * s + z * c)
    }

    fun rotateX(angleRad: Float): Vec3 {
        val c = cos(angleRad)
        val s = sin(angleRad)
        return Vec3(x, y * c - z * s, y * s + z * c)
    }
}

enum class ScenePropType {
    NONE,
    FLAT_BENCH,
    PULL_UP_BAR,
    DIP_BARS,
    CABLE_HIGH,
    CABLE_MID,
    LEG_PRESS_SLED
}

data class RigPose3D(
    val head: Vec3,
    val neck: Vec3,
    val chest: Vec3,
    val lowerBack: Vec3,
    val pelvis: Vec3,
    val leftShoulder: Vec3,
    val rightShoulder: Vec3,
    val leftElbow: Vec3,
    val rightElbow: Vec3,
    val leftHand: Vec3,
    val rightHand: Vec3,
    val leftHip: Vec3,
    val rightHip: Vec3,
    val leftKnee: Vec3,
    val rightKnee: Vec3,
    val leftFoot: Vec3,
    val rightFoot: Vec3,
    val propType: ScenePropType = ScenePropType.NONE,
    val contractionIntensity: Float = 0.5f
) {
    fun lerp(target: RigPose3D, t: Float, contraction: Float): RigPose3D = RigPose3D(
        head = head.lerp(target.head, t),
        neck = neck.lerp(target.neck, t),
        chest = chest.lerp(target.chest, t),
        lowerBack = lowerBack.lerp(target.lowerBack, t),
        pelvis = pelvis.lerp(target.pelvis, t),
        leftShoulder = leftShoulder.lerp(target.leftShoulder, t),
        rightShoulder = rightShoulder.lerp(target.rightShoulder, t),
        leftElbow = leftElbow.lerp(target.leftElbow, t),
        rightElbow = rightElbow.lerp(target.rightElbow, t),
        leftHand = leftHand.lerp(target.leftHand, t),
        rightHand = rightHand.lerp(target.rightHand, t),
        leftHip = leftHip.lerp(target.leftHip, t),
        rightHip = rightHip.lerp(target.rightHip, t),
        leftKnee = leftKnee.lerp(target.leftKnee, t),
        rightKnee = rightKnee.lerp(target.rightKnee, t),
        leftFoot = leftFoot.lerp(target.leftFoot, t),
        rightFoot = rightFoot.lerp(target.rightFoot, t),
        propType = propType,
        contractionIntensity = contraction
    )
}

/**
 * Generates smooth, biomechanically recognizable 3D poses for all supported exercise motion types.
 * Coordinate system: X = left/right, Y = up (+1.0 = head standing, -1.0 = floor), Z = forward/back.
 */
object Exercise3DKinematics {

    fun computePose(motionType: AnimationMotionType, phase: Float): RigPose3D {
        // Smooth cosine wave 0 -> 1 -> 0
        val wave = (1f - cos(phase * 2f * PI.toFloat())) * 0.5f
        return when (motionType) {
            AnimationMotionType.BENCH_PRESS -> benchPress(wave)
            AnimationMotionType.CHEST_FLY -> chestFly(wave)
            AnimationMotionType.PUSH_UP -> pushUp(wave)
            AnimationMotionType.DEADLIFT -> deadlift(wave)
            AnimationMotionType.ROMANIAN_DEADLIFT -> romanianDeadlift(wave)
            AnimationMotionType.BENT_OVER_ROW -> bentOverRow(wave)
            AnimationMotionType.PULL_UP -> pullUp(wave)
            AnimationMotionType.SEATED_ROW -> seatedRow(wave)
            AnimationMotionType.SQUAT -> squat(wave)
            AnimationMotionType.LUNGE -> lunge(wave)
            AnimationMotionType.LEG_PRESS -> legPress(wave)
            AnimationMotionType.HIP_THRUST -> hipThrust(wave)
            AnimationMotionType.OVERHEAD_PRESS -> overheadPress(wave)
            AnimationMotionType.LATERAL_RAISE -> lateralRaise(wave)
            AnimationMotionType.FACE_PULL -> facePull(wave)
            AnimationMotionType.BICEP_CURL -> bicepCurl(wave)
            AnimationMotionType.TRICEP_PUSHDOWN -> tricepPushdown(wave)
            AnimationMotionType.TRICEP_DIP -> tricepDip(wave)
            AnimationMotionType.CRUNCH -> crunch(wave)
            AnimationMotionType.PLANK -> plank(wave)
            AnimationMotionType.HANGING_LEG_RAISE -> hangingLegRaise(wave)
            AnimationMotionType.KETTLEBELL_SWING -> kettlebellSwing(wave)
            AnimationMotionType.LEG_EXTENSION -> legExtension(wave)
            AnimationMotionType.LEG_CURL -> legCurl(wave)
            AnimationMotionType.CALF_RAISE -> calfRaise(wave)
            AnimationMotionType.OVERHEAD_TRICEP_EXT -> overheadTricepExt(wave)
            AnimationMotionType.SHRUG -> shrug(wave)
            AnimationMotionType.GLUTE_KICKBACK -> gluteKickback(wave)
            AnimationMotionType.SIDE_PLANK -> sidePlank(wave)
            AnimationMotionType.EXTERNAL_ROTATION -> externalRotation(wave)
            AnimationMotionType.FARMERS_CARRY -> farmersCarry(wave)
            AnimationMotionType.BIRD_DOG -> birdDog(wave)
        }
    }

    private fun standingBase(): RigPose3D = RigPose3D(
        head = Vec3(0f, 0.88f, 0f),
        neck = Vec3(0f, 0.70f, 0f),
        chest = Vec3(0f, 0.50f, 0.02f),
        lowerBack = Vec3(0f, 0.22f, -0.02f),
        pelvis = Vec3(0f, 0.02f, 0f),
        leftShoulder = Vec3(-0.26f, 0.64f, 0f),
        rightShoulder = Vec3(0.26f, 0.64f, 0f),
        leftElbow = Vec3(-0.30f, 0.30f, 0.02f),
        rightElbow = Vec3(0.30f, 0.30f, 0.02f),
        leftHand = Vec3(-0.28f, -0.02f, 0.06f),
        rightHand = Vec3(0.28f, -0.02f, 0.06f),
        leftHip = Vec3(-0.15f, 0.00f, 0f),
        rightHip = Vec3(0.15f, 0.00f, 0f),
        leftKnee = Vec3(-0.17f, -0.48f, 0.04f),
        rightKnee = Vec3(0.17f, -0.48f, 0.04f),
        leftFoot = Vec3(-0.18f, -0.95f, 0.02f),
        rightFoot = Vec3(0.18f, -0.95f, 0.02f)
    )

    private fun squat(t: Float): RigPose3D {
        val top = standingBase().copy(
            leftElbow = Vec3(-0.42f, 0.44f, -0.06f),
            rightElbow = Vec3(0.42f, 0.44f, -0.06f),
            leftHand = Vec3(-0.36f, 0.72f, -0.04f),
            rightHand = Vec3(0.36f, 0.72f, -0.04f)
        )
        val bottom = RigPose3D(
            head = Vec3(0f, 0.34f, 0.22f),
            neck = Vec3(0f, 0.18f, 0.14f),
            chest = Vec3(0f, 0.00f, 0.04f),
            lowerBack = Vec3(0f, -0.22f, -0.16f),
            pelvis = Vec3(0f, -0.38f, -0.28f),
            leftShoulder = Vec3(-0.26f, 0.12f, 0.10f),
            rightShoulder = Vec3(0.26f, 0.12f, 0.10f),
            leftElbow = Vec3(-0.40f, -0.06f, 0.02f),
            rightElbow = Vec3(0.40f, -0.06f, 0.02f),
            leftHand = Vec3(-0.35f, 0.20f, 0.04f),
            rightHand = Vec3(0.35f, 0.20f, 0.04f),
            leftHip = Vec3(-0.17f, -0.38f, -0.28f),
            rightHip = Vec3(0.17f, -0.38f, -0.28f),
            leftKnee = Vec3(-0.24f, -0.42f, 0.24f),
            rightKnee = Vec3(0.24f, -0.42f, 0.24f),
            leftFoot = Vec3(-0.20f, -0.95f, 0.02f),
            rightFoot = Vec3(0.20f, -0.95f, 0.02f)
        )
        return top.lerp(bottom, t, t)
    }

    private fun deadlift(t: Float): RigPose3D {
        val top = standingBase().copy(
            leftHand = Vec3(-0.24f, -0.08f, 0.12f),
            rightHand = Vec3(0.24f, -0.08f, 0.12f)
        )
        val bottom = RigPose3D(
            head = Vec3(0f, 0.30f, 0.44f),
            neck = Vec3(0f, 0.16f, 0.34f),
            chest = Vec3(0f, 0.02f, 0.18f),
            lowerBack = Vec3(0f, -0.14f, -0.10f),
            pelvis = Vec3(0f, -0.26f, -0.30f),
            leftShoulder = Vec3(-0.26f, 0.12f, 0.26f),
            rightShoulder = Vec3(0.26f, 0.12f, 0.26f),
            leftElbow = Vec3(-0.26f, -0.22f, 0.22f),
            rightElbow = Vec3(0.26f, -0.22f, 0.22f),
            leftHand = Vec3(-0.25f, -0.56f, 0.18f),
            rightHand = Vec3(0.25f, -0.56f, 0.18f),
            leftHip = Vec3(-0.16f, -0.26f, -0.30f),
            rightHip = Vec3(0.16f, -0.26f, -0.30f),
            leftKnee = Vec3(-0.18f, -0.46f, 0.14f),
            rightKnee = Vec3(0.18f, -0.46f, 0.14f),
            leftFoot = Vec3(-0.18f, -0.95f, 0.02f),
            rightFoot = Vec3(0.18f, -0.95f, 0.02f)
        )
        return bottom.lerp(top, t, 1f - t * 0.4f)
    }

    private fun romanianDeadlift(t: Float): RigPose3D {
        val top = standingBase().copy(
            leftHand = Vec3(-0.22f, -0.06f, 0.12f),
            rightHand = Vec3(0.22f, -0.06f, 0.12f)
        )
        val hinged = RigPose3D(
            head = Vec3(0f, 0.20f, 0.54f),
            neck = Vec3(0f, 0.12f, 0.40f),
            chest = Vec3(0f, 0.04f, 0.20f),
            lowerBack = Vec3(0f, -0.02f, -0.10f),
            pelvis = Vec3(0f, -0.06f, -0.32f),
            leftShoulder = Vec3(-0.26f, 0.08f, 0.30f),
            rightShoulder = Vec3(0.26f, 0.08f, 0.30f),
            leftElbow = Vec3(-0.25f, -0.24f, 0.24f),
            rightElbow = Vec3(0.25f, -0.24f, 0.24f),
            leftHand = Vec3(-0.23f, -0.56f, 0.18f),
            rightHand = Vec3(0.23f, -0.56f, 0.18f),
            leftHip = Vec3(-0.15f, -0.06f, -0.32f),
            rightHip = Vec3(0.15f, -0.06f, -0.32f),
            leftKnee = Vec3(-0.16f, -0.48f, 0.04f),
            rightKnee = Vec3(0.16f, -0.48f, 0.04f),
            leftFoot = Vec3(-0.17f, -0.95f, 0.02f),
            rightFoot = Vec3(0.17f, -0.95f, 0.02f)
        )
        return top.lerp(hinged, t, t)
    }

    private fun bentOverRow(t: Float): RigPose3D {
        val base = RigPose3D(
            head = Vec3(0f, 0.34f, 0.48f),
            neck = Vec3(0f, 0.24f, 0.36f),
            chest = Vec3(0f, 0.12f, 0.18f),
            lowerBack = Vec3(0f, -0.04f, -0.08f),
            pelvis = Vec3(0f, -0.14f, -0.26f),
            leftShoulder = Vec3(-0.26f, 0.20f, 0.26f),
            rightShoulder = Vec3(0.26f, 0.20f, 0.26f),
            leftElbow = Vec3(-0.28f, -0.12f, 0.24f),
            rightElbow = Vec3(0.28f, -0.12f, 0.24f),
            leftHand = Vec3(-0.26f, -0.44f, 0.22f),
            rightHand = Vec3(0.26f, -0.44f, 0.22f),
            leftHip = Vec3(-0.16f, -0.14f, -0.26f),
            rightHip = Vec3(0.16f, -0.14f, -0.26f),
            leftKnee = Vec3(-0.17f, -0.50f, 0.08f),
            rightKnee = Vec3(0.17f, -0.50f, 0.08f),
            leftFoot = Vec3(-0.18f, -0.95f, 0.02f),
            rightFoot = Vec3(0.18f, -0.95f, 0.02f)
        )
        val pulled = base.copy(
            leftElbow = Vec3(-0.34f, 0.26f, -0.06f),
            rightElbow = Vec3(0.34f, 0.26f, -0.06f),
            leftHand = Vec3(-0.26f, -0.02f, 0.08f),
            rightHand = Vec3(0.26f, -0.02f, 0.08f)
        )
        return base.lerp(pulled, t, t)
    }

    private fun benchPress(t: Float): RigPose3D {
        // Lying supine on flat bench at y = -0.28
        val bottom = RigPose3D(
            head = Vec3(0f, -0.14f, -0.68f),
            neck = Vec3(0f, -0.20f, -0.52f),
            chest = Vec3(0f, -0.20f, -0.24f),
            lowerBack = Vec3(0f, -0.22f, 0.04f),
            pelvis = Vec3(0f, -0.24f, 0.22f),
            leftShoulder = Vec3(-0.26f, -0.22f, -0.36f),
            rightShoulder = Vec3(0.26f, -0.22f, -0.36f),
            leftElbow = Vec3(-0.46f, -0.28f, -0.18f),
            rightElbow = Vec3(0.46f, -0.28f, -0.18f),
            leftHand = Vec3(-0.38f, 0.02f, -0.24f),
            rightHand = Vec3(0.38f, 0.02f, -0.24f),
            leftHip = Vec3(-0.15f, -0.24f, 0.22f),
            rightHip = Vec3(0.15f, -0.24f, 0.22f),
            leftKnee = Vec3(-0.20f, -0.36f, 0.64f),
            rightKnee = Vec3(0.20f, -0.36f, 0.64f),
            leftFoot = Vec3(-0.22f, -0.88f, 0.56f),
            rightFoot = Vec3(0.22f, -0.88f, 0.56f),
            propType = ScenePropType.FLAT_BENCH
        )
        val top = bottom.copy(
            leftElbow = Vec3(-0.32f, 0.14f, -0.28f),
            rightElbow = Vec3(0.32f, 0.14f, -0.28f),
            leftHand = Vec3(-0.30f, 0.48f, -0.28f),
            rightHand = Vec3(0.30f, 0.48f, -0.28f)
        )
        return bottom.lerp(top, t, t)
    }

    private fun chestFly(t: Float): RigPose3D {
        val open = RigPose3D(
            head = Vec3(0f, -0.14f, -0.68f),
            neck = Vec3(0f, -0.20f, -0.52f),
            chest = Vec3(0f, -0.20f, -0.24f),
            lowerBack = Vec3(0f, -0.22f, 0.04f),
            pelvis = Vec3(0f, -0.24f, 0.22f),
            leftShoulder = Vec3(-0.26f, -0.22f, -0.36f),
            rightShoulder = Vec3(0.26f, -0.22f, -0.36f),
            leftElbow = Vec3(-0.56f, -0.22f, -0.32f),
            rightElbow = Vec3(0.56f, -0.22f, -0.32f),
            leftHand = Vec3(-0.74f, -0.06f, -0.28f),
            rightHand = Vec3(0.74f, -0.06f, -0.28f),
            leftHip = Vec3(-0.15f, -0.24f, 0.22f),
            rightHip = Vec3(0.15f, -0.24f, 0.22f),
            leftKnee = Vec3(-0.20f, -0.36f, 0.64f),
            rightKnee = Vec3(0.20f, -0.36f, 0.64f),
            leftFoot = Vec3(-0.22f, -0.88f, 0.56f),
            rightFoot = Vec3(0.22f, -0.88f, 0.56f),
            propType = ScenePropType.FLAT_BENCH
        )
        val closed = open.copy(
            leftElbow = Vec3(-0.24f, 0.16f, -0.30f),
            rightElbow = Vec3(0.24f, 0.16f, -0.30f),
            leftHand = Vec3(-0.08f, 0.44f, -0.28f),
            rightHand = Vec3(0.08f, 0.44f, -0.28f)
        )
        return open.lerp(closed, t, t)
    }

    private fun pushUp(t: Float): RigPose3D {
        val top = RigPose3D(
            head = Vec3(0f, -0.20f, -0.68f),
            neck = Vec3(0f, -0.26f, -0.52f),
            chest = Vec3(0f, -0.32f, -0.32f),
            lowerBack = Vec3(0f, -0.44f, 0.02f),
            pelvis = Vec3(0f, -0.50f, 0.20f),
            leftShoulder = Vec3(-0.24f, -0.30f, -0.42f),
            rightShoulder = Vec3(0.24f, -0.30f, -0.42f),
            leftElbow = Vec3(-0.30f, -0.58f, -0.42f),
            rightElbow = Vec3(0.30f, -0.58f, -0.42f),
            leftHand = Vec3(-0.32f, -0.88f, -0.44f),
            rightHand = Vec3(0.32f, -0.88f, -0.44f),
            leftHip = Vec3(-0.14f, -0.50f, 0.20f),
            rightHip = Vec3(0.14f, -0.50f, 0.20f),
            leftKnee = Vec3(-0.14f, -0.68f, 0.56f),
            rightKnee = Vec3(0.14f, -0.68f, 0.56f),
            leftFoot = Vec3(-0.14f, -0.88f, 0.88f),
            rightFoot = Vec3(0.14f, -0.88f, 0.88f)
        )
        val bottom = top.copy(
            head = Vec3(0f, -0.52f, -0.70f),
            neck = Vec3(0f, -0.58f, -0.54f),
            chest = Vec3(0f, -0.62f, -0.34f),
            lowerBack = Vec3(0f, -0.68f, 0.02f),
            pelvis = Vec3(0f, -0.70f, 0.20f),
            leftShoulder = Vec3(-0.25f, -0.60f, -0.44f),
            rightShoulder = Vec3(0.25f, -0.60f, -0.44f),
            leftElbow = Vec3(-0.46f, -0.60f, -0.26f),
            rightElbow = Vec3(0.46f, -0.60f, -0.26f),
            leftHip = Vec3(-0.14f, -0.70f, 0.20f),
            rightHip = Vec3(0.14f, -0.70f, 0.20f),
            leftKnee = Vec3(-0.14f, -0.78f, 0.56f),
            rightKnee = Vec3(0.14f, -0.78f, 0.56f)
        )
        return top.lerp(bottom, t, t)
    }

    private fun pullUp(t: Float): RigPose3D {
        val hang = RigPose3D(
            head = Vec3(0f, 0.34f, 0f),
            neck = Vec3(0f, 0.18f, 0f),
            chest = Vec3(0f, 0.00f, 0f),
            lowerBack = Vec3(0f, -0.24f, 0f),
            pelvis = Vec3(0f, -0.42f, 0f),
            leftShoulder = Vec3(-0.26f, 0.14f, 0f),
            rightShoulder = Vec3(0.26f, 0.14f, 0f),
            leftElbow = Vec3(-0.34f, 0.50f, 0.04f),
            rightElbow = Vec3(0.34f, 0.50f, 0.04f),
            leftHand = Vec3(-0.42f, 0.86f, 0.02f),
            rightHand = Vec3(0.42f, 0.86f, 0.02f),
            leftHip = Vec3(-0.14f, -0.42f, 0f),
            rightHip = Vec3(0.14f, -0.42f, 0f),
            leftKnee = Vec3(-0.15f, -0.74f, 0.10f),
            rightKnee = Vec3(0.15f, -0.74f, 0.10f),
            leftFoot = Vec3(-0.12f, -0.84f, -0.20f),
            rightFoot = Vec3(0.12f, -0.84f, -0.20f),
            propType = ScenePropType.PULL_UP_BAR
        )
        val pulled = hang.copy(
            head = Vec3(0f, 0.82f, 0.04f),
            neck = Vec3(0f, 0.66f, 0.02f),
            chest = Vec3(0f, 0.48f, 0.04f),
            lowerBack = Vec3(0f, 0.24f, 0.02f),
            pelvis = Vec3(0f, 0.06f, 0.02f),
            leftShoulder = Vec3(-0.27f, 0.62f, 0.02f),
            rightShoulder = Vec3(0.27f, 0.62f, 0.02f),
            leftElbow = Vec3(-0.46f, 0.40f, -0.08f),
            rightElbow = Vec3(0.46f, 0.40f, -0.08f),
            leftHip = Vec3(-0.14f, 0.06f, 0.02f),
            rightHip = Vec3(0.14f, 0.06f, 0.02f),
            leftKnee = Vec3(-0.15f, -0.28f, 0.12f),
            rightKnee = Vec3(0.15f, -0.28f, 0.12f),
            leftFoot = Vec3(-0.12f, -0.40f, -0.18f),
            rightFoot = Vec3(0.12f, -0.40f, -0.18f)
        )
        return hang.lerp(pulled, t, t)
    }

    private fun seatedRow(t: Float): RigPose3D {
        val reach = RigPose3D(
            head = Vec3(0f, 0.44f, -0.16f),
            neck = Vec3(0f, 0.28f, -0.18f),
            chest = Vec3(0f, 0.10f, -0.20f),
            lowerBack = Vec3(0f, -0.16f, -0.22f),
            pelvis = Vec3(0f, -0.34f, -0.24f),
            leftShoulder = Vec3(-0.25f, 0.22f, -0.16f),
            rightShoulder = Vec3(0.25f, 0.22f, -0.16f),
            leftElbow = Vec3(-0.22f, 0.08f, 0.16f),
            rightElbow = Vec3(0.22f, 0.08f, 0.16f),
            leftHand = Vec3(-0.10f, 0.02f, 0.48f),
            rightHand = Vec3(0.10f, 0.02f, 0.48f),
            leftHip = Vec3(-0.15f, -0.34f, -0.24f),
            rightHip = Vec3(0.15f, -0.34f, -0.24f),
            leftKnee = Vec3(-0.18f, -0.24f, 0.24f),
            rightKnee = Vec3(0.18f, -0.24f, 0.24f),
            leftFoot = Vec3(-0.18f, -0.44f, 0.68f),
            rightFoot = Vec3(0.18f, -0.44f, 0.68f),
            propType = ScenePropType.CABLE_MID
        )
        val pulled = reach.copy(
            leftElbow = Vec3(-0.34f, 0.04f, -0.44f),
            rightElbow = Vec3(0.34f, 0.04f, -0.44f),
            leftHand = Vec3(-0.14f, 0.00f, -0.06f),
            rightHand = Vec3(0.14f, 0.00f, -0.06f)
        )
        return reach.lerp(pulled, t, t)
    }

    private fun lunge(t: Float): RigPose3D {
        val top = standingBase().copy(
            leftKnee = Vec3(-0.16f, -0.46f, 0.22f),
            leftFoot = Vec3(-0.17f, -0.95f, 0.34f),
            rightKnee = Vec3(0.16f, -0.50f, -0.20f),
            rightFoot = Vec3(0.17f, -0.95f, -0.36f)
        )
        val bottom = RigPose3D(
            head = Vec3(0f, 0.46f, 0.04f),
            neck = Vec3(0f, 0.28f, 0.02f),
            chest = Vec3(0f, 0.10f, 0.00f),
            lowerBack = Vec3(0f, -0.16f, -0.04f),
            pelvis = Vec3(0f, -0.34f, -0.04f),
            leftShoulder = Vec3(-0.25f, 0.22f, 0.02f),
            rightShoulder = Vec3(0.25f, 0.22f, 0.02f),
            leftElbow = Vec3(-0.28f, -0.10f, 0.02f),
            rightElbow = Vec3(0.28f, -0.10f, 0.02f),
            leftHand = Vec3(-0.28f, -0.42f, 0.04f),
            rightHand = Vec3(0.28f, -0.42f, 0.04f),
            leftHip = Vec3(-0.15f, -0.34f, -0.04f),
            rightHip = Vec3(0.15f, -0.34f, -0.04f),
            leftKnee = Vec3(-0.18f, -0.44f, 0.38f),
            rightKnee = Vec3(0.18f, -0.82f, -0.22f),
            leftFoot = Vec3(-0.18f, -0.95f, 0.38f),
            rightFoot = Vec3(0.18f, -0.95f, -0.56f)
        )
        return top.lerp(bottom, t, t)
    }

    private fun legPress(t: Float): RigPose3D {
        val bent = RigPose3D(
            head = Vec3(0f, 0.18f, -0.66f),
            neck = Vec3(0f, 0.06f, -0.54f),
            chest = Vec3(0f, -0.10f, -0.38f),
            lowerBack = Vec3(0f, -0.28f, -0.18f),
            pelvis = Vec3(0f, -0.38f, -0.04f),
            leftShoulder = Vec3(-0.24f, -0.02f, -0.46f),
            rightShoulder = Vec3(0.24f, -0.02f, -0.46f),
            leftElbow = Vec3(-0.30f, -0.28f, -0.34f),
            rightElbow = Vec3(0.30f, -0.28f, -0.34f),
            leftHand = Vec3(-0.30f, -0.40f, -0.08f),
            rightHand = Vec3(0.30f, -0.40f, -0.08f),
            leftHip = Vec3(-0.16f, -0.38f, -0.04f),
            rightHip = Vec3(0.16f, -0.38f, -0.04f),
            leftKnee = Vec3(-0.22f, -0.02f, 0.14f),
            rightKnee = Vec3(0.22f, -0.02f, 0.14f),
            leftFoot = Vec3(-0.20f, 0.28f, 0.44f),
            rightFoot = Vec3(0.20f, 0.28f, 0.44f),
            propType = ScenePropType.LEG_PRESS_SLED
        )
        val pressed = bent.copy(
            leftKnee = Vec3(-0.20f, -0.04f, 0.34f),
            rightKnee = Vec3(0.20f, -0.04f, 0.34f),
            leftFoot = Vec3(-0.20f, 0.44f, 0.72f),
            rightFoot = Vec3(0.20f, 0.44f, 0.72f)
        )
        return bent.lerp(pressed, t, t)
    }

    private fun hipThrust(t: Float): RigPose3D {
        val bottom = RigPose3D(
            head = Vec3(0f, -0.02f, -0.58f),
            neck = Vec3(0f, -0.14f, -0.46f),
            chest = Vec3(0f, -0.24f, -0.28f),
            lowerBack = Vec3(0f, -0.48f, -0.08f),
            pelvis = Vec3(0f, -0.66f, 0.08f),
            leftShoulder = Vec3(-0.25f, -0.20f, -0.36f),
            rightShoulder = Vec3(0.25f, -0.20f, -0.36f),
            leftElbow = Vec3(-0.32f, -0.38f, -0.14f),
            rightElbow = Vec3(0.32f, -0.38f, -0.14f),
            leftHand = Vec3(-0.26f, -0.52f, 0.10f),
            rightHand = Vec3(0.26f, -0.52f, 0.10f),
            leftHip = Vec3(-0.16f, -0.66f, 0.08f),
            rightHip = Vec3(0.16f, -0.66f, 0.08f),
            leftKnee = Vec3(-0.20f, -0.36f, 0.48f),
            rightKnee = Vec3(0.20f, -0.36f, 0.48f),
            leftFoot = Vec3(-0.20f, -0.90f, 0.56f),
            rightFoot = Vec3(0.20f, -0.90f, 0.56f),
            propType = ScenePropType.FLAT_BENCH
        )
        val thrust = bottom.copy(
            head = Vec3(0f, -0.06f, -0.60f),
            chest = Vec3(0f, -0.18f, -0.28f),
            lowerBack = Vec3(0f, -0.18f, -0.04f),
            pelvis = Vec3(0f, -0.18f, 0.16f),
            leftHand = Vec3(-0.26f, -0.08f, 0.16f),
            rightHand = Vec3(0.26f, -0.08f, 0.16f),
            leftHip = Vec3(-0.16f, -0.18f, 0.16f),
            rightHip = Vec3(0.16f, -0.18f, 0.16f),
            leftKnee = Vec3(-0.20f, -0.20f, 0.54f),
            rightKnee = Vec3(0.20f, -0.20f, 0.54f)
        )
        return bottom.lerp(thrust, t, t)
    }

    private fun overheadPress(t: Float): RigPose3D {
        val bottom = standingBase().copy(
            leftElbow = Vec3(-0.34f, 0.38f, 0.18f),
            rightElbow = Vec3(0.34f, 0.38f, 0.18f),
            leftHand = Vec3(-0.30f, 0.66f, 0.16f),
            rightHand = Vec3(0.30f, 0.66f, 0.16f)
        )
        val top = standingBase().copy(
            leftElbow = Vec3(-0.28f, 0.90f, 0.04f),
            rightElbow = Vec3(0.28f, 0.90f, 0.04f),
            leftHand = Vec3(-0.24f, 1.18f, 0.02f),
            rightHand = Vec3(0.24f, 1.18f, 0.02f)
        )
        return bottom.lerp(top, t, t)
    }

    private fun lateralRaise(t: Float): RigPose3D {
        val bottom = standingBase()
        val top = standingBase().copy(
            leftElbow = Vec3(-0.56f, 0.62f, 0.08f),
            rightElbow = Vec3(0.56f, 0.62f, 0.08f),
            leftHand = Vec3(-0.84f, 0.64f, 0.14f),
            rightHand = Vec3(0.84f, 0.64f, 0.14f)
        )
        return bottom.lerp(top, t, t)
    }

    private fun facePull(t: Float): RigPose3D {
        val start = standingBase().copy(
            leftElbow = Vec3(-0.22f, 0.64f, 0.34f),
            rightElbow = Vec3(0.22f, 0.64f, 0.34f),
            leftHand = Vec3(-0.10f, 0.68f, 0.64f),
            rightHand = Vec3(0.10f, 0.68f, 0.64f),
            propType = ScenePropType.CABLE_HIGH
        )
        val pulled = start.copy(
            leftElbow = Vec3(-0.50f, 0.68f, -0.06f),
            rightElbow = Vec3(0.50f, 0.68f, -0.06f),
            leftHand = Vec3(-0.34f, 0.84f, 0.12f),
            rightHand = Vec3(0.34f, 0.84f, 0.12f)
        )
        return start.lerp(pulled, t, t)
    }

    private fun bicepCurl(t: Float): RigPose3D {
        val bottom = standingBase().copy(
            leftElbow = Vec3(-0.28f, 0.32f, 0.04f),
            rightElbow = Vec3(0.28f, 0.32f, 0.04f),
            leftHand = Vec3(-0.28f, -0.02f, 0.10f),
            rightHand = Vec3(0.28f, -0.02f, 0.10f)
        )
        val top = bottom.copy(
            leftElbow = Vec3(-0.28f, 0.34f, 0.08f),
            rightElbow = Vec3(0.28f, 0.34f, 0.08f),
            leftHand = Vec3(-0.24f, 0.64f, 0.24f),
            rightHand = Vec3(0.24f, 0.64f, 0.24f)
        )
        return bottom.lerp(top, t, t)
    }

    private fun tricepPushdown(t: Float): RigPose3D {
        val top = standingBase().copy(
            head = Vec3(0f, 0.84f, 0.10f),
            chest = Vec3(0f, 0.48f, 0.08f),
            leftElbow = Vec3(-0.26f, 0.32f, 0.10f),
            rightElbow = Vec3(0.26f, 0.32f, 0.10f),
            leftHand = Vec3(-0.16f, 0.46f, 0.36f),
            rightHand = Vec3(0.16f, 0.46f, 0.36f),
            propType = ScenePropType.CABLE_HIGH
        )
        val bottom = top.copy(
            leftHand = Vec3(-0.22f, -0.02f, 0.22f),
            rightHand = Vec3(0.22f, -0.02f, 0.22f)
        )
        return top.lerp(bottom, t, t)
    }

    private fun tricepDip(t: Float): RigPose3D {
        val top = RigPose3D(
            head = Vec3(0f, 0.78f, 0.08f),
            neck = Vec3(0f, 0.62f, 0.06f),
            chest = Vec3(0f, 0.44f, 0.04f),
            lowerBack = Vec3(0f, 0.18f, 0f),
            pelvis = Vec3(0f, 0.00f, -0.02f),
            leftShoulder = Vec3(-0.26f, 0.56f, 0.04f),
            rightShoulder = Vec3(0.26f, 0.56f, 0.04f),
            leftElbow = Vec3(-0.34f, 0.26f, -0.04f),
            rightElbow = Vec3(0.34f, 0.26f, -0.04f),
            leftHand = Vec3(-0.36f, -0.02f, 0.02f),
            rightHand = Vec3(0.36f, -0.02f, 0.02f),
            leftHip = Vec3(-0.14f, 0.00f, -0.02f),
            rightHip = Vec3(0.14f, 0.00f, -0.02f),
            leftKnee = Vec3(-0.14f, -0.44f, 0.08f),
            rightKnee = Vec3(0.14f, -0.44f, 0.08f),
            leftFoot = Vec3(-0.12f, -0.68f, -0.18f),
            rightFoot = Vec3(0.12f, -0.68f, -0.18f),
            propType = ScenePropType.DIP_BARS
        )
        val bottom = top.copy(
            head = Vec3(0f, 0.42f, 0.14f),
            neck = Vec3(0f, 0.26f, 0.10f),
            chest = Vec3(0f, 0.08f, 0.06f),
            lowerBack = Vec3(0f, -0.16f, -0.02f),
            pelvis = Vec3(0f, -0.34f, -0.04f),
            leftShoulder = Vec3(-0.26f, 0.22f, 0.08f),
            rightShoulder = Vec3(0.26f, 0.22f, 0.08f),
            leftElbow = Vec3(-0.40f, 0.26f, -0.22f),
            rightElbow = Vec3(0.40f, 0.26f, -0.22f),
            leftHip = Vec3(-0.14f, -0.34f, -0.04f),
            rightHip = Vec3(0.14f, -0.34f, -0.04f),
            leftKnee = Vec3(-0.14f, -0.74f, 0.08f),
            rightKnee = Vec3(0.14f, -0.74f, 0.08f),
            leftFoot = Vec3(-0.12f, -0.88f, -0.20f),
            rightFoot = Vec3(0.12f, -0.88f, -0.20f)
        )
        return top.lerp(bottom, t, t)
    }

    private fun crunch(t: Float): RigPose3D {
        val flat = RigPose3D(
            head = Vec3(0f, -0.72f, -0.64f),
            neck = Vec3(0f, -0.78f, -0.48f),
            chest = Vec3(0f, -0.80f, -0.24f),
            lowerBack = Vec3(0f, -0.82f, 0.00f),
            pelvis = Vec3(0f, -0.82f, 0.18f),
            leftShoulder = Vec3(-0.24f, -0.78f, -0.34f),
            rightShoulder = Vec3(0.24f, -0.78f, -0.34f),
            leftElbow = Vec3(-0.34f, -0.58f, -0.40f),
            rightElbow = Vec3(0.34f, -0.58f, -0.40f),
            leftHand = Vec3(-0.18f, -0.64f, -0.56f),
            rightHand = Vec3(0.18f, -0.64f, -0.56f),
            leftHip = Vec3(-0.15f, -0.82f, 0.18f),
            rightHip = Vec3(0.15f, -0.82f, 0.18f),
            leftKnee = Vec3(-0.18f, -0.38f, 0.44f),
            rightKnee = Vec3(0.18f, -0.38f, 0.44f),
            leftFoot = Vec3(-0.18f, -0.88f, 0.68f),
            rightFoot = Vec3(0.18f, -0.88f, 0.68f)
        )
        val curled = flat.copy(
            head = Vec3(0f, -0.24f, -0.34f),
            neck = Vec3(0f, -0.38f, -0.30f),
            chest = Vec3(0f, -0.54f, -0.18f),
            leftShoulder = Vec3(-0.24f, -0.44f, -0.24f),
            rightShoulder = Vec3(0.24f, -0.44f, -0.24f),
            leftElbow = Vec3(-0.28f, -0.26f, -0.14f),
            rightElbow = Vec3(0.28f, -0.26f, -0.14f),
            leftHand = Vec3(-0.16f, -0.22f, -0.28f),
            rightHand = Vec3(0.16f, -0.22f, -0.28f)
        )
        return flat.lerp(curled, t, t)
    }

    private fun plank(t: Float): RigPose3D {
        val lift = t * 0.04f
        return RigPose3D(
            head = Vec3(0f, -0.44f + lift, -0.66f),
            neck = Vec3(0f, -0.48f + lift, -0.50f),
            chest = Vec3(0f, -0.50f + lift, -0.30f),
            lowerBack = Vec3(0f, -0.54f + lift, 0.02f),
            pelvis = Vec3(0f, -0.58f + lift, 0.22f),
            leftShoulder = Vec3(-0.24f, -0.50f + lift, -0.40f),
            rightShoulder = Vec3(0.24f, -0.50f + lift, -0.40f),
            leftElbow = Vec3(-0.24f, -0.86f, -0.40f),
            rightElbow = Vec3(0.24f, -0.86f, -0.40f),
            leftHand = Vec3(-0.16f, -0.88f, -0.68f),
            rightHand = Vec3(0.16f, -0.88f, -0.68f),
            leftHip = Vec3(-0.14f, -0.58f + lift, 0.22f),
            rightHip = Vec3(0.14f, -0.58f + lift, 0.22f),
            leftKnee = Vec3(-0.14f, -0.72f, 0.58f),
            rightKnee = Vec3(0.14f, -0.72f, 0.58f),
            leftFoot = Vec3(-0.14f, -0.88f, 0.90f),
            rightFoot = Vec3(0.14f, -0.88f, 0.90f),
            contractionIntensity = 0.65f + 0.35f * t
        )
    }

    private fun hangingLegRaise(t: Float): RigPose3D {
        val bottom = RigPose3D(
            head = Vec3(0f, 0.42f, 0f),
            neck = Vec3(0f, 0.26f, 0f),
            chest = Vec3(0f, 0.08f, 0f),
            lowerBack = Vec3(0f, -0.16f, 0f),
            pelvis = Vec3(0f, -0.34f, 0f),
            leftShoulder = Vec3(-0.26f, 0.22f, 0f),
            rightShoulder = Vec3(0.26f, 0.22f, 0f),
            leftElbow = Vec3(-0.30f, 0.56f, 0.02f),
            rightElbow = Vec3(0.30f, 0.56f, 0.02f),
            leftHand = Vec3(-0.32f, 0.88f, 0.02f),
            rightHand = Vec3(0.32f, 0.88f, 0.02f),
            leftHip = Vec3(-0.14f, -0.34f, 0f),
            rightHip = Vec3(0.14f, -0.34f, 0f),
            leftKnee = Vec3(-0.14f, -0.68f, 0.04f),
            rightKnee = Vec3(0.14f, -0.68f, 0.04f),
            leftFoot = Vec3(-0.14f, -0.96f, 0.06f),
            rightFoot = Vec3(0.14f, -0.96f, 0.06f),
            propType = ScenePropType.PULL_UP_BAR
        )
        val raised = bottom.copy(
            lowerBack = Vec3(0f, -0.14f, -0.06f),
            pelvis = Vec3(0f, -0.26f, 0.08f),
            leftHip = Vec3(-0.14f, -0.26f, 0.08f),
            rightHip = Vec3(0.14f, -0.26f, 0.08f),
            leftKnee = Vec3(-0.14f, -0.12f, 0.46f),
            rightKnee = Vec3(0.14f, -0.12f, 0.46f),
            leftFoot = Vec3(-0.14f, 0.02f, 0.82f),
            rightFoot = Vec3(0.14f, 0.02f, 0.82f)
        )
        return bottom.lerp(raised, t, t)
    }

    private fun kettlebellSwing(t: Float): RigPose3D {
        val hinge = RigPose3D(
            head = Vec3(0f, 0.28f, 0.48f),
            neck = Vec3(0f, 0.16f, 0.36f),
            chest = Vec3(0f, 0.04f, 0.18f),
            lowerBack = Vec3(0f, -0.10f, -0.08f),
            pelvis = Vec3(0f, -0.20f, -0.30f),
            leftShoulder = Vec3(-0.25f, 0.12f, 0.26f),
            rightShoulder = Vec3(0.25f, 0.12f, 0.26f),
            leftElbow = Vec3(-0.16f, -0.16f, 0.06f),
            rightElbow = Vec3(0.16f, -0.16f, 0.06f),
            leftHand = Vec3(-0.08f, -0.44f, -0.14f),
            rightHand = Vec3(0.08f, -0.44f, -0.14f),
            leftHip = Vec3(-0.16f, -0.20f, -0.30f),
            rightHip = Vec3(0.16f, -0.20f, -0.30f),
            leftKnee = Vec3(-0.20f, -0.50f, 0.10f),
            rightKnee = Vec3(0.20f, -0.50f, 0.10f),
            leftFoot = Vec3(-0.22f, -0.95f, 0.02f),
            rightFoot = Vec3(0.22f, -0.95f, 0.02f)
        )
        val swingTop = standingBase().copy(
            leftElbow = Vec3(-0.14f, 0.56f, 0.34f),
            rightElbow = Vec3(0.14f, 0.56f, 0.34f),
            leftHand = Vec3(-0.08f, 0.54f, 0.64f),
            rightHand = Vec3(0.08f, 0.54f, 0.64f)
        )
        return hinge.lerp(swingTop, t, t)
    }

    private fun legExtension(t: Float): RigPose3D {
        val bent = RigPose3D(
            head = Vec3(0f, 0.50f, -0.22f),
            neck = Vec3(0f, 0.34f, -0.22f),
            chest = Vec3(0f, 0.16f, -0.22f),
            lowerBack = Vec3(0f, -0.08f, -0.22f),
            pelvis = Vec3(0f, -0.22f, -0.18f),
            leftShoulder = Vec3(-0.24f, 0.28f, -0.22f),
            rightShoulder = Vec3(0.24f, 0.28f, -0.22f),
            leftElbow = Vec3(-0.28f, -0.02f, -0.16f),
            rightElbow = Vec3(0.28f, -0.02f, -0.16f),
            leftHand = Vec3(-0.28f, -0.26f, -0.06f),
            rightHand = Vec3(0.28f, -0.26f, -0.06f),
            leftHip = Vec3(-0.16f, -0.22f, -0.18f),
            rightHip = Vec3(0.16f, -0.22f, -0.18f),
            leftKnee = Vec3(-0.18f, -0.24f, 0.28f),
            rightKnee = Vec3(0.18f, -0.24f, 0.28f),
            leftFoot = Vec3(-0.18f, -0.74f, 0.20f),
            rightFoot = Vec3(0.18f, -0.74f, 0.20f),
            propType = ScenePropType.FLAT_BENCH
        )
        val extended = bent.copy(
            leftFoot = Vec3(-0.18f, -0.22f, 0.78f),
            rightFoot = Vec3(0.18f, -0.22f, 0.78f)
        )
        return bent.lerp(extended, t, t)
    }

    private fun legCurl(t: Float): RigPose3D {
        val straight = RigPose3D(
            head = Vec3(0f, -0.10f, -0.66f),
            neck = Vec3(0f, -0.16f, -0.50f),
            chest = Vec3(0f, -0.20f, -0.26f),
            lowerBack = Vec3(0f, -0.22f, 0.00f),
            pelvis = Vec3(0f, -0.22f, 0.20f),
            leftShoulder = Vec3(-0.24f, -0.20f, -0.36f),
            rightShoulder = Vec3(0.24f, -0.20f, -0.36f),
            leftElbow = Vec3(-0.30f, -0.30f, -0.52f),
            rightElbow = Vec3(0.30f, -0.30f, -0.52f),
            leftHand = Vec3(-0.22f, -0.34f, -0.66f),
            rightHand = Vec3(0.22f, -0.34f, -0.66f),
            leftHip = Vec3(-0.15f, -0.22f, 0.20f),
            rightHip = Vec3(0.15f, -0.22f, 0.20f),
            leftKnee = Vec3(-0.16f, -0.26f, 0.62f),
            rightKnee = Vec3(0.16f, -0.26f, 0.62f),
            leftFoot = Vec3(-0.16f, -0.30f, 1.02f),
            rightFoot = Vec3(0.16f, -0.30f, 1.02f),
            propType = ScenePropType.FLAT_BENCH
        )
        val curled = straight.copy(
            leftFoot = Vec3(-0.16f, 0.14f, 0.42f),
            rightFoot = Vec3(0.16f, 0.14f, 0.42f)
        )
        return straight.lerp(curled, t, t)
    }

    private fun calfRaise(t: Float): RigPose3D {
        val base = standingBase()
        val lift = 0.13f
        val raised = base.copy(
            head = base.head.copy(y = base.head.y + lift),
            neck = base.neck.copy(y = base.neck.y + lift),
            chest = base.chest.copy(y = base.chest.y + lift),
            lowerBack = base.lowerBack.copy(y = base.lowerBack.y + lift),
            pelvis = base.pelvis.copy(y = base.pelvis.y + lift),
            leftShoulder = base.leftShoulder.copy(y = base.leftShoulder.y + lift),
            rightShoulder = base.rightShoulder.copy(y = base.rightShoulder.y + lift),
            leftElbow = base.leftElbow.copy(y = base.leftElbow.y + lift),
            rightElbow = base.rightElbow.copy(y = base.rightElbow.y + lift),
            leftHand = base.leftHand.copy(y = base.leftHand.y + lift),
            rightHand = base.rightHand.copy(y = base.rightHand.y + lift),
            leftHip = base.leftHip.copy(y = base.leftHip.y + lift),
            rightHip = base.rightHip.copy(y = base.rightHip.y + lift),
            leftKnee = base.leftKnee.copy(y = base.leftKnee.y + lift),
            rightKnee = base.rightKnee.copy(y = base.rightKnee.y + lift),
            leftFoot = base.leftFoot.copy(y = -0.92f, z = 0.08f),
            rightFoot = base.rightFoot.copy(y = -0.92f, z = 0.08f)
        )
        return base.lerp(raised, t, t)
    }

    private fun overheadTricepExt(t: Float): RigPose3D {
        val stretched = standingBase().copy(
            leftElbow = Vec3(-0.18f, 0.86f, 0.06f),
            rightElbow = Vec3(0.18f, 0.86f, 0.06f),
            leftHand = Vec3(-0.10f, 0.62f, -0.14f),
            rightHand = Vec3(0.10f, 0.62f, -0.14f)
        )
        val extended = stretched.copy(
            leftElbow = Vec3(-0.16f, 0.90f, 0.06f),
            rightElbow = Vec3(0.16f, 0.90f, 0.06f),
            leftHand = Vec3(-0.10f, 1.20f, 0.04f),
            rightHand = Vec3(0.10f, 1.20f, 0.04f)
        )
        return stretched.lerp(extended, t, t)
    }

    private fun shrug(t: Float): RigPose3D {
        val base = standingBase()
        val lifted = base.copy(
            leftShoulder = base.leftShoulder.copy(y = base.leftShoulder.y + 0.11f),
            rightShoulder = base.rightShoulder.copy(y = base.rightShoulder.y + 0.11f),
            leftElbow = base.leftElbow.copy(y = base.leftElbow.y + 0.10f),
            rightElbow = base.rightElbow.copy(y = base.rightElbow.y + 0.10f),
            leftHand = base.leftHand.copy(y = base.leftHand.y + 0.10f),
            rightHand = base.rightHand.copy(y = base.rightHand.y + 0.10f)
        )
        return base.lerp(lifted, t, t)
    }

    private fun gluteKickback(t: Float): RigPose3D {
        val start = standingBase().copy(
            head = Vec3(0f, 0.78f, 0.16f),
            neck = Vec3(0f, 0.62f, 0.14f),
            chest = Vec3(0f, 0.44f, 0.10f),
            leftElbow = Vec3(-0.22f, 0.46f, 0.34f),
            rightElbow = Vec3(0.22f, 0.46f, 0.34f),
            leftHand = Vec3(-0.18f, 0.44f, 0.58f),
            rightHand = Vec3(0.18f, 0.44f, 0.58f),
            propType = ScenePropType.CABLE_MID
        )
        val kicked = start.copy(
            rightKnee = Vec3(0.16f, -0.34f, -0.34f),
            rightFoot = Vec3(0.16f, -0.46f, -0.76f)
        )
        return start.lerp(kicked, t, t)
    }

    private fun sidePlank(t: Float): RigPose3D {
        val lift = t * 0.08f
        return RigPose3D(
            head = Vec3(-0.62f, -0.32f + lift, 0f),
            neck = Vec3(-0.46f, -0.38f + lift, 0f),
            chest = Vec3(-0.24f, -0.44f + lift, 0f),
            lowerBack = Vec3(0.04f, -0.50f + lift, 0f),
            pelvis = Vec3(0.24f, -0.54f + lift, 0f),
            leftShoulder = Vec3(-0.34f, -0.52f + lift, 0f),
            rightShoulder = Vec3(-0.32f, -0.26f + lift, 0f),
            leftElbow = Vec3(-0.34f, -0.88f, 0f),
            rightElbow = Vec3(-0.18f, -0.14f + lift, 0.06f),
            leftHand = Vec3(-0.34f, -0.88f, 0.28f),
            rightHand = Vec3(0.10f, -0.34f + lift, 0.06f),
            leftHip = Vec3(0.24f, -0.60f + lift, 0f),
            rightHip = Vec3(0.24f, -0.46f + lift, 0f),
            leftKnee = Vec3(0.58f, -0.74f + lift * 0.5f, 0f),
            rightKnee = Vec3(0.58f, -0.64f + lift * 0.5f, 0f),
            leftFoot = Vec3(0.88f, -0.88f, 0f),
            rightFoot = Vec3(0.88f, -0.80f, 0f),
            contractionIntensity = 0.65f + 0.35f * t
        )
    }

    private fun externalRotation(t: Float): RigPose3D {
        val inward = standingBase().copy(
            leftElbow = Vec3(-0.28f, 0.32f, 0.04f),
            rightElbow = Vec3(0.28f, 0.32f, 0.04f),
            leftHand = Vec3(-0.08f, 0.32f, 0.32f),
            rightHand = Vec3(0.08f, 0.32f, 0.32f),
            propType = ScenePropType.CABLE_MID
        )
        val rotatedOut = inward.copy(
            leftHand = Vec3(-0.56f, 0.34f, 0.16f),
            rightHand = Vec3(0.56f, 0.34f, 0.16f)
        )
        return inward.lerp(rotatedOut, t, t)
    }

    private fun farmersCarry(t: Float): RigPose3D {
        val leftForward = standingBase().copy(
            leftKnee = Vec3(-0.17f, -0.46f, 0.20f),
            leftFoot = Vec3(-0.18f, -0.92f, 0.28f),
            rightKnee = Vec3(0.17f, -0.50f, -0.14f),
            rightFoot = Vec3(0.18f, -0.95f, -0.24f)
        )
        val rightForward = standingBase().copy(
            leftKnee = Vec3(-0.17f, -0.50f, -0.14f),
            leftFoot = Vec3(-0.18f, -0.95f, -0.24f),
            rightKnee = Vec3(0.17f, -0.46f, 0.20f),
            rightFoot = Vec3(0.18f, -0.92f, 0.28f)
        )
        return leftForward.lerp(rightForward, t, 0.65f)
    }

    private fun birdDog(t: Float): RigPose3D {
        val tabletop = RigPose3D(
            head = Vec3(0f, -0.24f, -0.62f),
            neck = Vec3(0f, -0.32f, -0.46f),
            chest = Vec3(0f, -0.36f, -0.24f),
            lowerBack = Vec3(0f, -0.38f, 0.04f),
            pelvis = Vec3(0f, -0.40f, 0.24f),
            leftShoulder = Vec3(-0.22f, -0.36f, -0.34f),
            rightShoulder = Vec3(0.22f, -0.36f, -0.34f),
            leftElbow = Vec3(-0.22f, -0.62f, -0.34f),
            rightElbow = Vec3(0.22f, -0.62f, -0.34f),
            leftHand = Vec3(-0.22f, -0.88f, -0.34f),
            rightHand = Vec3(0.22f, -0.88f, -0.34f),
            leftHip = Vec3(-0.14f, -0.40f, 0.24f),
            rightHip = Vec3(0.14f, -0.40f, 0.24f),
            leftKnee = Vec3(-0.16f, -0.86f, 0.24f),
            rightKnee = Vec3(0.16f, -0.86f, 0.24f),
            leftFoot = Vec3(-0.16f, -0.88f, 0.62f),
            rightFoot = Vec3(0.16f, -0.88f, 0.62f)
        )
        val extended = tabletop.copy(
            leftElbow = Vec3(-0.18f, -0.32f, -0.68f),
            leftHand = Vec3(-0.16f, -0.28f, -0.98f),
            rightKnee = Vec3(0.14f, -0.38f, 0.62f),
            rightFoot = Vec3(0.14f, -0.36f, 0.96f)
        )
        return tabletop.lerp(extended, t, t)
    }
}
