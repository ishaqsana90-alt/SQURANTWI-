package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.local.ReleaseMetadataEntity
import com.example.data.preferences.UserPreferences
import com.example.data.repository.StorageStats
import com.example.player.formatFileSize
import com.example.ui.theme.LocalSQuranColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    storageStats: StorageStats,
    historyCount: Int,
    releaseMetadata: ReleaseMetadataEntity?,
    speedOptions: List<Float>,
    onBack: () -> Unit,
    onSetDefaultSpeed: (Float) -> Unit,
    onSetAutoResume: (Boolean) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetConfirmDelete: (Boolean) -> Unit,
    onClearAllHistory: () -> Unit,
    onOpenBuiltInLibrary: () -> Unit,
    onOpenDownloadedLibrary: () -> Unit,
    onOpenAbClips: () -> Unit,
    onOpenDonate: () -> Unit,
    onOpenContactUs: () -> Unit,
    onOpenAppInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSQuranColors.current
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.testTag("settings_screen"),
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Default Playback Speed
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Default Playback Speed (${preferences.defaultPlaybackSpeed}x)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        speedOptions.forEach { speed ->
                            FilterChip(
                                selected = kotlin.math.abs(preferences.defaultPlaybackSpeed - speed) < 0.01f,
                                onClick = { onSetDefaultSpeed(speed) },
                                label = { Text("${speed}x") }
                            )
                        }
                    }
                }
            }

            // Playback & Download Preferences
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Playback & Download Preferences", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    PreferenceToggleRow(
                        title = "Resume from last playback position",
                        subtitle = "Automatically continue where you stopped",
                        checked = preferences.autoResumeLastPosition,
                        onCheckedChange = onSetAutoResume
                    )
                    HorizontalDivider(color = extra.divider)
                    PreferenceToggleRow(
                        title = "Keep screen awake during playback",
                        subtitle = "Useful while following A-B repeat lessons",
                        checked = preferences.keepScreenOn,
                        onCheckedChange = onSetKeepScreenOn
                    )
                    HorizontalDivider(color = extra.divider)
                    PreferenceToggleRow(
                        title = "Confirm before deleting downloads",
                        subtitle = "Protect offline files from accidental removal",
                        checked = preferences.confirmDeleteDownloads,
                        onCheckedChange = onSetConfirmDelete
                    )
                }
            }

            // Storage & Libraries
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    SettingsActionRow(
                        icon = Icons.Filled.LibraryMusic,
                        title = "Built-in Audio Library",
                        subtitle = "APK-packaged recordings (Library v${releaseMetadata?.audioLibraryVersion ?: BuildConfig.AUDIO_LIBRARY_VERSION})",
                        onClick = onOpenBuiltInLibrary
                    )
                    HorizontalDivider(color = extra.divider)
                    SettingsActionRow(
                        icon = Icons.Filled.Storage,
                        title = "Downloaded Audio & Storage",
                        subtitle = "Used: ${formatFileSize(storageStats.totalBytes)} across downloads, imports & clips",
                        onClick = onOpenDownloadedLibrary
                    )
                    HorizontalDivider(color = extra.divider)
                    SettingsActionRow(
                        icon = Icons.Filled.ContentCut,
                        title = "Saved A-B Audio Extracts",
                        subtitle = "Saved clips: ${formatFileSize(storageStats.extractedBytes)}",
                        onClick = onOpenAbClips
                    )
                    HorizontalDivider(color = extra.divider)
                    SettingsActionRow(
                        icon = Icons.Filled.DeleteSweep,
                        title = "Clear Listening History",
                        subtitle = "$historyCount session(s) stored locally",
                        onClick = { showClearDialog = true }
                    )
                }
            }

            // Support & About
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    SettingsActionRow(
                        icon = Icons.Filled.VolunteerActivism,
                        title = "Donation Information",
                        subtitle = "MTN MoMo, Telecel Cash, AirtelTigo, Visa, Mastercard",
                        onClick = onOpenDonate
                    )
                    HorizontalDivider(color = extra.divider)
                    SettingsActionRow(
                        icon = Icons.Filled.Call,
                        title = "Contact Us",
                        subtitle = "WhatsApp & telephone (+233547915212 / +233530205925)",
                        onClick = onOpenContactUs
                    )
                    HorizontalDivider(color = extra.divider)
                    SettingsActionRow(
                        icon = Icons.Filled.Info,
                        title = "About SQuranTwi & Privacy Policy",
                        subtitle = "App v${BuildConfig.VERSION_NAME} • Library v${releaseMetadata?.audioLibraryVersion ?: BuildConfig.AUDIO_LIBRARY_VERSION}",
                        onClick = onOpenAppInfo
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear Listening History?") },
            text = { Text("This deletes all listening history entries. Downloaded audio and saved A-B clips remain safe.") },
            confirmButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    onClearAllHistory()
                }) {
                    Text("Clear", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val extra = LocalSQuranColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val extra = LocalSQuranColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppInfoScreen(
    releaseMetadata: ReleaseMetadataEntity?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSQuranColors.current
    Scaffold(
        modifier = modifier.testTag("app_info_screen"),
        topBar = {
            TopAppBar(
                title = { Text("About SQuranTwi") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("SQuranTwi", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Package: ${BuildConfig.APPLICATION_ID}", style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary)
                    Text("Application Version: ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.bodyLarge)
                    Text("Audio Library Version: ${releaseMetadata?.audioLibraryVersion ?: BuildConfig.AUDIO_LIBRARY_VERSION}", style = MaterialTheme.typography.bodyLarge)
                    Text("Release Date: ${releaseMetadata?.releaseDate ?: BuildConfig.RELEASE_DATE}", style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Release Notes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = releaseMetadata?.releaseNotes
                            ?: "Hybrid offline Quran recitation & Twi translation audio application. New central recordings are distributed through verified APK updates without deleting your listening history, downloads, or A-B clips.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textSecondary
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Privacy Policy & Offline Guarantee", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "• No accounts, login, email, or phone registration required.\n" +
                            "• No analytics tracking, cloud databases, or remote audio servers.\n" +
                            "• Listening history, playback speed, downloaded recordings, and saved A-B audio clips stay 100% private on your device and are preserved across APK updates.\n" +
                            "• Internet is used strictly when you tap Donate Checkout, WhatsApp, or external website links.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textPrimary
                    )
                }
            }
        }
    }
}
