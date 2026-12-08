package com.example.player

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import com.example.data.local.AudioTrackEntity
import com.example.data.local.ExtractedAudioEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.coroutines.resume

data class ExtractionRequest(
    val sourceTrack: AudioTrackEntity,
    val startMs: Long,
    val endMs: Long,
    val outputFileName: String,
    val outputFormat: String,
    val safDestinationUri: Uri? = null
)

sealed class ExtractionResult {
    data class Success(val extracted: ExtractedAudioEntity) : ExtractionResult()
    data class Error(val message: String) : ExtractionResult()
}

class AudioExtractorEngine(private val context: Context) {

    fun supportedFormatsForSource(sourceFormat: String): List<String> {
        return when (sourceFormat.uppercase()) {
            "WAV" -> listOf("WAV", "M4A")
            "MP3" -> listOf("MP3", "M4A")
            "M4A", "AAC", "MP4" -> listOf("M4A", "AAC")
            else -> listOf("M4A")
        }
    }

    fun defaultOutputFileName(surahName: String, startMs: Long, endMs: Long): String {
        val cleanSurah = surahName.replace(Regex("[^a-zA-Z0-9\\-]"), "-")
            .replace(Regex("-+"), "-")
            .trim('-')
        return "SQuranTwi_${cleanSurah}_${formatFileTimestamp(startMs)}_to_${formatFileTimestamp(endMs)}"
    }

    suspend fun extractAudioClip(
        request: ExtractionRequest,
        onProgress: (Float) -> Unit
    ): ExtractionResult = withContext(Dispatchers.IO) {
        if (request.endMs <= request.startMs) {
            return@withContext ExtractionResult.Error("End time (B) must be after Start time (A).")
        }

        val materialized = materializeSourceFile(request.sourceTrack)
            ?: return@withContext ExtractionResult.Error("Source audio file could not be read.")
        val tempSourceFile = materialized.first
        val shouldDeleteTemp = materialized.second

        try {
            onProgress(0.08f)
            val extractedDir = File(context.filesDir, "extracted_audio").apply { mkdirs() }
            val safeBaseName = request.outputFileName
                .substringBeforeLast('.')
                .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                .ifBlank { "SQuranTwi_Clip_${System.currentTimeMillis()}" }

            val sourceExt = request.sourceTrack.format.lowercase()
            val targetExt = request.outputFormat.lowercase()
            val outFile = File(extractedDir, "${safeBaseName}_${System.currentTimeMillis()}.$targetExt")

            val streamCopied = when {
                sourceExt == "wav" && targetExt == "wav" ->
                    extractWavLossless(tempSourceFile, outFile, request.startMs, request.endMs, onProgress)

                sourceExt == "mp3" && targetExt == "mp3" ->
                    extractMp3Lossless(tempSourceFile, outFile, request.startMs, request.endMs, onProgress)

                sourceExt in setOf("m4a", "aac", "mp4") && targetExt in setOf("m4a", "aac") ->
                    extractMp4MuxerLossless(tempSourceFile, outFile, request.startMs, request.endMs, onProgress)

                else -> false
            }

            if (!streamCopied) {
                // Fallback via Media3 Transformer (outputs MP4/M4A audio container)
                val fallbackFile = if (targetExt in setOf("m4a", "mp4")) outFile
                else File(extractedDir, "${safeBaseName}_${System.currentTimeMillis()}.m4a")
                val transformerSuccess = extractViaMedia3Transformer(
                    sourceFile = tempSourceFile,
                    outputFile = fallbackFile,
                    startMs = request.startMs,
                    endMs = request.endMs,
                    onProgress = onProgress
                )
                if (!transformerSuccess || !fallbackFile.exists() || fallbackFile.length() == 0L) {
                    return@withContext ExtractionResult.Error("Unable to extract selected audio segment.")
                }
                if (fallbackFile != outFile && outFile.exists()) outFile.delete()
                return@withContext finalizeExport(request, fallbackFile, onProgress)
            }

            if (!outFile.exists() || outFile.length() == 0L) {
                return@withContext ExtractionResult.Error("Extracted clip was empty. Check A-B range.")
            }
            finalizeExport(request, outFile, onProgress)
        } catch (e: Exception) {
            ExtractionResult.Error(e.localizedMessage ?: "Audio extraction failed.")
        } finally {
            if (shouldDeleteTemp) {
                runCatching { tempSourceFile.delete() }
            }
        }
    }

