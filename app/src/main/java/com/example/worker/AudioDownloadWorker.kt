package com.example.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.local.QuranDatabase
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Packages/downloads built-in APK audio recordings into persistent device-local storage
 * via WorkManager with live progress and duplicate prevention.
 */
class AudioDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val trackId = inputData.getString(KEY_TRACK_ID) ?: return@withContext Result.failure()
        val database = QuranDatabase.getInstance(applicationContext)
        val repository = QuranRepository(applicationContext, database)
        val track = repository.getTrackById(trackId) ?: return@withContext Result.failure()

        // Avoid duplicate downloads
        track.localFilePath?.let { existingPath ->
            val existing = File(existingPath)
            if (existing.exists() && existing.length() > 0L) {
                setProgress(workDataOf(KEY_PROGRESS to 100))
                return@withContext Result.success(workDataOf(KEY_OUTPUT_PATH to existingPath))
            }
        }

        val assetPath = track.assetPath ?: return@withContext Result.failure()
        val downloadDir = File(applicationContext.filesDir, "downloaded_audio").apply { mkdirs() }
        val ext = track.format.lowercase().ifBlank { "mp3" }
        val destFile = File(downloadDir, "${track.id}.$ext")

        return@withContext try {
            val totalBytes = track.fileSizeBytes.coerceAtLeast(1L)
            applicationContext.assets.open(assetPath).use { input ->
                destFile.outputStream().use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var copied = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        copied += read
                        val pct = ((copied * 100) / totalBytes).toInt().coerceIn(0, 99)
                        setProgress(workDataOf(KEY_PROGRESS to pct))
                    }
                }
            }
            repository.markTrackDownloaded(track.id, destFile.absolutePath)
            setProgress(workDataOf(KEY_PROGRESS to 100))
            Result.success(workDataOf(KEY_OUTPUT_PATH to destFile.absolutePath))
        } catch (_: Exception) {
            runCatching { destFile.delete() }
            Result.failure()
        }
    }

    companion object {
        const val KEY_TRACK_ID = "track_id"
        const val KEY_PROGRESS = "progress"
        const val KEY_OUTPUT_PATH = "output_path"
        const val WORK_TAG = "squrantwi_audio_download"
    }
}

data class DownloadProgressItem(
    val trackId: String,
    val progressPercent: Int,
    val isRunning: Boolean
)

class OfflineDownloadCoordinator(private val context: Context) {

    private val workManager: WorkManager by lazy { WorkManager.getInstance(context) }

    fun enqueueDownload(trackId: String) {
        val request = OneTimeWorkRequestBuilder<AudioDownloadWorker>()
            .setInputData(workDataOf(AudioDownloadWorker.KEY_TRACK_ID to trackId))
            .addTag(AudioDownloadWorker.WORK_TAG)
            .addTag(trackId)
            .build()

        workManager.enqueueUniqueWork(
            "download_$trackId",
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    fun observeActiveDownloads(): Flow<Map<String, DownloadProgressItem>> {
        return workManager.getWorkInfosByTagFlow(AudioDownloadWorker.WORK_TAG).map { infos ->
            val map = mutableMapOf<String, DownloadProgressItem>()
            for (info in infos) {
                if (info.state == WorkInfo.State.RUNNING || info.state == WorkInfo.State.ENQUEUED) {
                    val trackId = info.tags.firstOrNull {
                        it != AudioDownloadWorker.WORK_TAG && !it.contains('.')
                    } ?: continue
                    val pct = info.progress.getInt(AudioDownloadWorker.KEY_PROGRESS, 0)
                    map[trackId] = DownloadProgressItem(
                        trackId = trackId,
                        progressPercent = pct,
                        isRunning = info.state == WorkInfo.State.RUNNING
                    )
                }
            }
            map
        }
    }
}
