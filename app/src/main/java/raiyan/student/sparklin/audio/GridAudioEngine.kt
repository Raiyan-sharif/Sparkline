package raiyan.student.sparklin.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.sin

class GridAudioEngine {

    private val sampleRate = 44100
    private val scope = CoroutineScope(Dispatchers.Default)

    /**
     * Plays a crisp mechanical click sound when placing or rotating tiles.
     */
    fun playSnapClick() {
        scope.launch {
            val durationMs = 30
            val numSamples = (sampleRate * durationMs / 1000)
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val freq = 1200.0 - (t * 20000.0).coerceAtLeast(0.0)
                val sample = (sin(2.0 * Math.PI * freq * t) * 32767 * (1.0 - t / (durationMs / 1000.0))).toInt()
                buffer[i] = sample.coerceIn(-32768, 32767).toShort()
            }

            playBuffer(buffer)
        }
    }

    /**
     * Plays a electrical discharge / fuse blowout pop sound effect.
     */
    fun playFuseBlow() {
        scope.launch {
            val durationMs = 150
            val numSamples = (sampleRate * durationMs / 1000)
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val envelope = 1.0 - (i.toDouble() / numSamples)
                val noise = (Math.random() * 2.0 - 1.0)
                val lowFreq = sin(2.0 * Math.PI * 90.0 * (i.toDouble() / sampleRate))
                val sample = ((noise * 0.7 + lowFreq * 0.3) * 32767 * envelope).toInt()
                buffer[i] = sample.coerceIn(-32768, 32767).toShort()
            }

            playBuffer(buffer)
        }
    }

    /**
     * Plays a futuristic power surge chime tone sequence when surviving a surge.
     */
    fun playSurgeChime() {
        scope.launch {
            val notes = doubleArrayOf(440.0, 554.37, 659.25, 880.0) // A4, C#5, E5, A5
            val durationPerNoteMs = 80
            val numSamples = (sampleRate * durationPerNoteMs / 1000) * notes.size
            val buffer = ShortArray(numSamples)

            var offset = 0
            for (freq in notes) {
                val noteSamples = sampleRate * durationPerNoteMs / 1000
                for (i in 0 until noteSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = 1.0 - (i.toDouble() / noteSamples)
                    val sample = (sin(2.0 * Math.PI * freq * t) * 25000 * envelope).toInt()
                    if (offset + i < numSamples) {
                        buffer[offset + i] = sample.coerceIn(-32768, 32767).toShort()
                    }
                }
                offset += noteSamples
            }

            playBuffer(buffer)
        }
    }

    /**
     * Plays a short thermal warning hum pitch scaled dynamically by grid heat percentage.
     */
    fun playThermalHum(heatPercentage: Float) {
        if (heatPercentage < 0.1f) return
        scope.launch {
            val baseFreq = 60.0 + (heatPercentage * 240.0) // 60Hz to 300Hz
            val durationMs = 120
            val numSamples = (sampleRate * durationMs / 1000)
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val envelope = sin(Math.PI * (i.toDouble() / numSamples)) // smooth fade in/out
                val sample = (sin(2.0 * Math.PI * baseFreq * t) * 18000 * envelope).toInt()
                buffer[i] = sample.coerceIn(-32768, 32767).toShort()
            }

            playBuffer(buffer)
        }
    }

    private fun playBuffer(buffer: ShortArray) {
        try {
            val audioTrack = AudioTrack.Builder()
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
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()
            // Release after playback
            scope.launch {
                kotlinx.coroutines.delay(buffer.size * 1000L / sampleRate + 100)
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {
            // AudioTrack creation error fallback
        }
    }
}