    private fun finalizeExport(
        request: ExtractionRequest,
        localFile: File,
        onProgress: (Float) -> Unit
    ): ExtractionResult {
        var safUriString: String? = null
        if (request.safDestinationUri != null) {
            try {
                context.contentResolver.openOutputStream(request.safDestinationUri)?.use { outStream ->
                    localFile.inputStream().use { inStream ->
                        inStream.copyTo(outStream)
                    }
                } ?: return ExtractionResult.Error("Could not write to selected storage folder.")
                safUriString = request.safDestinationUri.toString()
            } catch (e: Exception) {
                return ExtractionResult.Error("Failed saving to chosen destination: ${e.localizedMessage}")
            }
        }
        onProgress(1.0f)
        val cleanTitle = request.outputFileName.substringBeforeLast('.').ifBlank { localFile.nameWithoutExtension }
        val entity = ExtractedAudioEntity(
            sourceAudioId = request.sourceTrack.id,
            surahNumber = request.sourceTrack.surahNumber,
            surahName = request.sourceTrack.surahName,
            title = cleanTitle,
            filePath = localFile.absolutePath,
            safUri = safUriString,
            format = localFile.extension.uppercase(),
            startMs = request.startMs,
            endMs = request.endMs,
            durationMs = request.endMs - request.startMs,
            fileSizeBytes = localFile.length(),
            createdAt = System.currentTimeMillis()
        )
        return ExtractionResult.Success(entity)
    }

    private fun materializeSourceFile(track: AudioTrackEntity): Pair<File, Boolean>? {
        track.localFilePath?.let { path ->
            val f = File(path)
            if (f.exists() && f.length() > 0L) return f to false
        }
        track.assetPath?.let { asset ->
            return try {
                val ext = track.format.lowercase().ifBlank { "mp3" }
                val cacheFile = File(context.cacheDir, "extract_src_${System.currentTimeMillis()}.$ext")
                context.assets.open(asset).use { input ->
                    cacheFile.outputStream().use { output -> input.copyTo(output) }
                }
                cacheFile to true
            } catch (_: Exception) {
                null
            }
        }
        return null
    }

