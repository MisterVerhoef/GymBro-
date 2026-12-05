package com.example.ui.animation3d

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.EquipmentVariation
import com.example.data.model.Exercise
import com.example.data.model.MuscleGroup
import com.example.data.model.OverloadRiskLevel
import com.example.data.model.OverloadZone
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.HotCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.OledBlack
import com.example.ui.theme.PureOledBlack
import com.example.ui.theme.PureStageWhite
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoltLime
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min

private data class ProjectedPoint(
    val x: Float,
    val y: Float,
    val depth: Float,
    val scale: Float
)

private sealed interface DrawPrimitive3D {
    val sortDepth: Float

    data class Capsule(
        val a: ProjectedPoint,
        val b: ProjectedPoint,
        val baseRadius: Float,
        val color: Color,
        val glowColor: Color?,
        val glowAlpha: Float,
        override val sortDepth: Float
    ) : DrawPrimitive3D

    data class Sphere(
        val center: ProjectedPoint,
        val baseRadius: Float,
        val color: Color,
        val glowColor: Color?,
        val glowAlpha: Float,
        override val sortDepth: Float
    ) : DrawPrimitive3D

    data class OverloadHalo(
        val center: ProjectedPoint,
        val baseRadius: Float,
        val color: Color,
        val pulse: Float,
        override val sortDepth: Float
    ) : DrawPrimitive3D

    data class Line3D(
        val a: ProjectedPoint,
        val b: ProjectedPoint,
        val strokeWidth: Float,
        val color: Color,
        override val sortDepth: Float
    ) : DrawPrimitive3D
}

/**
 * Interactive 3D biomechanical viewer with real-time perspective projection,
 * painter's-algorithm depth sorting, dynamic equipment rendering (Barbell, Dumbbell,
 * Kettlebell, Cable, etc.), 360-degree touch orbit, and color-coded trained & overloaded muscles.
 */
