package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.local.AudioLanguage
import com.example.ui.SQuranViewModel
import com.example.ui.components.MiniPlayerBar
import com.example.ui.navigation.AbExtractionRoute
import com.example.ui.navigation.AppInfoRoute
import com.example.ui.navigation.BuiltInLibraryRoute
import com.example.ui.navigation.ContactUsRoute
import com.example.ui.navigation.DonationCheckoutRoute
import com.example.ui.navigation.DonationRoute
import com.example.ui.navigation.DownloadedLibraryRoute
import com.example.ui.navigation.FullPlayerRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.navigation.SplashRoute
import com.example.ui.navigation.SurahDetailRoute
import com.example.ui.screens.AbExtractionScreen
import com.example.ui.screens.AppInfoScreen
import com.example.ui.screens.BuiltInLibraryScreen
import com.example.ui.screens.ContactUsScreen
import com.example.ui.screens.DonationCheckoutScreen
import com.example.ui.screens.DonationScreen
import com.example.ui.screens.DownloadedLibraryScreen
import com.example.ui.screens.FullPlayerScreen
import com.example.ui.screens.MainQuranScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SurahDetailScreen
import com.example.ui.theme.SQuranTwiTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SQuranTwiTheme {
                SQuranTwiRoot(
                    onKeepScreenOnChanged = { keepOn ->
                        if (keepOn) {
                            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        } else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun SQuranTwiRoot(
    onKeepScreenOnChanged: (Boolean) -> Unit,
    viewModel: SQuranViewModel = viewModel()
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val indexItems by viewModel.quranIndexItems.collectAsStateWithLifecycle()
    val juzList by viewModel.juzList.collectAsStateWithLifecycle()
    val historyList by viewModel.historyList.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isSearchActive by viewModel.isSearchActive.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val builtInTracks by viewModel.builtInTracks.collectAsStateWithLifecycle()
    val downloadedTracks by viewModel.downloadedTracks.collectAsStateWithLifecycle()
    val extractedClips by viewModel.extractedClips.collectAsStateWithLifecycle()
    val activeDownloads by viewModel.activeDownloads.collectAsStateWithLifecycle()
    val storageStats by viewModel.storageStats.collectAsStateWithLifecycle()
    val releaseMetadata by viewModel.releaseMetadata.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val extractionState by viewModel.extractionState.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current
    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* MediaSessionService works regardless; notification shows if granted */ }

    fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    DisposableEffect(Unit) {
        viewModel.playerManager.connect()
        onDispose { viewModel.playerManager.disconnect() }
    }

    LaunchedEffect(preferences.keepScreenOn) {
        onKeepScreenOnChanged(preferences.keepScreenOn)
    }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.dismissBanner()
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRouteName = backStackEntry?.destination?.route.orEmpty()
    val showMiniPlayer = playerState.hasActiveMedia &&
        !currentRouteName.contains("SplashRoute") &&
        !currentRouteName.contains("FullPlayerRoute") &&
        !currentRouteName.contains("AbExtractionRoute")

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = SplashRoute,
                modifier = Modifier.fillMaxSize()
            ) {
                composable<SplashRoute> {
                    SplashScreen(
                        onFinished = {
                            navController.navigate(HomeRoute) {
                                popUpTo<SplashRoute> { inclusive = true }
                            }
                        }
                    )
                }

                composable<HomeRoute> {
                    MainQuranScreen(
                        selectedTab = selectedTab,
                        indexItems = indexItems,
                        juzList = juzList,
                        historyList = historyList,
                        searchQuery = searchQuery,
                        isSearchActive = isSearchActive,
                        searchResults = searchResults,
                        onSelectTab = viewModel::selectTab,
                        onToggleSearch = viewModel::setSearchActive,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onOpenSurah = { surahNumber ->
                            navController.navigate(SurahDetailRoute(surahNumber))
                        },
                        onPlayTrack = { track ->
                            ensureNotificationPermission()
                            viewModel.playTrack(track)
                            navController.navigate(FullPlayerRoute)
                        },
                        onResumeHistory = { entry ->
                            ensureNotificationPermission()
                            viewModel.resumeFromHistory(entry)
                            navController.navigate(FullPlayerRoute)
                        },
                        onReplayHistory = { entry ->
                            ensureNotificationPermission()
                            viewModel.replayFromHistory(entry)
                            navController.navigate(FullPlayerRoute)
                        },
                        onDeleteHistoryEntry = viewModel::removeHistoryEntry,
                        onClearAllHistory = viewModel::clearAllHistory,
                        onOpenDonate = { navController.navigate(DonationRoute) },
                        onOpenBuiltInLibrary = { navController.navigate(BuiltInLibraryRoute) },
                        onOpenDownloadedLibrary = {
                            viewModel.refreshStorageStats()
                            navController.navigate(DownloadedLibraryRoute)
                        },
                        onOpenAbClips = { navController.navigate(AbExtractionRoute) },
                        onOpenContactUs = { navController.navigate(ContactUsRoute) },
                        onOpenSettings = {
                            viewModel.refreshStorageStats()
                            navController.navigate(SettingsRoute)
                        },
                        onOpenAppInfo = { navController.navigate(AppInfoRoute) }
                    )
                }

                composable<SurahDetailRoute> { entry ->
                    val args = entry.toRoute<SurahDetailRoute>()
                    val surah by viewModel.observeSurah(args.surahNumber)
                        .collectAsStateWithLifecycle(initialValue = null)
                    val tracks by viewModel.observeTracksForSurah(args.surahNumber)
                        .collectAsStateWithLifecycle(initialValue = emptyList())

                    SurahDetailScreen(
                        surah = surah,
                        tracks = tracks,
                        activeDownloads = activeDownloads,
                        currentlyPlayingId = playerState.currentTrack?.id,
                        onBack = { navController.popBackStack() },
                        onPlayTrack = { track, queue ->
                            ensureNotificationPermission()
                            viewModel.playTrack(track, queue)
                        },
                        onDownloadTrack = viewModel::downloadTrack,
                        onOpenFullPlayer = { navController.navigate(FullPlayerRoute) },
                        onImportLocalAudioForSurah = { uri, sNum, lang ->
                            viewModel.importLocalAudio(uri, sNum, lang, "Device Offline Import")
                        }
                    )
                }

                composable<FullPlayerRoute> {
                    FullPlayerScreen(
                        playerState = playerState,
                        speedOptions = viewModel.playerManager.speedOptions,
                        onBack = { navController.popBackStack() },
                        onTogglePlayPause = viewModel.playerManager::togglePlayPause,
                        onStop = viewModel.playerManager::stopPlayback,
                        onPrevious = viewModel.playerManager::playPrevious,
                        onNext = viewModel.playerManager::playNext,
                        onSeekTo = viewModel.playerManager::seekTo,
                        onSpeedSelected = viewModel.playerManager::setPlaybackSpeed,
                        onVolumeChanged = viewModel.playerManager::setVolume,
                        onMarkPointA = viewModel.playerManager::markPointA,
                        onMarkPointB = viewModel.playerManager::markPointB,
                        onToggleAbRepeat = viewModel.playerManager::toggleAbRepeat,
                        onClearAb = viewModel.playerManager::clearAbSelection,
                        onSaveSelectedAudio = {
                            viewModel.resetExtractionFeedback()
                            navController.navigate(AbExtractionRoute)
                        }
                    )
                }

                composable<AbExtractionRoute> {
                    val track = playerState.currentTrack
                    val formats = remember(track?.format) {
                        viewModel.extractorEngine.supportedFormatsForSource(track?.format ?: "M4A")
                    }
                    val defaultFileName = remember(track?.surahName, playerState.pointAMs, playerState.pointBMs) {
                        if (track != null && playerState.hasValidAbRange) {
                            viewModel.extractorEngine.defaultOutputFileName(
                                surahName = track.surahName,
                                startMs = playerState.pointAMs!!,
                                endMs = playerState.pointBMs!!
                            )
                        } else "SQuranTwi_Clip"
                    }

                    AbExtractionScreen(
                        playerState = playerState,
                        extractionState = extractionState,
                        savedClips = extractedClips,
                        supportedFormats = formats,
                        defaultFileName = defaultFileName,
                        onBack = { navController.popBackStack() },
                        onExportClip = viewModel::extractAbSelection,
                        onPlayExtractedClip = { clip ->
                            ensureNotificationPermission()
                            viewModel.playerManager.playExtractedClip(clip)
                            navController.navigate(FullPlayerRoute)
                        },
                        onDeleteExtractedClip = viewModel::deleteExtractedClip,
                        onDismissFeedback = viewModel::resetExtractionFeedback
                    )
                }

                composable<BuiltInLibraryRoute> {
                    BuiltInLibraryScreen(
                        builtInTracks = builtInTracks,
                        releaseMetadata = releaseMetadata,
                        activeDownloads = activeDownloads,
                        currentlyPlayingId = playerState.currentTrack?.id,
                        onBack = { navController.popBackStack() },
                        onPlayTrack = { track, queue ->
                            ensureNotificationPermission()
                            viewModel.playTrack(track, queue)
                        },
                        onDownloadTrack = viewModel::downloadTrack,
                        onDownloadAllAvailable = viewModel::downloadAllAvailable,
                        onOpenFullPlayer = { navController.navigate(FullPlayerRoute) }
                    )
                }

                composable<DownloadedLibraryRoute> {
                    DownloadedLibraryScreen(
                        downloadedTracks = downloadedTracks,
                        storageStats = storageStats,
                        confirmDelete = preferences.confirmDeleteDownloads,
                        onBack = { navController.popBackStack() },
                        onPlayTrack = { track, queue ->
                            ensureNotificationPermission()
                            viewModel.playTrack(track, queue)
                        },
                        onDeleteTrack = viewModel::deleteDownloadedTrack,
                        onImportLocalPack = { uri ->
                            viewModel.importLocalAudio(uri, 1, AudioLanguage.TWI, "Official Offline Pack")
                        },
                        onOpenFullPlayer = { navController.navigate(FullPlayerRoute) }
                    )
                }

                composable<DonationRoute> {
                    DonationScreen(
                        onBack = { navController.popBackStack() },
                        onProceedToCheckout = { method, amount ->
                            navController.navigate(DonationCheckoutRoute(method, amount))
                        }
                    )
                }

                composable<DonationCheckoutRoute> { entry ->
                    val args = entry.toRoute<DonationCheckoutRoute>()
                    DonationCheckoutScreen(
                        method = args.method,
                        amountGhs = args.amountGhs,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<ContactUsRoute> {
                    ContactUsScreen(onBack = { navController.popBackStack() })
                }

                composable<SettingsRoute> {
                    SettingsScreen(
                        preferences = preferences,
                        storageStats = storageStats,
                        historyCount = historyList.size,
                        releaseMetadata = releaseMetadata,
                        speedOptions = viewModel.playerManager.speedOptions,
                        onBack = { navController.popBackStack() },
                        onSetDefaultSpeed = viewModel::setDefaultSpeed,
                        onSetAutoResume = viewModel::setAutoResume,
                        onSetKeepScreenOn = viewModel::setKeepScreenOn,
                        onSetConfirmDelete = viewModel::setConfirmDelete,
                        onClearAllHistory = viewModel::clearAllHistory,
                        onOpenBuiltInLibrary = { navController.navigate(BuiltInLibraryRoute) },
                        onOpenDownloadedLibrary = { navController.navigate(DownloadedLibraryRoute) },
                        onOpenAbClips = { navController.navigate(AbExtractionRoute) },
                        onOpenDonate = { navController.navigate(DonationRoute) },
                        onOpenContactUs = { navController.navigate(ContactUsRoute) },
                        onOpenAppInfo = { navController.navigate(AppInfoRoute) }
                    )
                }

                composable<AppInfoRoute> {
                    AppInfoScreen(
                        releaseMetadata = releaseMetadata,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            if (showMiniPlayer) {
                MiniPlayerBar(
                    playerState = playerState,
                    onTogglePlayPause = viewModel.playerManager::togglePlayPause,
                    onClose = viewModel.playerManager::clearActivePlayer,
                    onExpandPlayer = { navController.navigate(FullPlayerRoute) },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
