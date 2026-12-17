package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

private data class ToneStep(
    val freqsStart: List<Double>,
    val freqsEnd: List<Double> = freqsStart,
    val durationMs: Int,
    val gain: Double = 0.28,
    val harmonic2Mix: Double = 0.26,
    val harmonic3Mix: Double = 0.08,
    val decayRate: Double = 4.2
)

class SoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val lock = Any()
    private var activeSfxJob: Job? = null

    @Volatile
    var enabled: Boolean = true

    fun playTap() {
        if (!enabled) return
        playSfxSteps(
            listOf(
                ToneStep(
                    freqsStart = listOf(620.0),
                    freqsEnd = listOf(680.0),
                    durationMs = 34,
                    gain = 0.18,
                    harmonic2Mix = 0.18,
                    harmonic3Mix = 0.04,
                    decayRate = 5.5
                )
            )
        )
    }

    fun playCardFlip() {
        if (!enabled) return
        playSfxSteps(
            listOf(
                ToneStep(listOf(440.0), listOf(554.37), durationMs = 36, gain = 0.18, harmonic2Mix = 0.20),
                ToneStep(listOf(659.25), listOf(783.99), durationMs = 50, gain = 0.22, harmonic2Mix = 0.24)
            )
        )
    }

    fun playWheelTick() {
        if (!enabled) return
        playSfxSteps(
            listOf(
                ToneStep(listOf(783.99), durationMs = 24, gain = 0.17, harmonic2Mix = 0.16, decayRate = 6.0)
            )
        )
    }

    fun playTimerTick() {
        if (!enabled) return
        playSfxSteps(
            listOf(
                ToneStep(listOf(880.0), durationMs = 26, gain = 0.15, harmonic2Mix = 0.12, decayRate = 6.2)
            )
        )
    }

    fun playStarPop() {
        if (!enabled) return
        playSfxSteps(
            listOf(
                ToneStep(listOf(880.0), listOf(1174.66), durationMs = 55, gain = 0.22, harmonic2Mix = 0.30, harmonic3Mix = 0.12),
                ToneStep(listOf(1318.51, 1975.53), durationMs = 140, gain = 0.26, harmonic2Mix = 0.26, harmonic3Mix = 0.14, decayRate = 3.8)
            )
        )
    }

    fun playCorrect(streak: Int = 1) {
        if (!enabled) return
        val semitoneShift = when {
            streak >= 5 -> 7.0
            streak >= 3 -> 4.0
            streak == 2 -> 2.0
            else -> 0.0
        }
        val ratio = 2.0.pow(semitoneShift / 12.0)

        val steps = mutableListOf(
            // Bright marimba/bell pop up the major triad with subtle upward scoop
            ToneStep(
                freqsStart = listOf(523.25 * ratio),
                freqsEnd = listOf(532.0 * ratio),
                durationMs = 58,
                gain = 0.26,
                harmonic2Mix = 0.30,
                harmonic3Mix = 0.10,
                decayRate = 4.6
            ),
            ToneStep(
                freqsStart = listOf(659.25 * ratio),
                durationMs = 66,
                gain = 0.28,
                harmonic2Mix = 0.30,
                harmonic3Mix = 0.12,
                decayRate = 4.4
            ),
            ToneStep(
                freqsStart = listOf(783.99 * ratio, 1046.50 * ratio),
                durationMs = 145,
                gain = 0.29,
                harmonic2Mix = 0.26,
                harmonic3Mix = 0.14,
                decayRate = 3.6
            )
        )

        if (streak >= 3) {
            steps += ToneStep(
                freqsStart = listOf(1046.50 * ratio, 1318.51 * ratio, 1567.98 * ratio),
                durationMs = 175,
                gain = 0.27,
                harmonic2Mix = 0.24,
                harmonic3Mix = 0.14,
                decayRate = 3.4
            )
        }
        if (streak >= 5) {
            steps += ToneStep(
                freqsStart = listOf(1567.98 * ratio, 2093.0 * ratio),
                durationMs = 150,
                gain = 0.24,
                harmonic2Mix = 0.20,
                harmonic3Mix = 0.12,
                decayRate = 3.8
            )
        }

        playSfxSteps(steps)
    }

    fun playWrong() {
        if (!enabled) return
        // Friendly, expressive cartoon "oops / gentle descending boing" (non-harsh for kids)
        playSfxSteps(
            listOf(
                ToneStep(
                    freqsStart = listOf(349.23, 365.0),
                    freqsEnd = listOf(261.63, 272.0),
                    durationMs = 95,
                    gain = 0.22,
                    harmonic2Mix = 0.14,
                    harmonic3Mix = 0.03,
                    decayRate = 3.4
                ),
                ToneStep(
                    freqsStart = listOf(246.94, 256.0),
                    freqsEnd = listOf(155.56, 162.0),
                    durationMs = 185,
                    gain = 0.23,
                    harmonic2Mix = 0.12,
                    harmonic3Mix = 0.02,
                    decayRate = 3.0
                )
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
                ToneStep(listOf(523.25), durationMs = 72, gain = 0.26, harmonic2Mix = 0.28, harmonic3Mix = 0.10),
                ToneStep(listOf(659.25), durationMs = 72, gain = 0.27, harmonic2Mix = 0.28, harmonic3Mix = 0.10),
                ToneStep(listOf(783.99), durationMs = 82, gain = 0.28, harmonic2Mix = 0.28, harmonic3Mix = 0.12),
                ToneStep(listOf(1046.50), durationMs = 100, gain = 0.30, harmonic2Mix = 0.26, harmonic3Mix = 0.14),
                ToneStep(
                    freqsStart = listOf(523.25, 659.25, 783.99, 1046.50),
                    durationMs = 320,
                    gain = 0.28,
                    harmonic2Mix = 0.20,
                    harmonic3Mix = 0.10,
                    decayRate = 3.0
                )
            )
        } else {
            listOf(
                ToneStep(listOf(523.25), durationMs = 78, gain = 0.24, harmonic2Mix = 0.25),
                ToneStep(listOf(659.25), durationMs = 82, gain = 0.26, harmonic2Mix = 0.25),
                ToneStep(listOf(523.25, 783.99), durationMs = 220, gain = 0.26, harmonic2Mix = 0.22, decayRate = 3.3)
            )
        }
        playSfxSteps(steps)
    }

    fun playMusicalNote(freqHz: Double, durationMs: Int = 220) {
        if (!enabled) return
        // Launch independently so rapid piano chords can overlap cleanly
        scope.launch {
            renderAndPlay(
                listOf(
                    ToneStep(
                        freqsStart = listOf(freqHz),
                        durationMs = durationMs,
                        gain = 0.28,
                        harmonic2Mix = 0.30,
                        harmonic3Mix = 0.08,
                        decayRate = 3.8
                    )
                )
            )
        }
    }

    fun playMelody(notes: List<Pair<Double, Int>>) {
        if (!enabled || notes.isEmpty()) return
        val steps = notes.map { (freq, dur) ->
            ToneStep(
                freqsStart = listOf(freq),
                durationMs = dur,
                gain = 0.26,
                harmonic2Mix = 0.28,
                harmonic3Mix = 0.08,
                decayRate = 3.8
            )
        }
        playSfxSteps(steps)
    }

    private fun playSfxSteps(steps: List<ToneStep>) {
        synchronized(lock) {
            activeSfxJob?.cancel()
            activeSfxJob = scope.launch {
                renderAndPlay(steps)
            }
        }
    }

    private suspend fun renderAndPlay(steps: List<ToneStep>) {
        var track: AudioTrack? = null
        try {
            val sampleRate = 22050
            val totalSamples = steps.sumOf { (it.durationMs * sampleRate) / 1000 }
            if (totalSamples <= 0) return
            val pcm = ShortArray(totalSamples)
            var offset = 0
            val attackSamples = (0.007 * sampleRate).toInt().coerceAtLeast(1)
            val tailFadeSamples = (0.012 * sampleRate).toInt().coerceAtLeast(1)

            for (step in steps) {
                val count = (step.durationMs * sampleRate) / 1000
                if (count <= 0) continue
                val voiceCount = step.freqsStart.size.coerceAtLeast(1)
                val phases = DoubleArray(voiceCount)

                for (i in 0 until count) {
                    val progress = i.toDouble() / count.coerceAtLeast(1)
                    val attack = min(1.0, i.toDouble() / attackSamples)
                    val tailFade = min(1.0, (count - 1 - i).toDouble() / tailFadeSamples)
                    val decay = exp(-step.decayRate * progress)
                    val env = attack * tailFade * decay
                    var mix = 0.0

                    for (v in 0 until voiceCount) {
                        val f0 = step.freqsStart[v]
                        val f1 = step.freqsEnd.getOrElse(v) { f0 }
                        val freq = f0 + (f1 - f0) * progress
                        phases[v] += (2.0 * PI * freq) / sampleRate
                        val phase = phases[v]
                        val fundamental = sin(phase)
                        val overtone2 = sin(2.0 * phase) * step.harmonic2Mix
                        val overtone3 = sin(3.0 * phase) * step.harmonic3Mix
                        mix += (fundamental + overtone2 + overtone3)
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
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            // Ignore audio hardware failures gracefully
        } finally {
            runCatching { track?.pause() }
            runCatching { track?.flush() }
            runCatching { track?.stop() }
            runCatching { track?.release() }
        }
    }
}