@Composable
fun Exercise3DViewer(
    exercise: Exercise,
    selectedEquipment: EquipmentVariation,
    personalInjuryMatch: Boolean = false,
    modifier: Modifier = Modifier
) {
    var yawDeg by remember(exercise.id) { mutableFloatStateOf(32f) }
    var pitchDeg by remember(exercise.id) { mutableFloatStateOf(12f) }
    var isPlaying by remember { mutableStateOf(true) }
    var isSlowMotion by remember { mutableStateOf(false) }
    var showOverloadOverlay by remember { mutableStateOf(true) }
    var phase by remember(exercise.id) { mutableFloatStateOf(0f) }

    // Continuous 60fps animation clock supporting pause & 0.5x slow motion
    LaunchedEffect(isPlaying, isSlowMotion, exercise.id) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val deltaSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val speedMultiplier = if (isSlowMotion) 0.45f else 1.0f
                    phase = (phase + deltaSec * 0.42f * speedMultiplier) % 1f
                }
                lastNanos = frameNanos
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "overload_pulse")
    val warningPulse by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val overloadAccent = when {
        personalInjuryMatch -> HotCrimson
        exercise.overloadLevel == OverloadRiskLevel.HIGH -> HotCrimson
        exercise.overloadLevel == OverloadRiskLevel.MODERATE -> SolarAmber
        else -> CyberCyan
    }

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        accentColor = if (personalInjuryMatch || exercise.overloadLevel == OverloadRiskLevel.HIGH) HotCrimson else CyberCyan,
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header row: 3D badge + camera angle presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.ViewInAr,
                        contentDescription = null,
                        tint = VoltLime,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.detail_3d_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite
                    )
                }

                // Quick camera angle buttons
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    CameraAnglePill("3D", yawDeg in 20f..55f, "cam_3d") {
                        yawDeg = 34f
                        pitchDeg = 12f
                    }
                    CameraAnglePill("Zij", yawDeg in 75f..105f, "cam_side") {
                        yawDeg = 90f
                        pitchDeg = 6f
                    }
                    CameraAnglePill("Voor", yawDeg <= 15f || yawDeg >= 345f, "cam_front") {
                        yawDeg = 0f
                        pitchDeg = 8f
                    }
                    CameraAnglePill("Achter", yawDeg in 165f..195f, "cam_back") {
                        yawDeg = 180f
                        pitchDeg = 8f
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3D Interactive Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF0E1522),
                                Color(0xFF04060A),
                                PureOledBlack
                            )
                        )
                    )
                    .border(1.dp, GlassBorderBright.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                    .testTag("exercise_3d_canvas")
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            yawDeg = ((yawDeg + dragAmount.x * 0.55f) % 360f + 360f) % 360f
                            pitchDeg = (pitchDeg + dragAmount.y * 0.35f).coerceIn(-30f, 45f)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pose = Exercise3DKinematics.computePose(exercise.motionType, phase)
                    val yawRad = (yawDeg * PI / 180.0).toFloat()
                    val pitchRad = (pitchDeg * PI / 180.0).toFloat()

                    fun project(v: Vec3): ProjectedPoint {
                        val rotated = v.rotateY(yawRad).rotateX(pitchRad)
                        val cameraDist = 3.55f
                        val zDist = max(0.8f, cameraDist - rotated.z)
                        val fov = min(size.width, size.height) * 0.92f
                        val scale = fov / zDist
                        val sx = size.width * 0.5f + rotated.x * scale
                        val sy = size.height * 0.52f - rotated.y * scale
                        return ProjectedPoint(sx, sy, rotated.z, scale)
                    }

                    // 1. Draw futuristic 3D perspective floor grid
                    drawFloorGrid(::project)

                    // 2. Collect all 3D scene primitives
                    val primitives = mutableListOf<DrawPrimitive3D>()
                    addSceneProps(pose.propType, ::project, primitives)
                    addBodyPrimitives(
                        pose = pose,
                        exercise = exercise,
                        showOverload = showOverloadOverlay,
                        personalInjuryMatch = personalInjuryMatch,
                        warningPulse = warningPulse,
                        project = ::project,
                        out = primitives
                    )
                    addEquipmentPrimitives(
                        pose = pose,
                        equipment = selectedEquipment,
                        project = ::project,
                        out = primitives
                    )

                    // 3. Sort back-to-front (lower rotated Z is further away)
                    primitives.sortBy { it.sortDepth }

                    // 4. Render sorted 3D scene
                    primitives.forEach { prim ->
                        when (prim) {
                            is DrawPrimitive3D.Line3D -> {
                                drawLine(
                                    color = prim.color,
                                    start = Offset(prim.a.x, prim.a.y),
                                    end = Offset(prim.b.x, prim.b.y),
                                    strokeWidth = prim.strokeWidth,
                                    cap = StrokeCap.Round
                                )
                            }

                            is DrawPrimitive3D.Capsule -> {
                                val avgScale = (prim.a.scale + prim.b.scale) * 0.5f
                                val stroke = (prim.baseRadius * avgScale).coerceAtLeast(3f)
                                if (prim.glowColor != null && prim.glowAlpha > 0.02f) {
                                    drawLine(
                                        color = prim.glowColor.copy(alpha = prim.glowAlpha * 0.34f),
                                        start = Offset(prim.a.x, prim.a.y),
                                        end = Offset(prim.b.x, prim.b.y),
                                        strokeWidth = stroke * 2.15f,
                                        cap = StrokeCap.Round
                                    )
                                }
                                // Shaded 3D capsule body
                                drawLine(
                                    color = prim.color,
                                    start = Offset(prim.a.x, prim.a.y),
                                    end = Offset(prim.b.x, prim.b.y),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                                // Specular liquid-glass rim highlight along capsule
                                drawLine(
                                    color = PureStageWhite.copy(alpha = 0.28f),
                                    start = Offset(prim.a.x - stroke * 0.14f, prim.a.y - stroke * 0.14f),
                                    end = Offset(prim.b.x - stroke * 0.14f, prim.b.y - stroke * 0.14f),
                                    strokeWidth = (stroke * 0.28f).coerceAtLeast(1.5f),
                                    cap = StrokeCap.Round
                                )
                            }

                            is DrawPrimitive3D.Sphere -> {
                                val radius = (prim.baseRadius * prim.center.scale).coerceAtLeast(3f)
                                val c = Offset(prim.center.x, prim.center.y)
                                if (prim.glowColor != null && prim.glowAlpha > 0.02f) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                prim.glowColor.copy(alpha = prim.glowAlpha * 0.55f),
                                                Color.Transparent
                                            ),
                                            center = c,
                                            radius = radius * 2.4f
                                        ),
                                        radius = radius * 2.4f,
                                        center = c
                                    )
                                }
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            PureWhite.copy(alpha = 0.85f),
                                            prim.color,
                                            prim.color.copy(alpha = 0.65f)
                                        ),
                                        center = Offset(c.x - radius * 0.28f, c.y - radius * 0.28f),
                                        radius = radius * 1.35f
                                    ),
                                    radius = radius,
                                    center = c
                                )
                            }

                            is DrawPrimitive3D.OverloadHalo -> {
                                val r = (prim.baseRadius * prim.center.scale).coerceAtLeast(8f)
                                val c = Offset(prim.center.x, prim.center.y)
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            prim.color.copy(alpha = 0.45f * prim.pulse),
                                            prim.color.copy(alpha = 0.12f * prim.pulse),
                                            Color.Transparent
                                        ),
                                        center = c,
                                        radius = r * (1.8f + prim.pulse * 0.7f)
                                    ),
                                    radius = r * (1.8f + prim.pulse * 0.7f),
                                    center = c
                                )
                                drawCircle(
                                    color = prim.color.copy(alpha = 0.9f),
                                    radius = r * (0.95f + prim.pulse * 0.35f),
                                    center = c,
                                    style = Stroke(width = 2.4.dp.toPx())
                                )
                            }
                        }
                    }
                }

                // Top-left active equipment & drag hint chip
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(OledBlack.copy(alpha = 0.68f))
                        .border(1.dp, VoltLime.copy(alpha = 0.4f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedEquipment.shortLabel} • ${stringResource(R.string.detail_3d_hint)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VoltLime
                    )
                }

                // Bottom-right playback & overlay glass controls
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (exercise.overloadZone != OverloadZone.NONE) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .defaultMinSize(48.dp, 48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (showOverloadOverlay) overloadAccent.copy(alpha = 0.28f)
                                    else GlassSurfaceDark.copy(alpha = 0.8f)
                                )
                                .border(
                                    1.dp,
                                    if (showOverloadOverlay) overloadAccent else GlassBorderBright.copy(alpha = 0.25f),
                                    CircleShape
                                )
                                .testTag("toggle_overload_3d")
                                .clickable { showOverloadOverlay = !showOverloadOverlay },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = stringResource(R.string.detail_legend_overload),
                                tint = if (showOverloadOverlay) overloadAccent else MutedSlate,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isSlowMotion) CyberCyan.copy(alpha = 0.25f)
                                else GlassSurfaceDark.copy(alpha = 0.85f)
                            )
                            .border(
                                1.dp,
                                if (isSlowMotion) CyberCyan else GlassBorderBright.copy(alpha = 0.25f),
                                RoundedCornerShape(50)
                            )
                            .testTag("toggle_speed_3d")
                            .clickable { isSlowMotion = !isSlowMotion }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = stringResource(R.string.cd_speed),
                                tint = if (isSlowMotion) CyberCyan else PureWhite,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (isSlowMotion) "0.5x" else "1.0x",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSlowMotion) CyberCyan else PureWhite
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .defaultMinSize(48.dp, 48.dp)
                            .clip(CircleShape)
                            .background(VoltLime)
                            .testTag("toggle_play_3d")
                            .clickable { isPlaying = !isPlaying },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_pause),
                            tint = OledBlack,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Color-coded muscle & overload legend row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(
                    color = CyberCyan,
                    label = stringResource(R.string.detail_legend_primary)
                )
                LegendDot(
                    color = ElectricIndigo,
                    label = stringResource(R.string.detail_legend_secondary)
                )
                LegendDot(
                    color = if (personalInjuryMatch || exercise.overloadLevel == OverloadRiskLevel.HIGH) {
                        HotCrimson
                    } else {
                        SolarAmber
                    },
                    label = if (exercise.overloadZone != OverloadZone.NONE) {
                        exercise.overloadZone.displayName
                    } else {
                        stringResource(R.string.detail_legend_overload)
                    }
                )
            }
        }
    }
}

