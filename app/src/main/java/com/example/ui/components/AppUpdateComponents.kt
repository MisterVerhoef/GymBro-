package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CyberCyan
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
import com.example.update.ApkInstallState
import com.example.update.ReleaseInfo
import com.example.update.SemVerComparator
import com.example.update.UpdateStatus
import com.example.update.UpdateUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppUpdateTopBanner(
    visible: Boolean,
    release: ReleaseInfo?,
    onOpenDetails: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible && release != null,
        enter = expandVertically(
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
        ) + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        if (release != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                GlassSurfaceElevated.copy(alpha = 0.94f),
                                GlassSurfaceDark.copy(alpha = 0.96f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                VoltLime.copy(alpha = 0.65f),
                                CyberCyan.copy(alpha = 0.45f)
                            )
                        ),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable(onClick = onOpenDetails)
                    .testTag("update_available_banner")
                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(VoltLime.copy(alpha = 0.16f))
                        .border(1.dp, VoltLime.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = VoltLime,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = stringResource(R.string.update_banner_title, release.cleanVersion),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = release.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                NeonPillBadge(
                    text = stringResource(R.string.update_banner_cta),
                    accentColor = VoltLime,
                    filled = true
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("dismiss_update_banner_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_dismiss_update_banner),
                        tint = MutedSlate,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileAppUpdatesCard(
    updateState: UpdateUiState,
    onCheckUpdates: () -> Unit,
    onOpenRepoConfig: () -> Unit,
    onOpenReleaseSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isChecking = updateState.status is UpdateStatus.Checking
    val availableRelease = updateState.availableRelease
    val errorMsg = (updateState.status as? UpdateStatus.Error)?.message

    val cardAccent = when (updateState.status) {
        is UpdateStatus.UpdateAvailable -> VoltLime
        is UpdateStatus.UpToDate -> SafeEmerald
        is UpdateStatus.Error -> HotCrimson
        else -> CyberCyan
    }

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        accentColor = cardAccent,
        cornerRadius = 22.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = cardAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.update_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                }

                when (updateState.status) {
                    is UpdateStatus.UpdateAvailable -> {
                        NeonPillBadge(
                            text = stringResource(R.string.update_status_available),
                            accentColor = VoltLime,
                            icon = Icons.Rounded.NewReleases,
                            filled = true
                        )
                    }
                    is UpdateStatus.UpToDate -> {
                        NeonPillBadge(
                            text = stringResource(R.string.update_status_up_to_date),
                            accentColor = SafeEmerald,
                            icon = Icons.Rounded.CheckCircle
                        )
                    }
                    is UpdateStatus.NotConfigured -> {
                        NeonPillBadge(
                            text = stringResource(R.string.update_status_not_configured),
                            accentColor = CyberCyan
                        )
                    }
                    else -> Unit
                }
            }

            Text(
                text = stringResource(R.string.update_section_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Version & Repository info box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlassSurfaceDark.copy(alpha = 0.65f))
                    .border(1.dp, GlassBorderBright.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.update_current_version),
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSlate
                    )
                    Text(
                        text = "v${updateState.currentVersion}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = PureWhite
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "GitHub Repository",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSlate
                    )
                    Text(
                        text = updateState.repoSlug.ifBlank { "Niet ingesteld" },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = if (updateState.repoSlug.isBlank()) MutedSlate else CyberCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (updateState.lastCheckedAt > 0L) {
                    val formattedTime = remember(updateState.lastCheckedAt) {
                        SimpleDateFormat("dd MMM • HH:mm", Locale("nl", "NL"))
                            .format(Date(updateState.lastCheckedAt))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Laatst gecontroleerd",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSlate
                        )
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            if (errorMsg != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(HotCrimson.copy(alpha = 0.14f))
                        .border(1.dp, HotCrimson.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = HotCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = errorMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite
                    )
                }
            }

            if (availableRelease != null) {
                Button(
                    onClick = onOpenReleaseSheet,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoltLime,
                        contentColor = VoltLimeDark
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("profile_open_update_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDownload,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Bekijk update v${availableRelease.cleanVersion}",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (updateState.repoSlug.isNotBlank()) {
                    Button(
                        onClick = onCheckUpdates,
                        enabled = !isChecking,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberCyan.copy(alpha = 0.2f),
                            contentColor = PureWhite
                        ),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("profile_check_updates_button")
                    ) {
                        if (isChecking) {
                            CircularProgressIndicator(
                                color = CyberCyan,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.update_checking),
                                style = MaterialTheme.typography.labelLarge
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.update_check_button),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onOpenRepoConfig,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(if (updateState.repoSlug.isBlank()) 1f else 0.85f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("profile_configure_repo_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = VoltLime,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (updateState.repoSlug.isBlank()) {
                            stringResource(R.string.update_configure_repo_button)
                        } else {
                            stringResource(R.string.update_edit_repo_button)
                        },
                        color = PureWhite,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun GitHubRepoConfigDialog(
    initialRepo: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Boolean
) {
    var repoText by remember(initialRepo) { mutableStateOf(initialRepo) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlassSurfaceElevated,
        titleContentColor = PureWhite,
        textContentColor = PureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.update_repo_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.update_repo_dialog_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
                OutlinedTextField(
                    value = repoText,
                    onValueChange = {
                        repoText = it
                        if (showError) showError = false
                    },
                    label = { Text(stringResource(R.string.update_repo_label)) },
                    placeholder = { Text(stringResource(R.string.update_repo_placeholder)) },
                    singleLine = true,
                    isError = showError,
                    supportingText = if (showError) {
                        {
                            Text(
                                text = stringResource(R.string.update_repo_invalid),
                                color = HotCrimson
                            )
                        }
                    } else {
                        null
                    },
                    colors = gymBroTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("update_repo_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val normalized = SemVerComparator.normalizeGitHubRepo(repoText)
                    if (normalized == null) {
                        showError = true
                    } else if (onSave(normalized)) {
                        onDismiss()
                    } else {
                        showError = true
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = VoltLimeDark
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("update_repo_save_button")
            ) {
                Text(stringResource(R.string.plans_save), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(stringResource(R.string.plans_cancel), color = MutedSlate)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateReleaseDetailSheet(
    currentVersion: String,
    release: ReleaseInfo,
    apkInstallState: ApkInstallState,
    onStartInAppUpdate: () -> Unit,
    onCancelInAppUpdate: () -> Unit,
    onInstallReadyApk: () -> Unit,
    onOpenInstallPermission: () -> Unit,
    onCreateBackupFirst: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hasDirectApk = !release.apkDownloadUrl.isNullOrBlank()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlassSurfaceElevated,
        contentColor = PureWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.update_sheet_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Text(
                        text = release.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberCyan
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_update_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.timer_close),
                        tint = MutedSlate
                    )
                }
            }

            // Version comparison pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassSurfaceDark.copy(alpha = 0.72f))
                    .border(1.dp, VoltLime.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Huidig → Nieuw",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                    Text(
                        text = "v$currentVersion  →  v${release.cleanVersion}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = VoltLime
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    if (release.publishedDate.isNotBlank()) {
                        Text(
                            text = release.publishedDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                    }
                    if (release.apkSizeBytes > 0L) {
                        val sizeMb = String.format(Locale.US, "%.1f MB", release.apkSizeBytes / (1024.0 * 1024.0))
                        Text(
                            text = "APK • $sizeMb",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = CyberCyan
                        )
                    }
                }
            }

            // Changelog box
            Text(
                text = stringResource(R.string.update_whats_new),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = PureWhite
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassSurfaceDark.copy(alpha = 0.6f))
                    .border(1.dp, GlassBorderBright.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp)
            ) {
                Text(
                    text = release.releaseNotes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PureWhite.copy(alpha = 0.9f),
                    lineHeight = 20.sp
                )
            }

            // In-app updater live state panel
            when (apkInstallState) {
                is ApkInstallState.Idle -> {
                    Button(
                        onClick = {
                            if (hasDirectApk) {
                                onStartInAppUpdate()
                            } else {
                                openExternalUrl(context, release.primaryDownloadUrl)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VoltLime,
                            contentColor = VoltLimeDark
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("download_update_button")
                    ) {
                        Icon(
                            imageVector = if (hasDirectApk) Icons.Rounded.InstallMobile else Icons.Rounded.CloudDownload,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (hasDirectApk) {
                                stringResource(R.string.update_in_app_cta)
                            } else {
                                stringResource(R.string.update_download_apk)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                is ApkInstallState.Downloading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(GlassSurfaceDark.copy(alpha = 0.8f))
                            .border(1.dp, CyberCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.update_downloading_title),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                            val pctText = apkInstallState.progress?.let { "${(it * 100).toInt()}%" } ?: "…"
                            Text(
                                text = pctText,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = VoltLime
                            )
                        }
                        if (apkInstallState.progress != null) {
                            LinearProgressIndicator(
                                progress = { apkInstallState.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = VoltLime,
                                trackColor = GlassBorderBright.copy(alpha = 0.18f)
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = VoltLime,
                                trackColor = GlassBorderBright.copy(alpha = 0.18f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val downMb = String.format(Locale.US, "%.1f MB", apkInstallState.downloadedBytes / (1024.0 * 1024.0))
                            val totalMb = if (apkInstallState.totalBytes > 0L) {
                                String.format(Locale.US, " / %.1f MB", apkInstallState.totalBytes / (1024.0 * 1024.0))
                            } else {
                                ""
                            }
                            Text(
                                text = "$downMb$totalMb",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = MutedSlate
                            )
                            TextButton(
                                onClick = onCancelInAppUpdate,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("cancel_in_app_update_button")
                            ) {
                                Text(stringResource(R.string.plans_cancel), color = HotCrimson)
                            }
                        }
                    }
                }

                is ApkInstallState.Verifying -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(GlassSurfaceDark.copy(alpha = 0.8f))
                            .border(1.dp, CyberCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp,
                            color = CyberCyan
                        )
                        Text(
                            text = stringResource(R.string.update_verifying_title),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite
                        )
                    }
                }

                is ApkInstallState.ReadyToInstall -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(SafeEmerald.copy(alpha = 0.14f))
                                .border(1.dp, SafeEmerald.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = SafeEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (apkInstallState.sha256Verified) {
                                    stringResource(R.string.update_ready_verified, apkInstallState.versionLabel)
                                } else {
                                    stringResource(R.string.update_ready_install, apkInstallState.versionLabel)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite
                            )
                        }

                        Button(
                            onClick = if (apkInstallState.needsInstallPermission) {
                                onOpenInstallPermission
                            } else {
                                onInstallReadyApk
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VoltLime,
                                contentColor = VoltLimeDark
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("install_ready_apk_button")
                        ) {
                            Icon(
                                imageVector = if (apkInstallState.needsInstallPermission) {
                                    Icons.Rounded.Security
                                } else {
                                    Icons.Rounded.InstallMobile
                                },
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (apkInstallState.needsInstallPermission) {
                                    stringResource(R.string.update_grant_install_permission)
                                } else {
                                    stringResource(R.string.update_install_now_cta)
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                is ApkInstallState.SignatureMismatch -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(HotCrimson.copy(alpha = 0.14f))
                            .border(1.dp, HotCrimson.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                text = stringResource(R.string.update_signature_mismatch_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                        }
                        Text(
                            text = stringResource(R.string.update_signature_mismatch_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.9f),
                            lineHeight = 18.sp
                        )
                        Text(
                            text = "Huidig: ${apkInstallState.installedFingerprint}  •  Update: ${apkInstallState.downloadedFingerprint}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = MutedSlate
                        )
                        Button(
                            onClick = onCreateBackupFirst,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VoltLime,
                                contentColor = VoltLimeDark
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("update_backup_before_reinstall_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.update_backup_first_cta),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                is ApkInstallState.Error -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(HotCrimson.copy(alpha = 0.14f))
                                .border(1.dp, HotCrimson.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = HotCrimson,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = apkInstallState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite
                            )
                        }
                        Button(
                            onClick = onStartInAppUpdate,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VoltLime,
                                contentColor = VoltLimeDark
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("retry_in_app_update_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.ai_retry_button),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { openExternalUrl(context, release.releaseUrl) },
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("open_github_release_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.update_open_release),
                    color = PureWhite,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(
            context,
            "Kon browser niet openen voor downloadlink.",
            Toast.LENGTH_SHORT
        ).show()
    }
}
