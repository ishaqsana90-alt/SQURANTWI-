package com.example.data.seed

import android.content.Context
import com.example.BuildConfig
import com.example.data.local.AudioLanguage
import com.example.data.local.AudioSourceType
import com.example.data.local.AudioTrackEntity
import com.example.data.local.ReleaseMetadataEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class CatalogManifest(
    val libraryVersion: String = BuildConfig.AUDIO_LIBRARY_VERSION,
    val releaseDate: String = BuildConfig.RELEASE_DATE,
    val releaseNotes: String = "",
    val tracks: List<CatalogTrackEntry> = emptyList()
)

@Serializable
data class CatalogTrackEntry(
    val id: String,
    val surahNumber: Int,
    val surahName: String,
    val juzNumber: Int = 1,
    val ayahNumber: Int? = null,
    val title: String,
    val description: String = "",
    val language: String = AudioLanguage.TWI.name,
    val reciterOrTranslator: String,
    val durationMs: Long = 0L,
    val assetPath: String,
    val format: String = "MP3",
    val fileSizeBytes: Long = 0L
)

class AudioCatalogLoader(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun loadManifest(): CatalogManifest {
        return try {
            val raw = context.assets.open("audio/catalog.json")
                .bufferedReader()
                .use { it.readText() }
            json.decodeFromString<CatalogManifest>(raw)
        } catch (_: Exception) {
            CatalogManifest(
                libraryVersion = BuildConfig.AUDIO_LIBRARY_VERSION,
                releaseDate = BuildConfig.RELEASE_DATE,
                releaseNotes = "Offline Quran metadata & local playback ready.",
                tracks = emptyList()
            )
        }
    }

    fun toReleaseMetadata(manifest: CatalogManifest): ReleaseMetadataEntity {
        return ReleaseMetadataEntity(
            id = 1,
            appVersion = BuildConfig.VERSION_NAME,
            audioLibraryVersion = manifest.libraryVersion.ifBlank { BuildConfig.AUDIO_LIBRARY_VERSION },
            releaseDate = manifest.releaseDate.ifBlank { BuildConfig.RELEASE_DATE },
            releaseNotes = manifest.releaseNotes.ifBlank {
                "Offline Quran recitations & Twi translation audio infrastructure."
            }
        )
    }

    fun resolveBuiltInTracks(
        manifest: CatalogManifest,
        existingDownloadedById: Map<String, AudioTrackEntity>
    ): List<AudioTrackEntity> {
        return manifest.tracks.map { entry ->
            val assetExists = checkAssetExists(entry.assetPath)
            val measuredSize = if (assetExists && entry.fileSizeBytes <= 0L) {
                measureAssetSize(entry.assetPath)
            } else {
                entry.fileSizeBytes
            }
            val existingLocal = existingDownloadedById[entry.id]?.localFilePath
            val localExists = existingLocal != null && java.io.File(existingLocal).exists()

            AudioTrackEntity(
                id = entry.id,
                surahNumber = entry.surahNumber,
                surahName = entry.surahName,
                juzNumber = entry.juzNumber,
                ayahNumber = entry.ayahNumber,
                title = entry.title,
                description = entry.description,
                language = normalizeLanguage(entry.language),
                reciterOrTranslator = entry.reciterOrTranslator,
                durationMs = entry.durationMs,
                assetPath = entry.assetPath,
                localFilePath = if (localExists) existingLocal else null,
                format = entry.format.uppercase(),
                fileSizeBytes = measuredSize,
                sourceType = AudioSourceType.BUILT_IN.name,
                isAvailable = assetExists || localExists,
                libraryVersion = manifest.libraryVersion
            )
        }
    }

    private fun normalizeLanguage(raw: String): String {
        return when (raw.uppercase()) {
            "TWI", "TWI_TRANSLATION" -> AudioLanguage.TWI.name
            "ARABIC", "ARABIC_RECITATION" -> AudioLanguage.ARABIC.name
            "COMBINED", "ARABIC_TWI" -> AudioLanguage.COMBINED.name
            else -> AudioLanguage.TWI.name
        }
    }

    private fun checkAssetExists(assetPath: String): Boolean {
        return try {
            context.assets.open(assetPath).use { true }
        } catch (_: Exception) {
            false
        }
    }

    private fun measureAssetSize(assetPath: String): Long {
        return try {
            context.assets.openFd(assetPath).use { it.length }
        } catch (_: Exception) {
            try {
                context.assets.open(assetPath).use { input ->
                    val buffer = ByteArray(8192)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        total += read
                    }
                    total
                }
            } catch (_: Exception) {
                0L
            }
        }
    }
}
