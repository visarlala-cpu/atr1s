package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Plays synthesized audio payloads returned by Firebase AI Logic (`gemini-3.1-flash-tts-preview`),
 * supporting both raw PCM/L16 streams via [AudioTrack] and encoded audio files (WAV/MP3/OGG) via [MediaPlayer].
 */
class AiAudioPlayer(private val appContext: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var playJob: Job? = null
    private var audioTrack: AudioTrack? = null
    private var mediaPlayer: MediaPlayer? = null
    private var tempAudioFile: File? = null

    var isPlaying by mutableStateOf(false)
        private set

    fun playAudio(bytes: ByteArray, mimeType: String) {
        stop()
        if (bytes.isEmpty()) return

        playJob = scope.launch {
            isPlaying = true
            try {
                val lowerMime = mimeType.lowercase()
                if (lowerMime.contains("pcm") || lowerMime.contains("l16") || lowerMime.isBlank()) {
                    playRawPcm(bytes = bytes, mimeType = lowerMime)
                } else {
                    playEncodedAudio(bytes = bytes, mimeType = lowerMime)
                }
            } finally {
                isPlaying = false
            }
        }
    }

    private suspend fun playRawPcm(bytes: ByteArray, mimeType: String) = withContext(Dispatchers.IO) {
        val sampleRate = Regex("""rate=(\d+)""")
            .find(mimeType)
            ?.groupValues
            ?.getOrNull(1)
            ?.toIntOrNull()
            ?.coerceIn(8000, 48000)
            ?: 24000

        // Ensure even byte length for 16-bit PCM
        val validLength = bytes.size - (bytes.size % 2)
        if (validLength <= 0) return@withContext

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(validLength)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        audioTrack = track
        try {
            track.write(bytes, 0, validLength)
            track.play()
            val durationMs = ((validLength / 2L) * 1000L / sampleRate).coerceAtLeast(300L)
            delay(durationMs + 150L)
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
            if (audioTrack === track) audioTrack = null
        }
    }

    private suspend fun playEncodedAudio(bytes: ByteArray, mimeType: String) = withContext(Dispatchers.IO) {
        val ext = when {
            mimeType.contains("mp3") || mimeType.contains("mpeg") -> "mp3"
            mimeType.contains("ogg") || mimeType.contains("opus") -> "ogg"
            mimeType.contains("aac") -> "aac"
            else -> "wav"
        }
        val outFile = File.createTempFile("kuize_ai_tts_", ".$ext", appContext.cacheDir)
        outFile.writeBytes(bytes)
        tempAudioFile = outFile

        val mp = MediaPlayer()
        mediaPlayer = mp
        try {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            mp.setDataSource(outFile.absolutePath)
            mp.prepare()
            val durMs = mp.duration.takeIf { it > 0 }?.toLong() ?: 4000L
            mp.start()
            delay(durMs + 180L)
        } finally {
            runCatching { mp.stop() }
            runCatching { mp.release() }
            if (mediaPlayer === mp) mediaPlayer = null
            runCatching { outFile.delete() }
            if (tempAudioFile === outFile) tempAudioFile = null
        }
    }

    fun stop() {
        playJob?.cancel()
        playJob = null
        runCatching { audioTrack?.stop() }
        runCatching { audioTrack?.release() }
        audioTrack = null
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
        runCatching { tempAudioFile?.delete() }
        tempAudioFile = null
        isPlaying = false
    }
}

@Composable
fun rememberAiAudioPlayer(): AiAudioPlayer {
    val context = LocalContext.current.applicationContext
    val player = remember(context) { AiAudioPlayer(context) }
    DisposableEffect(player) {
        onDispose {
            player.stop()
        }
    }
    return player
}
