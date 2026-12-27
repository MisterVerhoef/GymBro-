package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.PostAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.AiCoachMessage
import com.example.ai.AiCoachUiState
import com.example.ai.AiPlanRequest
import com.example.ai.GeneratedPlanPreview
import com.example.data.model.UserProfile
import com.example.ui.MuscleVolumeSummary
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.HotCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.VoltLime
import com.example.ui.theme.VoltLimeDark

@Composable
fun FloatingAiCoachButton(
    isBusy: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(50))
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        GlassSurfaceElevated.copy(alpha = 0.96f),
                        GlassSurfaceDark.copy(alpha = 0.96f)
                    )
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        CyberCyan.copy(alpha = 0.9f),
                        VoltLime.copy(alpha = 0.95f)
                    )
                ),
                shape = RoundedCornerShape(50)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = VoltLime),
                onClick = onClick
            )
            .testTag("floating_ai_coach_button")
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (isBusy) {
            CircularProgressIndicator(
                color = VoltLime,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(VoltLime, CyberCyan))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = stringResource(R.string.cd_open_ai_coach),
                    tint = VoltLimeDark,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Text(
            text = stringResource(R.string.ai_coach_fab_label),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = PureWhite
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiCoachBottomSheet(
    state: AiCoachUiState,
    userProfile: UserProfile,
    planCount: Int,
    weeklyVolumes: List<MuscleVolumeSummary>,
    onSendMessage: (String) -> Unit,
    onGeneratePlan: (AiPlanRequest) -> Unit,
    onSaveGeneratedPlan: (messageId: String, preview: GeneratedPlanPreview) -> Unit,
    onOpenSavedPlan: (Long) -> Unit,
    onRetry: () -> Unit,
    onResetChat: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var showPlanBuilder by remember { mutableStateOf(false) }

    val totalWeeklySets = remember(weeklyVolumes) { weeklyVolumes.sumOf { it.plannedSets } }
    val isBusy = state.isStreaming || state.isGeneratingPlan

    LaunchedEffect(state.messages.size, state.messages.lastOrNull()?.text?.length) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlassSurfaceDark,
        contentColor = PureWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .imePadding()
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(VoltLime.copy(alpha = 0.28f), CyberCyan.copy(alpha = 0.28f))
                                )
                            )
                            .border(1.2.dp, VoltLime.copy(alpha = 0.75f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = VoltLime,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.ai_coach_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Text(
                            text = stringResource(R.string.ai_coach_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                }

                if (state.messages.isNotEmpty()) {
                    IconButton(
                        onClick = onResetChat,
                        modifier = Modifier.testTag("ai_coach_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.cd_ai_reset),
                            tint = MutedSlate
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("ai_coach_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_ai_close),
                        tint = MutedSlate
                    )
                }
            }

            // Live athlete context strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeonPillBadge(
                    text = if (userProfile.injuredZones.isEmpty()) {
                        "Geen blessures"
                    } else {
                        "${userProfile.injuredZones.size} blessurezone${if (userProfile.injuredZones.size == 1) "" else "s"}"
                    },
                    accentColor = if (userProfile.injuredZones.isEmpty()) SafeEmerald else HotCrimson,
                    icon = if (userProfile.injuredZones.isEmpty()) Icons.Rounded.HealthAndSafety else Icons.Rounded.WarningAmber
                )
                NeonPillBadge(
                    text = "${userProfile.focusMuscles.size} focus-spiergroep${if (userProfile.focusMuscles.size == 1) "" else "en"}",
                    accentColor = VoltLime,
                    icon = Icons.Rounded.AutoAwesome
                )
                NeonPillBadge(
                    text = "$planCount schema's • $totalWeeklySets sets/wk",
                    accentColor = CyberCyan,
                    icon = Icons.Rounded.FitnessCenter
                )
            }

            // Inline AI Plan Builder Drawer
            AnimatedVisibility(visible = showPlanBuilder) {
                AiPlanBuilderCard(
                    userProfile = userProfile,
                    isGenerating = isBusy,
                    onGenerate = { request ->
                        showPlanBuilder = false
                        onGeneratePlan(request)
                    },
                    onClose = { showPlanBuilder = false },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            // Messages or Welcome Quick Actions
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.messages.isEmpty()) {
                    item(key = "welcome_actions") {
                        AiCoachWelcomeGrid(
                            userProfile = userProfile,
                            onOpenPlanBuilder = { showPlanBuilder = true },
                            onAnalyzeVolume = {
                                onSendMessage(
                                    "Analyseer mijn huidige weekvolume, mijn focus-spiergroepen en recente workouts. Waar laat ik resultaat liggen en wat raad je aan om aan te passen?"
                                )
                            },
                            onInjuryAlternatives = {
                                val zones = userProfile.injuredZones.joinToString(", ") { it.displayName }
                                val prompt = if (zones.isNotBlank()) {
                                    "Ik heb last van: $zones. Welke oefeningen in mijn huidige schema's vormen een risico en welke veilige alternatieven uit de GymBro-catalogus raad je aan?"
                                } else {
                                    "Welke gewrichts- en onderrugvriendelijke alternatieven uit de GymBro-catalogus raad je aan om blessures te voorkomen?"
                                }
                                onSendMessage(prompt)
                            },
                            onFormTips = {
                                onSendMessage(
                                    "Geef concrete techniek- en uitvoeringstips voor de belangrijkste compound-oefeningen in mijn schema's, afgestemd op mijn profiel."
                                )
                            }
                        )
                    }
                } else {
                    items(state.messages, key = { it.id }) { message ->
                        AiChatBubble(
                            message = message,
                            onSavePlan = { preview ->
                                onSaveGeneratedPlan(message.id, preview)
                            },
                            onOpenSavedPlan = onOpenSavedPlan
                        )
                    }
                }

                if (state.errorMessage != null) {
                    item(key = "ai_error") {
                        AiErrorBanner(
                            message = state.errorMessage,
                            canRetry = state.lastFailedPrompt != null,
                            onRetry = onRetry
                        )
                    }
                }
            }

            // Bottom quick shortcut + Composer bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GlassSurfaceElevated.copy(alpha = 0.94f))
                    .border(
                        width = 1.dp,
                        color = GlassBorderBright.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.messages.isNotEmpty() && !showPlanBuilder) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiquidGlassChip(
                            label = stringResource(R.string.ai_quick_generate_plan),
                            selected = false,
                            accentColor = VoltLime,
                            leadingIcon = Icons.Rounded.PostAdd,
                            onClick = { showPlanBuilder = true },
                            modifier = Modifier.testTag("ai_shortcut_plan_builder")
                        )
                        LiquidGlassChip(
                            label = stringResource(R.string.ai_quick_analyze_volume),
                            selected = false,
                            accentColor = CyberCyan,
                            leadingIcon = Icons.Rounded.Analytics,
                            onClick = {
                                onSendMessage("Geef een korte update-analyse van mijn weekvolume en focus-spiergroepen.")
                            }
                        )
                        LiquidGlassChip(
                            label = stringResource(R.string.ai_quick_injury_swaps),
                            selected = false,
                            accentColor = HotCrimson,
                            leadingIcon = Icons.Rounded.HealthAndSafety,
                            onClick = {
                                onSendMessage("Welke veilige alternatieven uit mijn GymBro-catalogus passen bij mijn blessurezones?")
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.ai_coach_input_placeholder),
                                maxLines = 1
                            )
                        },
                        maxLines = 3,
                        colors = gymBroTextFieldColors(),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_coach_input")
                    )

                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(
                                if (inputText.isNotBlank() && !isBusy) VoltLime
                                else GlassSurfaceDark
                            )
                            .border(
                                1.dp,
                                if (inputText.isNotBlank() && !isBusy) VoltLime else GlassBorderBright.copy(alpha = 0.25f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = {
                                val text = inputText.trim()
                                if (text.isNotEmpty() && !isBusy) {
                                    inputText = ""
                                    onSendMessage(text)
                                }
                            },
                            enabled = inputText.isNotBlank() && !isBusy,
                            modifier = Modifier.testTag("ai_coach_send_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    color = VoltLime,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = stringResource(R.string.cd_ai_send),
                                    tint = if (inputText.isNotBlank()) VoltLimeDark else MutedSlate,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiCoachWelcomeGrid(
    userProfile: UserProfile,
    onOpenPlanBuilder: () -> Unit,
    onAnalyzeVolume: () -> Unit,
    onInjuryAlternatives: () -> Unit,
    onFormTips: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Waarmee kan ik je vandaag helpen?",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PureWhite
        )
        Text(
            text = "Ik kijk direct mee met jouw profiel, blessures, focus-spiergroepen en trainingsschema's.",
            style = MaterialTheme.typography.bodySmall,
            color = MutedSlate
        )

        QuickCoachActionCard(
            title = stringResource(R.string.ai_quick_generate_plan),
            subtitle = "Maak een compleet blessureveilig schema en sla direct op in GymBro",
            icon = Icons.Rounded.PostAdd,
            accentColor = VoltLime,
            onClick = onOpenPlanBuilder,
            testTag = "ai_quick_generate_plan_card"
        )

        QuickCoachActionCard(
            title = stringResource(R.string.ai_quick_analyze_volume),
            subtitle = "Laat je weekvolume, focus-spiergroepen en recente workouts evalueren",
            icon = Icons.Rounded.Analytics,
            accentColor = CyberCyan,
            onClick = onAnalyzeVolume,
            testTag = "ai_quick_analyze_volume_card"
        )

        QuickCoachActionCard(
            title = stringResource(R.string.ai_quick_injury_swaps),
            subtitle = if (userProfile.injuredZones.isEmpty()) {
                "Vind gewrichts- en onderrugvriendelijke vervangers in de catalogus"
            } else {
                "Veilige alternatieven rondom jouw blessures (${userProfile.injuredZones.joinToString { it.displayName }})"
            },
            icon = Icons.Rounded.HealthAndSafety,
            accentColor = HotCrimson,
            onClick = onInjuryAlternatives,
            testTag = "ai_quick_injury_swaps_card"
        )

        QuickCoachActionCard(
            title = stringResource(R.string.ai_quick_form_tips),
            subtitle = "Krijg stapsgewijze techniek-cues en veelgemaakte fouten uitgelegd",
            icon = Icons.Rounded.School,
            accentColor = ElectricIndigo,
            onClick = onFormTips,
            testTag = "ai_quick_form_tips_card"
        )
    }
}

@Composable
private fun QuickCoachActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    testTag: String
) {
    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        accentColor = accentColor,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.16f))
                    .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiPlanBuilderCard(
    userProfile: UserProfile,
    isGenerating: Boolean,
    onGenerate: (AiPlanRequest) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goals = remember { listOf("Spiergroei (Hypertrofie)", "Maximale Kracht", "Vetverlies & Conditie", "Blessureveilig Onderhoud") }
    val splits = remember(userProfile.focusMuscles) {
        buildList {
            add("Full Body")
            add("Push (Borst/Schouders/Triceps)")
            add("Pull (Rug/Biceps)")
            add("Legs & Core")
            add("Upper Body")
            if (userProfile.focusMuscles.isNotEmpty()) {
                add("Extra focus: ${userProfile.focusMuscles.joinToString(", ") { it.displayName }}")
            }
        }
    }
    val durations = remember { listOf(30, 45, 60, 75) }

    var selectedGoal by remember { mutableStateOf(goals.first()) }
    var selectedSplit by remember { mutableStateOf(splits.first()) }
    var selectedDuration by remember { mutableIntStateOf(45) }
    var extraNotes by remember { mutableStateOf("") }

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        accentColor = VoltLime,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.ai_plan_builder_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = VoltLime
                    )
                    Text(
                        text = stringResource(R.string.ai_plan_builder_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.timer_close),
                        tint = MutedSlate,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = "Doel",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.85f)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                goals.forEach { goal ->
                    LiquidGlassChip(
                        label = goal,
                        selected = selectedGoal == goal,
                        accentColor = VoltLime,
                        onClick = { selectedGoal = goal }
                    )
                }
            }

            Text(
                text = "Split / Spierfocus",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.85f)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                splits.forEach { split ->
                    LiquidGlassChip(
                        label = split,
                        selected = selectedSplit == split,
                        accentColor = CyberCyan,
                        onClick = { selectedSplit = split }
                    )
                }
            }

            Text(
                text = "Gewenste duur",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.85f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                durations.forEach { min ->
                    LiquidGlassChip(
                        label = "$min min",
                        selected = selectedDuration == min,
                        accentColor = ElectricIndigo,
                        onClick = { selectedDuration = min }
                    )
                }
            }

            OutlinedTextField(
                value = extraNotes,
                onValueChange = { extraNotes = it },
                placeholder = { Text("Optioneel: bijv. alleen dumbbells of focus op schoudergezondheid") },
                singleLine = true,
                colors = gymBroTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onGenerate(
                        AiPlanRequest(
                            goal = selectedGoal,
                            splitFocus = selectedSplit,
                            durationMinutes = selectedDuration,
                            extraNotes = extraNotes.trim()
                        )
                    )
                },
                enabled = !isGenerating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = VoltLimeDark
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("ai_generate_plan_submit_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.ai_plan_generate_cta),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AiChatBubble(
    message: AiCoachMessage,
    onSavePlan: (GeneratedPlanPreview) -> Unit,
    onOpenSavedPlan: (Long) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(if (message.isUser) 0.85f else 0.96f)
                .clip(
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (message.isUser) 20.dp else 6.dp,
                        bottomEnd = if (message.isUser) 6.dp else 20.dp
                    )
                )
                .background(
                    if (message.isUser) {
                        Brush.horizontalGradient(
                            listOf(
                                VoltLime.copy(alpha = 0.24f),
                                CyberCyan.copy(alpha = 0.18f)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                GlassSurfaceElevated.copy(alpha = 0.9f),
                                GlassSurfaceDark.copy(alpha = 0.92f)
                            )
                        )
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (message.isUser) VoltLime.copy(alpha = 0.45f) else GlassBorderBright.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (message.isUser) 20.dp else 6.dp,
                        bottomEnd = if (message.isUser) 6.dp else 20.dp
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            if (message.isStreaming && message.text.isBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        color = VoltLime,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.ai_thinking_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberCyan
                    )
                }
            } else {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PureWhite,
                    lineHeight = 21.sp
                )
            }
        }

        if (message.generatedPlan != null) {
            GeneratedPlanPreviewCard(
                preview = message.generatedPlan,
                savedPlanId = message.savedPlanId,
                onSavePlan = { onSavePlan(message.generatedPlan) },
                onOpenSavedPlan = onOpenSavedPlan
            )
        }
    }
}

