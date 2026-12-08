package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AudioTrackEntity
import com.example.data.local.DownloadStatus
import com.example.data.local.JuzEntity
import com.example.data.local.ListeningHistoryEntity
import com.example.data.local.SurahEntity
import com.example.player.formatDurationMs
import com.example.player.formatHistoryDate
import com.example.ui.QuranIndexItem
import com.example.ui.SearchResults
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.LocalSQuranColors
import java.util.Calendar

@Composable
fun MainQuranScreen(
    selectedTab: Int,
    indexItems: List<QuranIndexItem>,
    juzList: List<JuzEntity>,
    historyList: List<ListeningHistoryEntity>,
    searchQuery: String,
    isSearchActive: Boolean,
    searchResults: SearchResults,
    onSelectTab: (Int) -> Unit,
    onToggleSearch: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onPlayTrack: (AudioTrackEntity) -> Unit,
    onResumeHistory: (ListeningHistoryEntity) -> Unit,
    onReplayHistory: (ListeningHistoryEntity) -> Unit,
    onDeleteHistoryEntry: (Long) -> Unit,
    onClearAllHistory: () -> Unit,
    onOpenDonate: () -> Unit,
    onOpenBuiltInLibrary: () -> Unit,
    onOpenDownloadedLibrary: () -> Unit,
    onOpenAbClips: () -> Unit,
    onOpenContactUs: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAppInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSQuranColors.current
    var menuExpanded by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("main_quran_screen")
    ) {
        // Top Toolbar matching supplied screenshot layout
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSearchActive) {
                        IconButton(
                            onClick = { onToggleSearch(false) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Close search"
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search Surahs, Juz, reciter, Twi…",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = extra.textSecondary
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = extra.textPrimary
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("search_input")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    } else {
                        // SQuranTwi branding + clickable search bar + History + Donate + 3-dot menu
                        Image(
                            painter = painterResource(id = R.drawable.squrantwi_icon_fg_1796730372325),
                            contentDescription = "SQuranTwi",
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onToggleSearch(true) }
                                .padding(vertical = 6.dp)
                                .testTag("search_bar_trigger")
                        ) {
                            Text(
                                text = "SQuranTwi",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = extra.textPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = "Search the Quran & Twi audio",
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 12.sp,
                                color = extra.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { onToggleSearch(true) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("search_icon_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search Quran",
                                tint = extra.textPrimary
                            )
                        }

                        IconButton(
                            onClick = { onSelectTab(2) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("history_shortcut_button")
                        ) {
                            Icon(
                                imageVector = if (selectedTab == 2) Icons.Filled.History else Icons.Outlined.History,
                                contentDescription = "Listening History",
                                tint = if (selectedTab == 2) MaterialTheme.colorScheme.primary else extra.textPrimary
                            )
                        }

                        Surface(
                            onClick = onOpenDonate,
                            shape = RoundedCornerShape(20.dp),
                            color = extra.emeraldContainer,
                            modifier = Modifier
                                .padding(end = 2.dp)
                                .testTag("donate_shortcut_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VolunteerActivism,
                                    contentDescription = "Donate to SQuranTwi",
                                    tint = extra.emerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "DONATE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = extra.emerald
                                )
                            }
                        }

                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("overflow_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MoreVert,
                                    contentDescription = "More options",
                                    tint = extra.textPrimary
                                )
                            }

                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Built-in Audio Library") },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenBuiltInLibrary()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Downloaded Audio") },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenDownloadedLibrary()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Saved A-B Extracts") },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenAbClips()
                                    }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("Donate / Support Project") },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenDonate()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Contact Us (WhatsApp / Call)") },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenContactUs()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Settings") },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenSettings()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("About SQuranTwi") },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenAppInfo()
                                    }
                                )
                            }
                        }
                    }
                }

                // Three Navigation Tabs: SURAHS | JUZ' | HISTORY (hidden while searching)
                if (!isSearchActive) {
                    val tabs = listOf("SURAHS", "JUZ'", "HISTORY")
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary,
                        indicator = { tabPositions ->
                            if (selectedTab in tabPositions.indices) {
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                    height = 3.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        divider = { HorizontalDivider(color = extra.divider) }
                    ) {
                        tabs.forEachIndexed { index, title ->
                            val isSelected = selectedTab == index
                            Tab(
                                selected = isSelected,
                                onClick = { onSelectTab(index) },
                                modifier = Modifier.testTag("main_tab_${title.lowercase().replace("'", "")}"),
                                text = {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else extra.tabInactive
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        if (isSearchActive && searchQuery.isNotBlank()) {
            SearchResultsBody(
                results = searchResults,
                onOpenSurah = onOpenSurah,
                onSelectJuz = { juz ->
                    onToggleSearch(false)
                    onOpenSurah(juz.startSurahNumber)
                },
                onPlayTrack = onPlayTrack
            )
        } else {
            when (selectedTab) {
                0 -> SurahIndexList(
                    items = indexItems,
                    onOpenSurah = onOpenSurah
                )
                1 -> JuzListTab(
                    juzList = juzList,
                    onOpenJuz = { juz -> onOpenSurah(juz.startSurahNumber) }
                )
                2 -> HistoryTab(
                    historyList = historyList,
                    onResume = onResumeHistory,
                    onReplay = onReplayHistory,
                    onDeleteEntry = onDeleteHistoryEntry,
                    onRequestClearAll = { showClearHistoryDialog = true }
                )
            }
        }
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text("Clear Listening History?") },
            text = { Text("This will remove all playback history entries from your device. Your downloaded audio and saved A-B clips will remain untouched.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearHistoryDialog = false
                        onClearAllHistory()
                    }
                ) {
                    Text("Clear All", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SurahIndexList(
    items: List<QuranIndexItem>,
    onOpenSurah: (Int) -> Unit
) {
    val extra = LocalSQuranColors.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("surah_index_list"),
        contentPadding = PaddingValues(bottom = 88.dp)
    ) {
        items(
            items = items,
            key = { node ->
                when (node) {
                    is QuranIndexItem.JuzHeader -> "juz_${node.juz.number}"
                    is QuranIndexItem.SurahRow -> "surah_${node.surah.number}"
                }
            }
        ) { node ->
            when (node) {
                is QuranIndexItem.JuzHeader -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(extra.juzHeaderBackground)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Juz' ${node.juz.number}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = extra.juzHeaderText
                        )
                        Text(
                            text = node.juz.startPage.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = extra.juzHeaderText
                        )
                    }
                }

                is QuranIndexItem.SurahRow -> {
                    SurahIndexRow(
                        surah = node.surah,
                        availableAudioCount = node.availableAudioCount,
                        hasTwiAudio = node.hasTwiAudio,
                        onClick = { onOpenSurah(node.surah.number) }
                    )
                    HorizontalDivider(color = extra.divider, thickness = 0.8.dp)
                }
            }
        }
    }
}

@Composable
private fun SurahIndexRow(
    surah: SurahEntity,
    availableAudioCount: Int,
    hasTwiAudio: Boolean,
    onClick: () -> Unit
) {
    val extra = LocalSQuranColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag("surah_row_${surah.number}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.width(44.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = surah.number.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Normal,
                color = extra.textPrimary
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Surah ${surah.nameTransliteration}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = extra.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (availableAudioCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (hasTwiAudio) extra.emeraldContainer else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = if (hasTwiAudio) "Twi • $availableAudioCount" else "$availableAudioCount audio",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasTwiAudio) extra.emerald else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${surah.revelationType} - ${surah.versesCount} verses",
                style = MaterialTheme.typography.bodyMedium,
                color = extra.textSecondary
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.padding(end = 4.dp)
        ) {
            Text(
                text = surah.nameArabic,
                fontFamily = AmiriArabic,
                fontSize = 18.sp,
                color = extra.textPrimary.copy(alpha = 0.85f)
            )
            Text(
                text = surah.startPage.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = extra.textSecondary
            )
        }
    }
}

@Composable
private fun JuzListTab(
    juzList: List<JuzEntity>,
    onOpenJuz: (JuzEntity) -> Unit
) {
    val extra = LocalSQuranColors.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("juz_list"),
        contentPadding = PaddingValues(bottom = 88.dp)
    ) {
        items(juzList, key = { it.number }) { juz ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenJuz(juz) }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("juz_row_${juz.number}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = juz.number.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Juz' ${juz.number} — ${juz.nameTransliteration}",
                        style = MaterialTheme.typography.titleMedium,
                        color = extra.textPrimary
                    )
                    Text(
                        text = "Surah ${juz.startSurahNumber}:${juz.startVerse} to Surah ${juz.endSurahNumber}:${juz.endVerse}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textSecondary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = juz.nameArabic,
                        fontFamily = AmiriArabic,
                        fontSize = 18.sp,
                        color = extra.textPrimary
                    )
                    Text(
                        text = "p. ${juz.startPage}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textSecondary
                    )
                }
            }
            HorizontalDivider(color = extra.divider)
        }
    }
}