@Composable
private fun CameraAnglePill(
    label: String,
    active: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (active) VoltLime.copy(alpha = 0.22f) else PureWhite.copy(alpha = 0.06f))
            .border(
                1.dp,
                if (active) VoltLime.copy(alpha = 0.7f) else GlassBorderBright.copy(alpha = 0.16f),
                RoundedCornerShape(50)
            )
            .testTag(tag)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) VoltLime else PureWhite,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PureWhite.copy(alpha = 0.9f),
            maxLines = 1
        )
    }
}

private fun DrawScope.drawFloorGrid(project: (Vec3) -> ProjectedPoint) {
    val floorY = -0.98f
    val gridLines = -3..3
    val spacing = 0.36f
    val extent = 3 * spacing
    val gridColor = CyberCyan.copy(alpha = 0.14f)

    for (i in gridLines) {
        val offset = i * spacing
        val a1 = project(Vec3(offset, floorY, -extent))
        val b1 = project(Vec3(offset, floorY, extent))
        drawLine(gridColor, Offset(a1.x, a1.y), Offset(b1.x, b1.y), strokeWidth = 1.2f)

        val a2 = project(Vec3(-extent, floorY, offset))
        val b2 = project(Vec3(extent, floorY, offset))
        drawLine(gridColor, Offset(a2.x, a2.y), Offset(b2.x, b2.y), strokeWidth = 1.2f)
    }
}

