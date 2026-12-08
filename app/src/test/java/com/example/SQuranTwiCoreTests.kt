package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AudioLanguage
import com.example.data.local.AudioSourceType
import com.example.data.local.AudioTrackEntity
import com.example.data.local.ExtractedAudioEntity
import com.example.data.local.QuranDatabase
import com.example.data.repository.QuranRepository
import com.example.data.seed.QuranSeedData
import com.example.player.AudioExtractorEngine
import com.example.player.ExtractionRequest
import com.example.player.ExtractionResult
import com.example.player.formatDurationMs
import com.example.ui.QuranIndexItem
import com.example.ui.SearchResults
import com.example.ui.screens.DonationScreen
import com.example.ui.screens.MainQuranScreen
import com.example.ui.theme.SQuranTwiTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SQuranTwiCoreTests {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `all 114 surahs and 30 juz seed accurately offline`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, QuranDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = QuranRepository(context, db)
            repo.ensureInitialized()

            val surahs = repo.surahsFlow.first()
            val juz = repo.juzFlow.first()

            assertEquals(114, surahs.size)
            assertEquals(30, juz.size)
            assertEquals("Al-Fātiḥah", surahs.first().nameTransliteration)
            assertEquals("An-Nās", surahs.last().nameTransliteration)
            assertEquals(22, juz[1].startPage)
            assertEquals(42, juz[2].startPage)
            assertEquals(50, surahs[2].startPage)
        } finally {
            db.close()
        }
    }

    @Test
    fun `listening history persists and clears cleanly in Room`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, QuranDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = QuranRepository(context, db)
            repo.ensureInitialized()

            val track = AudioTrackEntity(
                id = "test_twi_001",
                surahNumber = 1,
                surahName = "Al-Fātiḥah",
                juzNumber = 1,
                title = "Surah Al-Fatihah Twi",
                language = AudioLanguage.TWI.name,
                reciterOrTranslator = "SQuranTwi Translator",
                durationMs = 60_000L,
                localFilePath = "/tmp/test.mp3",
                format = "MP3",
                fileSizeBytes = 1024L,
                sourceType = AudioSourceType.BUILT_IN.name,
                isAvailable = true,
                libraryVersion = "1.0.0"
            )

            repo.recordListeningProgress(track, positionMs = 15_500L, durationMs = 60_000L)
            val saved = repo.historyFlow.first()
            assertEquals(1, saved.size)
            assertEquals(15_500L, saved.first().lastPositionMs)
            assertEquals("Al-Fātiḥah", saved.first().surahName)

            repo.clearAllHistory()
            assertTrue(repo.historyFlow.first().isEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun `room migration 1 to 2 preserves listening history and extracted clips`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_test_${System.currentTimeMillis()}.db"
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()

        // Create v1 database manually without release_metadata table
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS `surahs` (`number` INTEGER NOT NULL, `nameTransliteration` TEXT NOT NULL, `nameArabic` TEXT NOT NULL, `nameEnglish` TEXT NOT NULL, `revelationType` TEXT NOT NULL, `versesCount` INTEGER NOT NULL, `startPage` INTEGER NOT NULL, `juzNumbersCsv` TEXT NOT NULL, PRIMARY KEY(`number`))")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `juz_divisions` (`number` INTEGER NOT NULL, `nameArabic` TEXT NOT NULL, `nameTransliteration` TEXT NOT NULL, `startSurahNumber` INTEGER NOT NULL, `startVerse` INTEGER NOT NULL, `endSurahNumber` INTEGER NOT NULL, `endVerse` INTEGER NOT NULL, `startPage` INTEGER NOT NULL, PRIMARY KEY(`number`))")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `audio_tracks` (`id` TEXT NOT NULL, `surahNumber` INTEGER NOT NULL, `surahName` TEXT NOT NULL, `juzNumber` INTEGER NOT NULL, `ayahNumber` INTEGER, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `language` TEXT NOT NULL, `reciterOrTranslator` TEXT NOT NULL, `durationMs` INTEGER NOT NULL, `assetPath` TEXT, `localFilePath` TEXT, `format` TEXT NOT NULL, `fileSizeBytes` INTEGER NOT NULL, `sourceType` TEXT NOT NULL, `isAvailable` INTEGER NOT NULL, `libraryVersion` TEXT NOT NULL, PRIMARY KEY(`id`))")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_audio_tracks_surahNumber` ON `audio_tracks` (`surahNumber`)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_audio_tracks_juzNumber` ON `audio_tracks` (`juzNumber`)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_audio_tracks_sourceType` ON `audio_tracks` (`sourceType`)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `listening_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `audioId` TEXT NOT NULL, `surahNumber` INTEGER NOT NULL, `surahName` TEXT NOT NULL, `audioTitle` TEXT NOT NULL, `language` TEXT NOT NULL, `reciterOrTranslator` TEXT NOT NULL, `lastListenedAt` INTEGER NOT NULL, `lastPositionMs` INTEGER NOT NULL, `durationMs` INTEGER NOT NULL, `downloadStatus` TEXT NOT NULL)")
                        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_listening_history_audioId` ON `listening_history` (`audioId`)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_listening_history_lastListenedAt` ON `listening_history` (`lastListenedAt`)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `extracted_audio` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sourceAudioId` TEXT NOT NULL, `surahNumber` INTEGER NOT NULL, `surahName` TEXT NOT NULL, `title` TEXT NOT NULL, `filePath` TEXT NOT NULL, `safUri` TEXT, `format` TEXT NOT NULL, `startMs` INTEGER NOT NULL, `endMs` INTEGER NOT NULL, `durationMs` INTEGER NOT NULL, `fileSizeBytes` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_extracted_audio_surahNumber` ON `extracted_audio` (`surahNumber`)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_extracted_audio_createdAt` ON `extracted_audio` (`createdAt`)")
                        db.execSQL("INSERT INTO listening_history (audioId, surahNumber, surahName, audioTitle, language, reciterOrTranslator, lastListenedAt, lastPositionMs, durationMs, downloadStatus) VALUES ('a1', 2, 'Al-Baqarah', 'Twi Part 1', 'TWI', 'Translator', 1000, 45000, 90000, 'DOWNLOADED')")
                        db.execSQL("INSERT INTO extracted_audio (sourceAudioId, surahNumber, surahName, title, filePath, safUri, format, startMs, endMs, durationMs, fileSizeBytes, createdAt) VALUES ('a1', 2, 'Al-Baqarah', 'Clip 1', '/tmp/c1.mp3', NULL, 'MP3', 5000, 15000, 10000, 5000, 2000)")
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
        )
        helper.writableDatabase.close()

        val migratedDb = Room.databaseBuilder(context, QuranDatabase::class.java, dbName)
            .addMigrations(QuranDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
        try {
            runBlocking {
                val history = migratedDb.listeningHistoryDao().observeHistory().first()
                val clips = migratedDb.extractedAudioDao().observeAllExtracts().first()
                assertEquals(1, history.size)
                assertEquals("Al-Baqarah", history.first().surahName)
                assertEquals(1, clips.size)
                assertEquals("Clip 1", clips.first().title)
            }
        } finally {
            migratedDb.close()
            dbFile.delete()
        }
    }

    @Test
    fun `lossless wav and mp3 A-B audio extraction creates independent output files`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = AudioExtractorEngine(context)

        // Generate real 4-second PCM WAV file
        val srcWav = File(context.cacheDir, "test_source.wav")
        writeSampleWav(srcWav, durationSeconds = 4, sampleRate = 8000)

        val wavTrack = AudioTrackEntity(
            id = "wav_src",
            surahNumber = 2,
            surahName = "Al-Baqarah",
            juzNumber = 1,
            title = "Test WAV",
            language = AudioLanguage.TWI.name,
            reciterOrTranslator = "Test",
            durationMs = 4000L,
            localFilePath = srcWav.absolutePath,
            format = "WAV",
            fileSizeBytes = srcWav.length(),
            sourceType = AudioSourceType.DOWNLOADED.name,
            isAvailable = true,
            libraryVersion = "1.0.0"
        )

        val wavResult = engine.extractAudioClip(
            ExtractionRequest(
                sourceTrack = wavTrack,
                startMs = 1000L,
                endMs = 3000L,
                outputFileName = engine.defaultOutputFileName("Al-Baqarah", 1000L, 3000L),
                outputFormat = "WAV"
            ),
            onProgress = {}
        )
        assertTrue(wavResult is ExtractionResult.Success)
        val extractedWav = (wavResult as ExtractionResult.Success).extracted
        val outWavFile = File(extractedWav.filePath)
        assertTrue(outWavFile.exists())
        // 2 seconds at 8000Hz * 2 bytes/sample = 32000 bytes + 44 byte header
        assertEquals(32044L, outWavFile.length())
        assertEquals(2000L, extractedWav.durationMs)
        outWavFile.delete()
        srcWav.delete()

        // Generate valid MPEG1 Layer III frames (~2 seconds)
        val srcMp3 = File(context.cacheDir, "test_source.mp3")
        writeSampleMp3Frames(srcMp3, frameCount = 80) // 80 * 26.12ms ~ 2090ms
        val mp3Track = wavTrack.copy(
            id = "mp3_src",
            localFilePath = srcMp3.absolutePath,
            format = "MP3",
            fileSizeBytes = srcMp3.length()
        )
        val mp3Result = engine.extractAudioClip(
            ExtractionRequest(
                sourceTrack = mp3Track,
                startMs = 500L,
                endMs = 1500L,
                outputFileName = "SQuranTwi_Al-Baqarah_clip",
                outputFormat = "MP3"
            ),
            onProgress = {}
        )
        assertTrue(mp3Result is ExtractionResult.Success)
        val outMp3File = File((mp3Result as ExtractionResult.Success).extracted.filePath)
        assertTrue(outMp3File.exists() && outMp3File.length() > 0L && outMp3File.length() < srcMp3.length())
        outMp3File.delete()
        srcMp3.delete()
    }

    @Test
    fun `main screen displays SURAHS, JUZ, HISTORY tabs and offline Surah index`() {
        val sampleItems = listOf(
            QuranIndexItem.JuzHeader(QuranSeedData.allJuz.first()),
            QuranIndexItem.SurahRow(QuranSeedData.allSurahs[0], availableAudioCount = 0, hasTwiAudio = false),
            QuranIndexItem.SurahRow(QuranSeedData.allSurahs[1], availableAudioCount = 1, hasTwiAudio = true),
            QuranIndexItem.JuzHeader(QuranSeedData.allJuz[1])
        )
        var selectedTab = 0
        composeTestRule.setContent {
            SQuranTwiTheme {
                MainQuranScreen(
                    selectedTab = selectedTab,
                    indexItems = sampleItems,
                    juzList = QuranSeedData.allJuz,
                    historyList = emptyList(),
                    searchQuery = "",
                    isSearchActive = false,
                    searchResults = SearchResults(),
                    onSelectTab = { selectedTab = it },
                    onToggleSearch = {},
                    onSearchQueryChange = {},
                    onOpenSurah = {},
                    onPlayTrack = {},
                    onResumeHistory = {},
                    onReplayHistory = {},
                    onDeleteHistoryEntry = {},
                    onClearAllHistory = {},
                    onOpenDonate = {},
                    onOpenBuiltInLibrary = {},
                    onOpenDownloadedLibrary = {},
                    onOpenAbClips = {},
                    onOpenContactUs = {},
                    onOpenSettings = {},
                    onOpenAppInfo = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("main_tab_surahs").assertIsDisplayed()
        composeTestRule.onNodeWithTag("main_tab_juz").assertIsDisplayed()
        composeTestRule.onNodeWithTag("main_tab_history").assertIsDisplayed()
        composeTestRule.onNodeWithTag("donate_shortcut_button").assertIsDisplayed()
        composeTestRule.onNodeWithText("Surah Al-Fātiḥah").assertIsDisplayed()
        composeTestRule.onNodeWithText("Juz' 1").assertIsDisplayed()
        assertFalse(formatDurationMs(135_000L).isEmpty())
    }

    @Test
    fun `donation screen renders Ghana MoMo numbers, account name, and amount selector`() {
        var checkoutSelected: Pair<String, String>? = null
        composeTestRule.setContent {
            SQuranTwiTheme {
                DonationScreen(
                    onBack = {},
                    onProceedToCheckout = { method, amt -> checkoutSelected = method to amt }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("0547915212").assertIsDisplayed()
        composeTestRule.onNodeWithText("0530205925").assertIsDisplayed()
        composeTestRule.onNodeWithText("Account Name: ISHAQ SANAULLAH FRIMPONG").assertIsDisplayed()

        composeTestRule.onNodeWithTag("amount_chip_other").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("custom_amount_input").performScrollTo().performTextInput("75")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("proceed_donation_checkout_button").performScrollTo().performClick()
        assertEquals("MTN Mobile Money" to "75", checkoutSelected)
    }

    private fun writeSampleWav(file: File, durationSeconds: Int, sampleRate: Int) {
        val dataSize = durationSeconds * sampleRate * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1.toShort())
            putShort(1.toShort())
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2.toShort())
            putShort(16.toShort())
            put("data".toByteArray())
            putInt(dataSize)
        }.array()
        FileOutputStream(file).use { out ->
            out.write(header)
            out.write(ByteArray(dataSize))
        }
    }

    private fun writeSampleMp3Frames(file: File, frameCount: Int) {
        // MPEG1 Layer III, 128 kbps (idx=9), 44100 Hz (idx=0), no padding -> frameLen = 417 bytes
        val frame = ByteArray(417)
        frame[0] = 0xFF.toByte()
        frame[1] = 0xFB.toByte()
        frame[2] = 0x90.toByte()
        frame[3] = 0x00.toByte()
        FileOutputStream(file).use { out ->
            repeat(frameCount) { out.write(frame) }
        }
    }
}
