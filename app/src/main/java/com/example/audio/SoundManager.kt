package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

private data class ToneStep(
    val freqs: List<Double>,
    val durationMs: Int,
    val gain: Double = 0.28,
    val harmonicMix: Double = 0.24
)

class SoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val audioMutex = Mutex()

    @Volatile
    var enabled: Boolean = true

    fun playTap() {
        if (!enabled) return
        playSteps(
            listOf(
                ToneStep(listOf(587.33), durationMs = 38, gain = 0.20, harmonicMix = 0.18)
            )
        )
    }

    fun playCardFlip() {
        if (!enabled) return
        playSteps(
            listOf(
                ToneStep(listOf(440.0), durationMs = 32, gain = 0.18, harmonicMix = 0.20),
                ToneStep(listOf(659.25), durationMs = 45, gain = 0.22, harmonicMix = 0.22)
            )
        )
    }

    fun playWheelTick() {
        if (!enabled) return
        playSteps(
            listOf(
                ToneStep(listOf(783.99), durationMs = 26, gain = 0.18, harmonicMix = 0.15)
            )
        )
    }

    fun playTimerTick() {
        if (!enabled) return
        playSteps(
            listOf(
                ToneStep(listOf(880.0), durationMs = 28, gain = 0.16, harmonicMix = 0.12)
            )
        )
    }

    fun playStarPop() {
        if (!enabled) return
        playSteps(
            listOf(
                ToneStep(listOf(987.77), durationMs = 60, gain = 0.24, harmonicMix = 0.28),
                ToneStep(listOf(1318.51, 1975.53), durationMs = 135, gain = 0.25, harmonicMix = 0.22)
            )
        )
    }

    fun playCorrect(streak: Int = 1) {
        if (!enabled) return
        val semitoneShift = when {
            streak >= 4 -> 5.0
            streak == 3 -> 4.0
            streak == 2 -> 2.0
            else -> 0.0
        }
        val ratio = Math.pow(2.0, semitoneShift / 12.0)
        val steps = mutableListOf(
            ToneStep(listOf(523.25 * ratio), durationMs = 65, gain = 0.26),
            ToneStep(listOf(659.25 * ratio), durationMs = 75, gain = 0.28),
            ToneStep(listOf(783.99 * ratio, 1046.50 * ratio), durationMs = 150, gain = 0.28)
        )
        if (streak >= 3) {
            steps += ToneStep(
                freqs = listOf(1046.50 * ratio, 1318.51 * ratio),
                durationMs = 160,
                gain = 0.26
            )
        }
        playSteps(steps)
    }

    fun playWrong() {
        if (!enabled) return
        playSteps(
            listOf(
                ToneStep(listOf(329.63), durationMs = 95, gain = 0.22, harmonicMix = 0.10),
                ToneStep(listOf(246.94), durationMs = 155, gain = 0.20, harmonicMix = 0.08)
            )
        )
    }

    fun playCelebration() {
        playVictoryFanfare(highScore = true)
    }

    fun playVictoryFanfare(highScore: Boolean = true) {
        if (!enabled) return
        val steps = if (highScore) {
            listOf(
                ToneStep(listOf(523.25), durationMs = 75, gain = 0.26),
                ToneStep(listOf(659.25), durationMs = 75, gain = 0.27),
                ToneStep(listOf(783.99), durationMs = 85, gain = 0.28),
                ToneStep(listOf(1046.50), durationMs = 105, gain = 0.30),
                ToneStep(
                    freqs = listOf(523.25, 659.25, 783.99, 1046.50),
                    durationMs = 310,
                    gain = 0.28,
                    harmonicMix = 0.16
                )
            )
        } else {
            listOf(
                ToneStep(listOf(523.25), durationMs = 80, gain = 0.24),
                ToneStep(listOf(659.25), durationMs = 85, gain = 0.26),
                ToneStep(listOf(523.25, 783.99), durationMs = 220, gain = 0.26)
            )
        }
        playSteps(steps)
    }

    private fun playSteps(steps: List<ToneStep>) {
        scope.launch {
            audioMutex.withLock {
                var track: AudioTrack? = null
                try {
                    val sampleRate = 22050
                    val totalSamples = steps.sumOf { (it.durationMs * sampleRate) / 1000 }
                    if (totalSamples <= 0) return@withLock
                    val pcm = ShortArray(totalSamples)
                    var offset = 0
                    val attackSamples = (0.006 * sampleRate).toInt().coerceAtLeast(1)

                    for (step in steps) {
                        val count = (step.durationMs * sampleRate) / 1000
                        if (count <= 0) continue
                        val voiceCount = step.freqs.size.coerceAtLeast(1)
                        for (i in 0 until count) {
                            val t = i.toDouble() / sampleRate
                            val attack = min(1.0, i.toDouble() / attackSamples)
                            val decay = exp(-4.2 * i / count.coerceAtLeast(1))
                            val env = attack * decay
                            var mix = 0.0
                            for (freq in step.freqs) {
                                val fundamental = sin(2.0 * PI * freq * t)
                                val overtone = sin(4.0 * PI * freq * t) * step.harmonicMix
                                mix += (fundamental + overtone)
                            }
                            val normalized = (mix / voiceCount) * env * step.gain
                            val sample = (normalized * Short.MAX_VALUE)
                                .toInt()
                                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                                .toShort()
                            pcm[offset + i] = sample
                        }
                        offset += count
                    }

                    track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(pcm.size * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build()

                    track.write(pcm, 0, pcm.size)
                    track.play()
                    val totalMs = steps.sumOf { it.durationMs }.toLong() + 45L
                    delay(totalMs)
                } catch (_: Throwable) {
                    // Ignore audio hardware failures gracefully
                } finally {
                    runCatching { track?.stop() }
                    runCatching { track?.release() }
                }
            }
        }
    }
}