private fun addSceneProps(
    propType: ScenePropType,
    project: (Vec3) -> ProjectedPoint,
    out: MutableList<DrawPrimitive3D>
) {
    val frameColor = Color(0xFF2B3548)
    val padColor = Color(0xFF1D2434)

    fun addBar(a: Vec3, b: Vec3, radius: Float, color: Color = frameColor) {
        val pa = project(a)
        val pb = project(b)
        out += DrawPrimitive3D.Capsule(pa, pb, radius, color, null, 0f, (pa.depth + pb.depth) * 0.5f - 0.05f)
    }

    when (propType) {
        ScenePropType.FLAT_BENCH -> {
            addBar(Vec3(0f, -0.34f, -0.78f), Vec3(0f, -0.34f, 0.36f), 0.14f, padColor)
            addBar(Vec3(0f, -0.38f, -0.62f), Vec3(0f, -0.96f, -0.62f), 0.035f)
            addBar(Vec3(0f, -0.38f, 0.24f), Vec3(0f, -0.96f, 0.24f), 0.035f)
        }
        ScenePropType.PULL_UP_BAR -> {
            addBar(Vec3(-0.72f, 0.90f, 0.02f), Vec3(0.72f, 0.90f, 0.02f), 0.035f, Color(0xFF5D6A82))
            addBar(Vec3(-0.70f, 0.90f, 0.02f), Vec3(-0.70f, -0.96f, 0.02f), 0.03f)
            addBar(Vec3(0.70f, 0.90f, 0.02f), Vec3(0.70f, -0.96f, 0.02f), 0.03f)
        }
        ScenePropType.DIP_BARS -> {
            addBar(Vec3(-0.38f, -0.02f, -0.32f), Vec3(-0.38f, -0.02f, 0.34f), 0.032f, Color(0xFF5D6A82))
            addBar(Vec3(0.38f, -0.02f, -0.32f), Vec3(0.38f, -0.02f, 0.34f), 0.032f, Color(0xFF5D6A82))
            addBar(Vec3(-0.38f, -0.02f, -0.24f), Vec3(-0.38f, -0.96f, -0.24f), 0.03f)
            addBar(Vec3(0.38f, -0.02f, -0.24f), Vec3(0.38f, -0.96f, -0.24f), 0.03f)
        }
        ScenePropType.CABLE_HIGH, ScenePropType.CABLE_MID -> {
            addBar(Vec3(0f, -0.96f, 0.88f), Vec3(0f, 1.05f, 0.88f), 0.04f)
        }
        ScenePropType.LEG_PRESS_SLED -> {
            addBar(Vec3(0f, -0.42f, -0.04f), Vec3(0f, 0.04f, -0.62f), 0.14f, padColor)
            addBar(Vec3(-0.36f, 0.10f, 0.60f), Vec3(0.36f, 0.60f, 0.84f), 0.05f, Color(0xFF42506A))
        }
        ScenePropType.NONE -> Unit
    }
}