@Composable
private fun HistoryTab(
    historyList: List<ListeningHistoryEntity>,
    onResume: (ListeningHistoryEntity) -> Unit,
    onReplay: (ListeningHistoryEntity) -> Unit,
    onDeleteEntry: (Long) -> Unit,
    onRequestClearAll: () -> Unit
) {
    val extra = LocalSQuranColors.current
    if (historyList.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .testTag("history_empty_state"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = null,
                    tint = extra.textSecondary,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No Listening History Yet",
                    style = MaterialTheme.typography.titleLarge,
                    color = extra.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Every Quran recitation or Twi translation you play is saved locally here so you can resume anytime offline.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textSecondary
                )
            }
        }
        return
    }

    val startOfToday = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val recentToday = historyList.filter { it.lastListenedAt >= startOfToday }
    val olderEntries = historyList.filter { it.lastListenedAt < startOfToday }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("history_list"),
        contentPadding = PaddingValues(bottom = 88.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${historyList.size} recorded session(s)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textSecondary
                )
                TextButton(
                    onClick = onRequestClearAll,
                    modifier = Modifier.testTag("clear_all_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear All", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        if (recentToday.isNotEmpty()) {
            item {
                HistorySectionHeader("Recently Played")
            }
            items(recentToday, key = { "hist_${it.id}" }) { entry ->
                HistoryEntryCard(
                    entry = entry,
                    onResume = { onResume(entry) },
                    onReplay = { onReplay(entry) },
                    onDelete = { onDeleteEntry(entry.id) }
                )
                HorizontalDivider(color = extra.divider)
            }
        }

        if (olderEntries.isNotEmpty()) {
            item {
                HistorySectionHeader("Older Listening History")
            }
            items(olderEntries, key = { "hist_${it.id}" }) { entry ->
                HistoryEntryCard(
                    entry = entry,
                    onResume = { onResume(entry) },
                    onReplay = { onReplay(entry) },
                    onDelete = { onDeleteEntry(entry.id) }
                )
                HorizontalDivider(color = extra.divider)
            }
        }
    }
}