@Composable
private fun GeneratedPlanPreviewCard(
    preview: GeneratedPlanPreview,
    savedPlanId: Long?,
    onSavePlan: () -> Unit,
    onOpenSavedPlan: (Long) -> Unit
) {
    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_generated_plan_card"),
        accentColor = if (savedPlanId != null) SafeEmerald else VoltLime,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = preview.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Text(
                        text = preview.goal,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberCyan
                    )
                }
                NeonPillBadge(
                    text = "${preview.exercises.size} oefeningen",
                    accentColor = VoltLime
                )
            }

            preview.exercises.forEachIndexed { index, ex ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassSurfaceDark.copy(alpha = 0.65f))
                        .border(1.dp, GlassBorderBright.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${index + 1}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = VoltLime
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ex.exerciseName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = PureWhite
                        )
                        Text(
                            text = "${ex.variation.shortLabel} • ${ex.sets} × ${ex.reps} • ${ex.restSeconds}s rust",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = CyberCyan
                        )
                        if (ex.note.isNotBlank()) {
                            Text(
                                text = ex.note,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate
                            )
                        }
                    }
                }
            }

            if (savedPlanId == null) {
                Button(
                    onClick = onSavePlan,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoltLime,
                        contentColor = VoltLimeDark
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ai_save_generated_plan_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PostAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.ai_plan_save_cta),
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeonPillBadge(
                        text = stringResource(R.string.ai_plan_saved_badge),
                        accentColor = SafeEmerald,
                        icon = Icons.Rounded.CheckCircle
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = { onOpenSavedPlan(savedPlanId) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("ai_open_saved_plan_button")
                    ) {
                        Text(
                            text = stringResource(R.string.ai_plan_open_cta),
                            color = VoltLime,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiErrorBanner(
    message: String,
    canRetry: Boolean,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(HotCrimson.copy(alpha = 0.14f))
            .border(1.dp, HotCrimson.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = HotCrimson,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite
            )
        }
        if (canRetry) {
            OutlinedButton(
                onClick = onRetry,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("ai_retry_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = VoltLime,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.ai_retry_button),
                    color = PureWhite,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