private fun addBodyPrimitives(
    pose: RigPose3D,
    exercise: Exercise,
    showOverload: Boolean,
    personalInjuryMatch: Boolean,
    warningPulse: Float,
    project: (Vec3) -> ProjectedPoint,
    out: MutableList<DrawPrimitive3D>
) {
    val neutralLimb = Color(0xFF3E485C)
    val neutralJoint = Color(0xFF6B7790)

    val overloadColor = when {
        personalInjuryMatch -> HotCrimson
        exercise.overloadLevel == OverloadRiskLevel.HIGH -> HotCrimson
        exercise.overloadLevel == OverloadRiskLevel.MODERATE -> SolarAmber
        else -> Color.Transparent
    }
    val hasActiveOverload = showOverload &&
        exercise.overloadZone != OverloadZone.NONE &&
        (personalInjuryMatch || exercise.overloadLevel != OverloadRiskLevel.LOW)

    fun muscleColor(vararg groups: MuscleGroup): Pair<Color, Color?> {
        val isPrimary = groups.any { it == exercise.primaryMuscle }
        if (isPrimary) return CyberCyan to CyberCyan
        val isSecondary = groups.any { it in exercise.secondaryMuscles }
        if (isSecondary) return ElectricIndigo to ElectricIndigo
        return neutralLimb to null
    }

    fun addSegment(
        a: Vec3,
        b: Vec3,
        radius: Float,
        vararg groups: MuscleGroup,
        forceOverload: Boolean = false
    ) {
        val pa = project(a)
        val pb = project(b)
        val (baseCol, baseGlow) = muscleColor(*groups)
        val finalColor = if (forceOverload) overloadColor else baseCol
        val finalGlow = if (forceOverload) overloadColor else baseGlow
        val glowAlpha = if (forceOverload) warningPulse else (0.45f + pose.contractionIntensity * 0.55f)
        out += DrawPrimitive3D.Capsule(
            a = pa,
            b = pb,
            baseRadius = radius,
            color = finalColor,
            glowColor = finalGlow,
            glowAlpha = glowAlpha,
            sortDepth = (pa.depth + pb.depth) * 0.5f
        )
    }

    fun addJoint(p: Vec3, radius: Float, color: Color = neutralJoint, glow: Color? = null) {
        val pp = project(p)
        out += DrawPrimitive3D.Sphere(
            center = pp,
            baseRadius = radius,
            color = color,
            glowColor = glow,
            glowAlpha = if (glow != null) warningPulse else 0f,
            sortDepth = pp.depth + 0.01f
        )
    }

    fun addOverloadZoneHalo(p: Vec3, radius: Float) {
        if (!hasActiveOverload) return
        val pp = project(p)
        out += DrawPrimitive3D.OverloadHalo(
            center = pp,
            baseRadius = radius,
            color = overloadColor,
            pulse = warningPulse,
            sortDepth = pp.depth + 0.08f
        )
    }

    val lowerBackOverload = hasActiveOverload && exercise.overloadZone == OverloadZone.LOWER_BACK
    val shoulderOverload = hasActiveOverload && exercise.overloadZone == OverloadZone.SHOULDERS
    val kneeOverload = hasActiveOverload && exercise.overloadZone == OverloadZone.KNEES
    val elbowOverload = hasActiveOverload && exercise.overloadZone == OverloadZone.ELBOWS
    val wristOverload = hasActiveOverload && exercise.overloadZone == OverloadZone.WRISTS

    // Head & Neck
    addJoint(pose.head, 0.105f, Color(0xFF7B879F))
    addSegment(pose.head, pose.neck, 0.048f)

    // Upper Torso (Chest & Back / Lats)
    addSegment(pose.neck, pose.chest, 0.115f, MuscleGroup.CHEST, MuscleGroup.BACK)
    addSegment(pose.leftShoulder, pose.rightShoulder, 0.088f, MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.BACK)
    addSegment(pose.leftShoulder, pose.chest, 0.095f, MuscleGroup.CHEST, MuscleGroup.BACK)
    addSegment(pose.rightShoulder, pose.chest, 0.095f, MuscleGroup.CHEST, MuscleGroup.BACK)

    // Core & Lower Back (Lumbar segment highlights crimson/amber when lower back overload is active!)
    addSegment(
        pose.chest,
        pose.lowerBack,
        0.105f,
        MuscleGroup.CORE,
        MuscleGroup.BACK,
        forceOverload = lowerBackOverload
    )
    addSegment(
        pose.lowerBack,
        pose.pelvis,
        0.102f,
        MuscleGroup.CORE,
        MuscleGroup.GLUTES,
        forceOverload = lowerBackOverload
    )

    // Pelvis & Glutes
    addSegment(pose.leftHip, pose.rightHip, 0.095f, MuscleGroup.GLUTES)
    addSegment(pose.pelvis, pose.leftHip, 0.092f, MuscleGroup.GLUTES)
    addSegment(pose.pelvis, pose.rightHip, 0.092f, MuscleGroup.GLUTES)

    // Upper Arms (Biceps & Triceps)
    addSegment(pose.leftShoulder, pose.leftElbow, 0.068f, MuscleGroup.BICEPS, MuscleGroup.TRICEPS)
    addSegment(pose.rightShoulder, pose.rightElbow, 0.068f, MuscleGroup.BICEPS, MuscleGroup.TRICEPS)

    // Forearms
    addSegment(pose.leftElbow, pose.leftHand, 0.052f, MuscleGroup.BICEPS)
    addSegment(pose.rightElbow, pose.rightHand, 0.052f, MuscleGroup.BICEPS)

    // Thighs (Quads & Hamstrings)
    addSegment(pose.leftHip, pose.leftKnee, 0.086f, MuscleGroup.LEGS, MuscleGroup.GLUTES)
    addSegment(pose.rightHip, pose.rightKnee, 0.086f, MuscleGroup.LEGS, MuscleGroup.GLUTES)

    // Calves
    addSegment(pose.leftKnee, pose.leftFoot, 0.062f, MuscleGroup.LEGS)
    addSegment(pose.rightKnee, pose.rightFoot, 0.062f, MuscleGroup.LEGS)

    // Anatomical Joints
    val shoulderColor = when {
        shoulderOverload -> overloadColor
        exercise.primaryMuscle == MuscleGroup.SHOULDERS -> CyberCyan
        MuscleGroup.SHOULDERS in exercise.secondaryMuscles -> ElectricIndigo
        else -> neutralJoint
    }
    addJoint(pose.leftShoulder, 0.072f, shoulderColor, if (shoulderOverload) overloadColor else null)
    addJoint(pose.rightShoulder, 0.072f, shoulderColor, if (shoulderOverload) overloadColor else null)
    addJoint(pose.leftElbow, 0.050f, if (elbowOverload) overloadColor else neutralJoint)
    addJoint(pose.rightElbow, 0.050f, if (elbowOverload) overloadColor else neutralJoint)
    addJoint(pose.leftHand, 0.044f, if (wristOverload) overloadColor else VoltLime.copy(alpha = 0.85f))
    addJoint(pose.rightHand, 0.044f, if (wristOverload) overloadColor else VoltLime.copy(alpha = 0.85f))
    addJoint(pose.leftKnee, 0.060f, if (kneeOverload) overloadColor else neutralJoint)
    addJoint(pose.rightKnee, 0.060f, if (kneeOverload) overloadColor else neutralJoint)
    addJoint(pose.leftFoot, 0.050f, neutralJoint)
    addJoint(pose.rightFoot, 0.050f, neutralJoint)

    // Dedicated pulsing Overload Halo Ring right on the exact anatomical zone
    when (exercise.overloadZone) {
        OverloadZone.LOWER_BACK -> addOverloadZoneHalo(pose.lowerBack, 0.16f)
        OverloadZone.SHOULDERS -> {
            addOverloadZoneHalo(pose.leftShoulder, 0.13f)
            addOverloadZoneHalo(pose.rightShoulder, 0.13f)
        }
        OverloadZone.KNEES -> {
            addOverloadZoneHalo(pose.leftKnee, 0.12f)
            addOverloadZoneHalo(pose.rightKnee, 0.12f)
        }
        OverloadZone.ELBOWS -> {
            addOverloadZoneHalo(pose.leftElbow, 0.11f)
            addOverloadZoneHalo(pose.rightElbow, 0.11f)
        }
        OverloadZone.WRISTS -> {
            addOverloadZoneHalo(pose.leftHand, 0.10f)
            addOverloadZoneHalo(pose.rightHand, 0.10f)
        }
        OverloadZone.NECK -> addOverloadZoneHalo(pose.neck, 0.12f)
        OverloadZone.NONE -> Unit
    }
}