    /**
     * Lossless byte-range stream copy for PCM WAV files, rebuilding a valid 44-byte RIFF header.
     */
    internal fun extractWavLossless(
        sourceFile: File,
        outputFile: File,
        startMs: Long,
        endMs: Long,
        onProgress: (Float) -> Unit
    ): Boolean {
        val bytes = sourceFile.readBytes()
        if (bytes.size < 44) return false
        val riff = String(bytes, 0, 4, Charsets.US_ASCII)
        val wave = String(bytes, 8, 4, Charsets.US_ASCII)
        if (riff != "RIFF" || wave != "WAVE") return false

        var pos = 12
        var channels = 1
        var sampleRate = 44100
        var bitsPerSample = 16
        var blockAlign = 2
        var dataOffset = -1
        var dataSize = 0

        while (pos + 8 <= bytes.size) {
            val chunkId = String(bytes, pos, 4, Charsets.US_ASCII)
            val chunkSize = ByteBuffer.wrap(bytes, pos + 4, 4).order(ByteOrder.LITTLE_ENDIAN).int
            val bodyStart = pos + 8
            if (chunkId == "fmt " && bodyStart + 16 <= bytes.size) {
                val bb = ByteBuffer.wrap(bytes, bodyStart, 16).order(ByteOrder.LITTLE_ENDIAN)
                val audioFormat = bb.short.toInt() and 0xFFFF
                if (audioFormat != 1) return false // Only PCM WAV lossless slice here
                channels = bb.short.toInt() and 0xFFFF
                sampleRate = bb.int
                bb.int // byteRate
                blockAlign = bb.short.toInt() and 0xFFFF
                bitsPerSample = bb.short.toInt() and 0xFFFF
            } else if (chunkId == "data") {
                dataOffset = bodyStart
                dataSize = chunkSize.coerceAtMost(bytes.size - bodyStart)
                break
            }
            pos = bodyStart + chunkSize + (chunkSize and 1)
        }

        if (dataOffset < 0 || blockAlign <= 0 || sampleRate <= 0) return false
        val bytesPerSecond = sampleRate.toLong() * blockAlign.toLong()
        val rawStart = ((startMs * bytesPerSecond) / 1000L).toInt()
        val rawEnd = ((endMs * bytesPerSecond) / 1000L).toInt()

        val alignedStart = ((rawStart / blockAlign) * blockAlign).coerceIn(0, dataSize)
        val alignedEnd = ((rawEnd / blockAlign) * blockAlign).coerceIn(alignedStart, dataSize)
        val slicedLength = alignedEnd - alignedStart
        if (slicedLength <= 0) return false

        onProgress(0.55f)
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + slicedLength)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1.toShort())
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(bytesPerSecond.toInt())
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(slicedLength)
        }.array()

        FileOutputStream(outputFile).use { out ->
            out.write(header)
            out.write(bytes, dataOffset + alignedStart, slicedLength)
        }
        onProgress(0.9f)
        return true
    }

    /**
     * Lossless MPEG audio frame-aligned stream copy for MP3 files (no decoding/re-encoding).
     */
    internal fun extractMp3Lossless(
        sourceFile: File,
        outputFile: File,
        startMs: Long,
        endMs: Long,
        onProgress: (Float) -> Unit
    ): Boolean {
        val data = sourceFile.readBytes()
        if (data.size < 16) return false

        var offset = 0
        // Skip ID3v2 header if present
        if (data.size >= 10 && data[0] == 'I'.code.toByte() && data[1] == 'D'.code.toByte() && data[2] == '3'.code.toByte()) {
            val tagSize = ((data[6].toInt() and 0x7F) shl 21) or
                ((data[7].toInt() and 0x7F) shl 14) or
                ((data[8].toInt() and 0x7F) shl 7) or
                (data[9].toInt() and 0x7F)
            offset = (10 + tagSize).coerceAtMost(data.size)
        }

        val outBuffer = ByteArrayOutputStream()
        var currentTimeMs = 0.0
        var framesCopied = 0

        while (offset + 4 <= data.size) {
            val b0 = data[offset].toInt() and 0xFF
            val b1 = data[offset + 1].toInt() and 0xFF
            if (b0 != 0xFF || (b1 and 0xE0) != 0xE0) {
                offset++
                continue
            }

            val b2 = data[offset + 2].toInt() and 0xFF
            val versionBits = (b1 shr 3) and 0x03
            val layerBits = (b1 shr 1) and 0x03
            val bitrateIdx = (b2 shr 4) and 0x0F
            val sampleRateIdx = (b2 shr 2) and 0x03
            val padding = (b2 shr 1) and 0x01

            if (versionBits == 1 || layerBits != 1 || bitrateIdx == 0 || bitrateIdx == 15 || sampleRateIdx == 3) {
                offset++
                continue
            }

            val bitrateKbps = if (versionBits == 3) {
                MPEG1_L3_BITRATES[bitrateIdx]
            } else {
                MPEG2_L3_BITRATES[bitrateIdx]
            }
            val sampleRate = when (versionBits) {
                3 -> MPEG1_SAMPLE_RATES[sampleRateIdx]
                2 -> MPEG2_SAMPLE_RATES[sampleRateIdx]
                0 -> MPEG25_SAMPLE_RATES[sampleRateIdx]
                else -> 0
            }
            if (bitrateKbps <= 0 || sampleRate <= 0) {
                offset++
                continue
            }

            val samplesPerFrame = if (versionBits == 3) 1152 else 576
            val frameLen = if (versionBits == 3) {
                (144 * bitrateKbps * 1000) / sampleRate + padding
            } else {
                (72 * bitrateKbps * 1000) / sampleRate + padding
            }

            if (frameLen < 4 || offset + frameLen > data.size) break

            val frameDurationMs = (samplesPerFrame * 1000.0) / sampleRate
            val frameEndMs = currentTimeMs + frameDurationMs

            if (frameEndMs >= startMs && currentTimeMs <= endMs) {
                outBuffer.write(data, offset, frameLen)
                framesCopied++
            }
            if (currentTimeMs > endMs) break

            currentTimeMs = frameEndMs
            offset += frameLen
        }

        if (framesCopied == 0) return false
        onProgress(0.75f)
        FileOutputStream(outputFile).use { it.write(outBuffer.toByteArray()) }
        onProgress(0.92f)
        return true
    }

    /**
     * Lossless MediaExtractor + MediaMuxer stream copy for M4A / AAC / MP4 containers.
     */
    private fun extractMp4MuxerLossless(
        sourceFile: File,
        outputFile: File,
        startMs: Long,
        endMs: Long,
        onProgress: (Float) -> Unit
    ): Boolean {
        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        return try {
            FileInputStream(sourceFile).use { fis ->
                extractor.setDataSource(fis.fd)
            }
            var audioTrackIndex = -1
            var audioFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    audioFormat = fmt
                    break
                }
            }
            if (audioTrackIndex < 0 || audioFormat == null) return false

            extractor.selectTrack(audioTrackIndex)
            val startUs = startMs * 1000L
            val endUs = endMs * 1000L
            extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val dstTrack = muxer.addTrack(audioFormat)
            muxer.start()

            val buffer = ByteBuffer.allocate(256 * 1024)
            val bufferInfo = MediaCodec.BufferInfo()
            val spanUs = (endUs - startUs).coerceAtLeast(1L)

            while (true) {
                val sampleSize = extractor.readSampleData(buffer, 0)
                if (sampleSize < 0) break
                val sampleTimeUs = extractor.sampleTime
                if (sampleTimeUs > endUs) break
                if (sampleTimeUs >= startUs) {
                    bufferInfo.offset = 0
                    bufferInfo.size = sampleSize
                    bufferInfo.presentationTimeUs = sampleTimeUs - startUs
                    @Suppress("DEPRECATION")
                    bufferInfo.flags = extractor.sampleFlags
                    muxer.writeSampleData(dstTrack, buffer, bufferInfo)
                    val pct = ((sampleTimeUs - startUs).toFloat() / spanUs.toFloat()).coerceIn(0f, 1f)
                    onProgress(0.15f + pct * 0.75f)
                }
                extractor.advance()
            }
            true
        } catch (_: Exception) {
            false
        } finally {
            runCatching { muxer?.stop() }
            runCatching { muxer?.release() }
            runCatching { extractor.release() }
        }
    }

    @OptIn(UnstableApi::class)
    private suspend fun extractViaMedia3Transformer(
        sourceFile: File,
        outputFile: File,
        startMs: Long,
        endMs: Long,
        onProgress: (Float) -> Unit
    ): Boolean = suspendCancellableCoroutine { cont ->
        val handler = Handler(Looper.getMainLooper())
        handler.post {
            val mediaItem = MediaItem.Builder()
                .setUri(Uri.fromFile(sourceFile))
                .setClippingConfiguration(
                    MediaItem.ClippingConfiguration.Builder()
                        .setStartPositionMs(startMs)
                        .setEndPositionMs(endMs)
                        .build()
                )
                .build()

            val editedItem = EditedMediaItem.Builder(mediaItem)
                .setRemoveVideo(true)
                .build()

            var active = true
            val progressHolder = ProgressHolder()
            lateinit var transformer: Transformer

            val listener = object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    active = false
                    onProgress(0.95f)
                    if (cont.isActive) cont.resume(true)
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exception: ExportException
                ) {
                    active = false
                    if (cont.isActive) cont.resume(false)
                }
            }

            transformer = Transformer.Builder(context)
                .addListener(listener)
                .build()

            transformer.start(editedItem, outputFile.absolutePath)

            val poller = object : Runnable {
                override fun run() {
                    if (!active) return
                    val state = transformer.getProgress(progressHolder)
                    if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                        onProgress(0.1f + (progressHolder.progress / 100f) * 0.8f)
                    }
                    if (active) handler.postDelayed(this, 200L)
                }
            }
            handler.postDelayed(poller, 200L)

            cont.invokeOnCancellation {
                active = false
                handler.post { transformer.cancel() }
            }
        }
    }

    companion object {
        private val MPEG1_L3_BITRATES = intArrayOf(
            0, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320, 0
        )
        private val MPEG2_L3_BITRATES = intArrayOf(
            0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160, 0
        )
        private val MPEG1_SAMPLE_RATES = intArrayOf(44100, 48000, 32000, 0)
        private val MPEG2_SAMPLE_RATES = intArrayOf(22050, 24000, 16000, 0)
        private val MPEG25_SAMPLE_RATES = intArrayOf(11025, 12000, 8000, 0)
    }
}
