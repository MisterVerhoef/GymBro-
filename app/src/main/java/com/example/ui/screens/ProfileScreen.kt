package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BodyWeightEntry
import com.example.data.model.Gender
import com.example.data.model.MuscleGroup
import com.example.data.model.OverloadZone
import com.example.data.model.UserProfile
import com.example.ui.components.BackupRestoreCard
import com.example.ui.components.BodyWeightTrackerCard
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.MetricStepper
import com.example.ui.components.NeonPillBadge
import com.example.ui.components.ProfileAppUpdatesCard
import com.example.ui.components.ThemeSelectorCard
import com.example.ui.components.formatWeight
import com.example.ui.components.gymBroTextFieldColors
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.GymBroThemePreset
import com.example.ui.theme.GymBroThemeState
import com.example.ui.theme.HotCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.VoltLime
import com.example.ui.theme.VoltLimeDark
import com.example.update.UpdateUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    themeState: GymBroThemeState,
    updateState: UpdateUiState,
    bodyWeightLogs: List<BodyWeightEntry> = emptyList(),
    onLogBodyWeight: (Double, String) -> Unit = { _, _ -> },
    onDeleteBodyWeight: (Long) -> Unit = {},
    onExportBackup: () -> Unit = {},
    onRestoreBackup: () -> Unit = {},
    onSelectTheme: (GymBroThemePreset) -> Unit,
    onOpenCustomThemeBuilder: () -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenRepoConfig: () -> Unit,
    onOpenReleaseSheet: () -> Unit,
    onSaveProfile: (UserProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    var gender by remember { mutableStateOf(profile.gender) }
    var age by remember { mutableIntStateOf(profile.age) }
    var ageText by remember { mutableStateOf(profile.age.toString()) }
    var weightKg by remember { mutableDoubleStateOf(profile.weightKg) }
    var weightText by remember { mutableStateOf(formatWeight(profile.weightKg)) }
    var injuredZones by remember { mutableStateOf(profile.injuredZones) }
    var injuryNotes by remember { mutableStateOf(profile.injuryNotes) }
    var focusMuscles by remember { mutableStateOf(profile.focusMuscles) }

    // Keep editor synced when Room emits saved profile on initial load or updates
    LaunchedEffect(profile) {
        gender = profile.gender
        age = profile.age
        ageText = profile.age.toString()
        weightKg = profile.weightKg
        weightText = formatWeight(profile.weightKg)
        injuredZones = profile.injuredZones
        injuryNotes = profile.injuryNotes
        focusMuscles = profile.focusMuscles
    }

    val selectableZones = remember {
        OverloadZone.entries.filter { it != OverloadZone.NONE }
    }

    val draftProfile = UserProfile(
        gender = gender,
        age = age,
        weightKg = weightKg,
        injuredZones = injuredZones,
        injuryNotes = injuryNotes.trim(),
        focusMuscles = focusMuscles,
        isConfigured = true
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
                .padding(top = 8.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact Header
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.profile_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
                Text(
                    text = stringResource(R.string.profile_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberCyan
                )
            }

            // Athlete Summary Liquid Glass Card
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = if (injuredZones.isNotEmpty()) HotCrimson else VoltLime,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(VoltLime.copy(alpha = 0.25f), CyberCyan.copy(alpha = 0.25f))
                                )
                            )
                            .border(1.5.dp, VoltLime.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = VoltLime,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${gender.displayName} • $age jr • ${formatWeight(weightKg)} kg",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PureWhite
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (injuredZones.isEmpty()) {
                                NeonPillBadge(
                                    text = "Geen blessures",
                                    accentColor = SafeEmerald,
                                    icon = Icons.Rounded.HealthAndSafety
                                )
                            } else {
                                NeonPillBadge(
                                    text = "${injuredZones.size} blessure${if (injuredZones.size == 1) "" else "s"}",
                                    accentColor = HotCrimson,
                                    icon = Icons.Rounded.WarningAmber,
                                    filled = true
                                )
                            }

                            NeonPillBadge(
                                text = "${focusMuscles.size} focus-spiergroep${if (focusMuscles.size == 1) "" else "en"}",
                                accentColor = VoltLime,
                                icon = Icons.Rounded.AutoAwesome
                            )
                        }
                    }
                }
            }

            // 0. Theme Selector Card (instant live switching + custom color palette builder)
            ThemeSelectorCard(
                themeState = themeState,
                onSelectTheme = onSelectTheme,
                onOpenCustomBuilder = onOpenCustomThemeBuilder
            )

            // 0.5 Bodyweight Log & OLED Trend Chart
            BodyWeightTrackerCard(
                currentProfileWeightKg = weightKg,
                entries = bodyWeightLogs,
                onLogWeight = onLogBodyWeight,
                onDeleteEntry = onDeleteBodyWeight
            )

            // 1. Basics Card: Gender, Age, Weight
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = CyberCyan,
                cornerRadius = 22.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.profile_section_basics),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )

                    Text(
                        text = stringResource(R.string.profile_gender_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Gender.entries.forEach { option ->
                            LiquidGlassChip(
                                label = option.displayName,
                                selected = gender == option,
                                accentColor = CyberCyan,
                                onClick = { gender = option },
                                modifier = Modifier.testTag("profile_gender_${option.name}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricStepper(
                            label = stringResource(R.string.profile_age_label),
                            valueText = "$age",
                            onDecrement = {
                                age = (age - 1).coerceAtLeast(12)
                                ageText = age.toString()
                            },
                            onIncrement = {
                                age = (age + 1).coerceAtMost(110)
                                ageText = age.toString()
                            },
                            accentColor = CyberCyan,
                            testTagPrefix = "profile_age",
                            modifier = Modifier.weight(1f)
                        )
                        MetricStepper(
                            label = stringResource(R.string.profile_weight_label),
                            valueText = formatWeight(weightKg),
                            onDecrement = {
                                weightKg = (weightKg - 0.5).coerceAtLeast(30.0)
                                weightText = formatWeight(weightKg)
                            },
                            onIncrement = {
                                weightKg = (weightKg + 0.5).coerceAtMost(250.0)
                                weightText = formatWeight(weightKg)
                            },
                            accentColor = VoltLime,
                            testTagPrefix = "profile_weight",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Direct numeric quick inputs for fast jumping to exact age/weight
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { raw ->
                                val filtered = raw.filter { it.isDigit() }.take(3)
                                ageText = filtered
                                filtered.toIntOrNull()?.let { parsed ->
                                    if (parsed in 12..110) age = parsed
                                }
                            },
                            label = { Text(stringResource(R.string.profile_age_label)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = gymBroTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_age_input")
                        )
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { raw ->
                                val normalized = raw.replace(',', '.')
                                if (normalized.matches(Regex("^\\d{0,3}(\\.\\d?)?$"))) {
                                    weightText = normalized
                                    normalized.toDoubleOrNull()?.let { parsed ->
                                        if (parsed in 30.0..250.0) weightKg = parsed
                                    }
                                }
                            },
                            label = { Text(stringResource(R.string.profile_weight_label)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = gymBroTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_weight_input")
                        )
                    }
                }
            }

            // 2. Injuries Card: Predefined anatomical zones + free-text note
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = if (injuredZones.isNotEmpty()) HotCrimson else ElectricIndigo,
                cornerRadius = 22.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = HotCrimson,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.profile_section_injuries),
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                    }
                    Text(
                        text = stringResource(R.string.profile_injuries_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        selectableZones.forEach { zone ->
                            val selected = zone in injuredZones
                            LiquidGlassChip(
                                label = zone.displayName,
                                selected = selected,
                                accentColor = HotCrimson,
                                leadingIcon = if (selected) Icons.Rounded.WarningAmber else null,
                                onClick = {
                                    injuredZones = if (selected) {
                                        injuredZones - zone
                                    } else {
                                        injuredZones + zone
                                    }
                                },
                                modifier = Modifier.testTag("profile_injury_${zone.name}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = injuryNotes,
                        onValueChange = { injuryNotes = it },
                        label = { Text(stringResource(R.string.profile_injury_notes_label)) },
                        placeholder = { Text(stringResource(R.string.profile_injury_notes_placeholder)) },
                        minLines = 2,
                        maxLines = 4,
                        colors = gymBroTextFieldColors(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_injury_notes_input")
                    )
                }
            }

            // 3. Focus Muscle Groups Card
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = VoltLime,
                cornerRadius = 22.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = VoltLime,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.profile_section_focus),
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                    }
                    Text(
                        text = stringResource(R.string.profile_focus_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MuscleGroup.entries.forEach { muscle ->
                            val selected = muscle in focusMuscles
                            LiquidGlassChip(
                                label = muscle.displayName,
                                selected = selected,
                                accentColor = VoltLime,
                                leadingIcon = if (selected) Icons.Rounded.AutoAwesome else null,
                                onClick = {
                                    focusMuscles = if (selected) {
                                        focusMuscles - muscle
                                    } else {
                                        focusMuscles + muscle
                                    }
                                },
                                modifier = Modifier.testTag("profile_focus_${muscle.name}")
                            )
                        }
                    }
                }
            }

            // Save Profile CTA Button
            Button(
                onClick = {
                    val finalAge = (ageText.toIntOrNull() ?: age).coerceIn(12, 110)
                    val finalWeight = (weightText.toDoubleOrNull() ?: weightKg).coerceIn(30.0, 250.0)
                    age = finalAge
                    ageText = finalAge.toString()
                    weightKg = finalWeight
                    weightText = formatWeight(finalWeight)
                    onSaveProfile(
                        draftProfile.copy(
                            age = finalAge,
                            weightKg = finalWeight
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = VoltLimeDark
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("profile_save_button")
            ) {
                Icon(imageVector = Icons.Rounded.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.profile_save_button),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // 4. Local-First JSON Backup & Restore (SAF)
            BackupRestoreCard(
                onExportJson = onExportBackup,
                onRestoreJson = onRestoreBackup
            )

            // 5. App Updates Card (GitHub Releases)
            ProfileAppUpdatesCard(
                updateState = updateState,
                onCheckUpdates = onCheckUpdates,
                onOpenRepoConfig = onOpenRepoConfig,
                onOpenReleaseSheet = onOpenReleaseSheet
            )
        }
    }
}