private fun addEquipmentPrimitives(
    pose: RigPose3D,
    equipment: EquipmentVariation,
    project: (Vec3) -> ProjectedPoint,
    out: MutableList<DrawPrimitive3D>
) {
    val steelColor = Color(0xFFD6E0F0)
    val plateColor = Color(0xFF19202D)

    fun addCap(a: Vec3, b: Vec3, r: Float, color: Color, glow: Color? = null) {
        val pa = project(a)
        val pb = project(b)
        out += DrawPrimitive3D.Capsule(pa, pb, r, color, glow, if (glow != null) 0.7f else 0f, (pa.depth + pb.depth) * 0.5f + 0.04f)
    }

    fun addOrb(p: Vec3, r: Float, color: Color, glow: Color? = null) {
        val pp = project(p)
        out += DrawPrimitive3D.Sphere(pp, r, color, glow, if (glow != null) 0.8f else 0f, pp.depth + 0.05f)
    }

    when (equipment) {
        EquipmentVariation.BARBELL -> {
            val dir = pose.rightHand - pose.leftHand
            val extend = Vec3(dir.x * 0.55f, dir.y * 0.55f, dir.z * 0.55f)
            val leftEnd = pose.leftHand - extend
            val rightEnd = pose.rightHand + extend
            addCap(leftEnd, rightEnd, 0.026f, steelColor, VoltLime)
            // Olympic weight plates on both ends
            addOrb(leftEnd, 0.135f, plateColor, VoltLime)
            addOrb(rightEnd, 0.135f, plateColor, VoltLime)
        }

        EquipmentVariation.DUMBBELL -> {
            val offset = Vec3(0.09f, 0f, 0f)
            addCap(pose.leftHand - offset, pose.leftHand + offset, 0.024f, steelColor)
            addOrb(pose.leftHand - offset, 0.068f, plateColor, VoltLime)
            addOrb(pose.leftHand + offset, 0.068f, plateColor, VoltLime)

            addCap(pose.rightHand - offset, pose.rightHand + offset, 0.024f, steelColor)
            addOrb(pose.rightHand - offset, 0.068f, plateColor, VoltLime)
            addOrb(pose.rightHand + offset, 0.068f, plateColor, VoltLime)
        }

        EquipmentVariation.KETTLEBELL -> {
            val mid = (pose.leftHand + pose.rightHand) * 0.5f
            val bellPos = mid + Vec3(0f, -0.14f, 0.02f)
            addCap(pose.leftHand, pose.rightHand, 0.024f, VoltLime, VoltLime)
            addCap(mid, bellPos, 0.022f, steelColor)
            addOrb(bellPos, 0.125f, plateColor, VoltLime)
        }

        EquipmentVariation.CABLE -> {
            val anchor = when (pose.propType) {
                ScenePropType.CABLE_HIGH -> Vec3(0f, 0.96f, 0.88f)
                ScenePropType.CABLE_MID -> Vec3(0f, 0.02f, 0.88f)
                else -> Vec3(0f, -0.82f, 0.72f)
            }
            val pa = project(anchor)
            val pl = project(pose.leftHand)
            val pr = project(pose.rightHand)
            out += DrawPrimitive3D.Line3D(pa, pl, 3.2f, CyberCyan, (pa.depth + pl.depth) * 0.5f + 0.03f)
            out += DrawPrimitive3D.Line3D(pa, pr, 3.2f, CyberCyan, (pa.depth + pr.depth) * 0.5f + 0.03f)
            addOrb(pose.leftHand, 0.052f, VoltLime, VoltLime)
            addOrb(pose.rightHand, 0.052f, VoltLime, VoltLime)
        }

        EquipmentVariation.MACHINE -> {
            addCap(pose.leftHand, pose.rightHand, 0.030f, Color(0xFF8CA0BC), CyberCyan)
            addOrb(pose.leftHand, 0.064f, VoltLime, VoltLime)
            addOrb(pose.rightHand, 0.064f, VoltLime, VoltLime)
        }

        EquipmentVariation.RESISTANCE_BAND -> {
            val anchor = (pose.leftFoot + pose.rightFoot) * 0.5f
            val pa = project(anchor)
            val pl = project(pose.leftHand)
            val pr = project(pose.rightHand)
            out += DrawPrimitive3D.Line3D(pa, pl, 5.0f, VoltLime, (pa.depth + pl.depth) * 0.5f + 0.03f)
            out += DrawPrimitive3D.Line3D(pa, pr, 5.0f, VoltLime, (pa.depth + pr.depth) * 0.5f + 0.03f)
        }

        EquipmentVariation.BODYWEIGHT -> Unit
    }
}
