package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ExtractedAudioEntity
import com.example.player.PlayerUiState
import com.example.player.formatDurationMs
import com.example.player.formatFileSize
import com.example.player.formatHistoryDate
import com.example.ui.ExtractionUiState
import com.example.ui.theme.LocalSQuranColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AbExtractionScreen(
    playerState: PlayerUiState,
    extractionState: ExtractionUiState,
    savedClips: List<ExtractedAudioEntity>,
    supportedFormats: List<String>,
    defaultFileName: String,
    onBack: () -> Unit,
    onExportClip: (fileName: String, format: String, safUri: Uri?) -> Unit,
    onPlayExtractedClip: (ExtractedAudioEntity) -> Unit,
    onDeleteExtractedClip: (ExtractedAudioEntity) -> Unit,
    onDismissFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSQuranColors.current
    val track = playerState.currentTrack
    val hasValidRange = track != null && playerState.hasValidAbRange

    var fileNameInput by remember(defaultFileName) { mutableStateOf(defaultFileName) }
    var selectedFormat by remember(supportedFormats) {
        mutableStateOf(supportedFormats.firstOrNull() ?: "M4A")
    }
    var chosenSafUri by remember { mutableStateOf<Uri?>(null) }

    val safSaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("audio/*")
    ) { uri ->
        if (uri != null) {
            chosenSafUri = uri
        }
    }

    Scaffold(
        modifier = modifier.testTag("ab_extraction_screen"),
        topBar = {
            TopAppBar(
                title = { Text("Save & Manage A-B Audio") },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            onDismissFeedback()
                            onBack()
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (hasValidRange && track != null) {
                val startMs = playerState.pointAMs!!
                val endMs = playerState.pointBMs!!
                val clipDuration = endMs - startMs

                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.ContentCut, contentDescription = null, tint = extra.emerald)
                                Text(
                                    text = "Extract Selected A-B Portion",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = "Source: Surah ${track.surahName} — ${track.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extra.textSecondary
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Point A: ${formatDurationMs(startMs)}", style = MaterialTheme.typography.labelLarge)
                                Text("Point B: ${formatDurationMs(endMs)}", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "Duration: ${formatDurationMs(clipDuration)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = extra.emerald
                                )
                            }

                            OutlinedTextField(
                                value = fileNameInput,
                                onValueChange = { fileNameInput = it },
                                label = { Text("Clip Filename") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("extract_filename_input")
                            )

                            Column {
                                Text("Output Format (Lossless Stream Copy when supported)", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    supportedFormats.forEach { fmt ->
                                        FilterChip(
                                            selected = selectedFormat == fmt,
                                            onClick = { selectedFormat = fmt },
                                            label = { Text(fmt) }
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Storage Destination", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = if (chosenSafUri != null) {
                                        "App Offline Library + Selected Device Folder"
                                    } else {
                                        "App Offline Library (Internal Storage)"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extra.textSecondary
                                )
                                OutlinedButton(
                                    onClick = {
                                        val suggested = "${fileNameInput.ifBlank { "SQuranTwi_Clip" }}.${selectedFormat.lowercase()}"
                                        safSaveLauncher.launch(suggested)
                                    },
                                    modifier = Modifier.testTag("choose_saf_folder_button")
                                ) {
                                    Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (chosenSafUri != null) "Change Device Folder" else "Also Save to Device Folder (SAF)")
                                }
                            }

                            if (extractionState.isExtracting) {
                                LinearProgressIndicator(
                                    progress = { extractionState.progress },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "Extracting selected audio… ${(extractionState.progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            extractionState.errorMessage?.let { err ->
                                Text(
                                    text = err,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            extractionState.successExtract?.let { saved ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = extra.emeraldContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("extraction_success_banner")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = extra.emerald)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "Saved Independent Offline Clip",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = extra.emerald
                                            )
                                            Text(
                                                "${saved.title}.${saved.format.lowercase()} (${formatFileSize(saved.fileSizeBytes)})",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    onExportClip(fileNameInput, selectedFormat, chosenSafUri)
                                },
                                enabled = !extractionState.isExtracting && fileNameInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = extra.emerald),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("confirm_extract_button")
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Export Selected Audio Clip", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Saved A-B Audio Extracts",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "To create a new clip, play any Surah recording, mark points A and B in the Audio Player, and tap SAVE SELECTED AUDIO.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extra.textSecondary
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Extracted Offline Clips (${savedClips.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (savedClips.isEmpty()) {
                item {
                    Text(
                        text = "No A-B audio clips saved yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textSecondary
                    )
                }
            } else {
                items(savedClips, key = { "clip_${it.id}" }) { clip ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("extracted_clip_${clip.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${clip.title}.${clip.format.lowercase()}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Surah ${clip.surahName} • ${formatDurationMs(clip.durationMs)} • ${formatFileSize(clip.fileSizeBytes)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extra.textSecondary
                            )
                            Text(
                                text = "Range: ${formatDurationMs(clip.startMs)} – ${formatDurationMs(clip.endMs)} • ${formatHistoryDate(clip.createdAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = extra.divider)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { onDeleteExtractedClip(clip) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        Icons.Filled.DeleteOutline,
                                        contentDescription = "Delete extracted clip",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Button(onClick = { onPlayExtractedClip(clip) }) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Play Clip")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
