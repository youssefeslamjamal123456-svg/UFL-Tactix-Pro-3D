package com.example.core

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Self-contained procedural stadium audio synthesizer using Android AudioTrack.
 * Never depends on external files or network, and isolates all exceptions safely.
 */
class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile var muted: Boolean = false

    fun playClick() = playTone(freqStart = 520f, freqEnd = 740f, durationMs = 45, volume = 0.14f)

    fun playWhistle(doubleBlast: Boolean = false) {
        if (muted) return
        scope.launch {
            runCatching {
                synthWhistle(if (doubleBlast) 160 else 280)
                if (doubleBlast) {
                    Thread.sleep(90)
                    synthWhistle(320)
                }
            }
        }
    }

    fun playKick() = playTone(freqStart = 180f, freqEnd = 55f, durationMs = 95, volume = 0.35f)

    fun playGoalCheer() {
        if (muted) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val durationMs = 1100
                val count = sampleRate * durationMs / 1000
                val buffer = ShortArray(count)
                for (i in 0 until count) {
                    val t = i.toFloat() / count
                    val env = (sin(t * PI).toFloat()).coerceAtLeast(0f)
                    val noise = (Random.nextFloat() * 2f - 1f) * 0.45f
                    val horn = sin(2.0 * PI * 330.0 * i / sampleRate).toFloat() * 0.25f +
                        sin(2.0 * PI * 440.0 * i / sampleRate).toFloat() * 0.22f
                    val sample = ((noise + horn) * env * 0.45f * Short.MAX_VALUE).toInt()
                    buffer[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                writeBuffer(buffer, sampleRate)
            }
        }
    }

    private fun synthWhistle(durationMs: Int) {
        val sampleRate = 22050
        val count = sampleRate * durationMs / 1000
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = when {
                i < count * 0.08 -> i / (count * 0.08f)
                i > count * 0.85 -> (count - i) / (count * 0.15f)
                else -> 1f
            }
            val vibrato = 2780f + sin(2.0 * PI * 34.0 * t).toFloat() * 140f
            val s = sin(2.0 * PI * vibrato * t).toFloat()
            buffer[i] = (s * env * 0.28f * Short.MAX_VALUE).toInt().toShort()
        }
        writeBuffer(buffer, sampleRate)
    }

    private fun playTone(freqStart: Float, freqEnd: Float, durationMs: Int, volume: Float) {
        if (muted) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val count = sampleRate * durationMs / 1000
                val buffer = ShortArray(count)
                var phase = 0.0
                for (i in 0 until count) {
                    val progress = i.toFloat() / count
                    val freq = freqStart + (freqEnd - freqStart) * progress
                    val env = 1f - progress
                    phase += 2.0 * PI * freq / sampleRate
                    buffer[i] = (sin(phase) * env * volume * Short.MAX_VALUE).toInt().toShort()
                }
                writeBuffer(buffer, sampleRate)
            }
        }
    }

    private fun writeBuffer(buffer: ShortArray, sampleRate: Int) {
        val minBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val byteSize = maxOf(minBytes, buffer.size * 2)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build()
            )
            .setBufferSizeInBytes(byteSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(buffer, 0, buffer.size)
        track.play()
        Thread.sleep((buffer.size * 1000L / sampleRate) + 40L)
        track.release()
    }
}