@Composable
private fun HistorySectionHeader(title: String) {
    val extra = LocalSQuranColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(extra.juzHeaderBackground)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = extra.juzHeaderText
        )
    }
}

@Composable
private fun HistoryEntryCard(
    entry: ListeningHistoryEntity,
    onResume: () -> Unit,
    onReplay: () -> Unit,
    onDelete: () -> Unit
) {
    val extra = LocalSQuranColors.current
    val progress = if (entry.durationMs > 0L) {
        (entry.lastPositionMs.toFloat() / entry.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onResume)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("history_item_${entry.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Surah ${entry.surahName} — ${entry.audioTitle}",
                    style = MaterialTheme.typography.titleMedium,
                    color = extra.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.language} • ${entry.reciterOrTranslator}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textSecondary
                )
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (entry.downloadStatus == DownloadStatus.DOWNLOADED.name) {
                    extra.emeraldContainer
                } else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = if (entry.downloadStatus == DownloadStatus.DOWNLOADED.name) "Downloaded" else "Built-in",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (entry.downloadStatus == DownloadStatus.DOWNLOADED.name) extra.emerald else extra.textSecondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = extra.divider
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${formatDurationMs(entry.lastPositionMs)} / ${formatDurationMs(entry.durationMs)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textPrimary
                )
                Text(
                    text = formatHistoryDate(entry.lastListenedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onResume) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Resume")
                }
                IconButton(
                    onClick = onReplay,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay,
                        contentDescription = "Replay from beginning",
                        tint = extra.textPrimary
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Remove history entry",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultsBody(
    results: SearchResults,
    onOpenSurah: (Int) -> Unit,
    onSelectJuz: (JuzEntity) -> Unit,
    onPlayTrack: (AudioTrackEntity) -> Unit
) {
    val extra = LocalSQuranColors.current
    if (results.isEmpty) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .testTag("search_empty_state"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = extra.textSecondary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "No offline matches for \"${results.query}\"",
                    style = MaterialTheme.typography.titleMedium,
                    color = extra.textPrimary
                )
                Text(
                    text = "Try a Surah name, Surah number (1–114), Juz (1–30), reciter, or Twi translator.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textSecondary
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("search_results_list"),
        contentPadding = PaddingValues(bottom = 88.dp)
    ) {
        if (results.surahs.isNotEmpty()) {
            item { HistorySectionHeader("Surahs (${results.surahs.size})") }
            items(results.surahs, key = { "sr_${it.number}" }) { surah ->
                SurahIndexRow(
                    surah = surah,
                    availableAudioCount = 0,
                    hasTwiAudio = false,
                    onClick = { onOpenSurah(surah.number) }
                )
                HorizontalDivider(color = extra.divider)
            }
        }
        if (results.juzList.isNotEmpty()) {
            item { HistorySectionHeader("Juz' (${results.juzList.size})") }
            items(results.juzList, key = { "jr_${it.number}" }) { juz ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectJuz(juz) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Juz' ${juz.number} — ${juz.nameTransliteration}", style = MaterialTheme.typography.titleMedium)
                    Text("p. ${juz.startPage}", style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary)
                }
                HorizontalDivider(color = extra.divider)
            }
        }
        if (results.tracks.isNotEmpty()) {
            item { HistorySectionHeader("Audio Recordings (${results.tracks.size})") }
            items(results.tracks, key = { "tr_${it.id}" }) { track ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (track.isAvailable || track.localFilePath != null) onPlayTrack(track)
                            else onOpenSurah(track.surahNumber)
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(track.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${track.surahName} • ${track.language} • ${track.reciterOrTranslator}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.textSecondary
                        )
                    }
                    Text(
                        if (track.isAvailable) "Play" else "Unavailable",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (track.isAvailable) MaterialTheme.colorScheme.primary else extra.textSecondary
                    )
                }
                HorizontalDivider(color = extra.divider)
            }
        }
    }
}
