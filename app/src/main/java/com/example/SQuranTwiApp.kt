package com.example

import android.app.Application
import androidx.work.Configuration
import com.example.data.local.QuranDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.QuranRepository
import com.example.player.AudioExtractorEngine
import com.example.player.AudioPlayerManager
import com.example.worker.OfflineDownloadCoordinator

class SQuranTwiApp : Application(), Configuration.Provider {

    lateinit var database: QuranDatabase
        private set

    lateinit var preferencesRepository: UserPreferencesRepository
        private set

    lateinit var repository: QuranRepository
        private set

    lateinit var playerManager: AudioPlayerManager
        private set

    lateinit var extractorEngine: AudioExtractorEngine
        private set

    lateinit var downloadCoordinator: OfflineDownloadCoordinator
        private set

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()

    override fun onCreate() {
        super.onCreate()
        database = QuranDatabase.getInstance(this)
        preferencesRepository = UserPreferencesRepository(this)
        repository = QuranRepository(this, database)
        playerManager = AudioPlayerManager(this, repository, preferencesRepository)
        extractorEngine = AudioExtractorEngine(this)
        downloadCoordinator = OfflineDownloadCoordinator(this)
    }
}
