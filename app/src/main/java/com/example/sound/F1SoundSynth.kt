package com.example.sound

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.sin

class F1SoundSynth {
    private var audioTrack: AudioTrack? = null
    @Volatile private var isPlaying = false
    @Volatile var targetFrequency = 120.0f
    @Volatile var volume = 0.0f

    fun start() {
        if (isPlaying) return
        isPlaying = true
        thread(start = true, name = "F1EngineSynth", priority = Thread.MAX_PRIORITY) {
            val sampleRate = 22050
            val minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferSize = minBufferSize.coerceAtLeast(1024)
            
            try {
                audioTrack = AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize,
                    AudioTrack.MODE_STREAM
                )
                
                audioTrack?.play()
                val buffer = ShortArray(512)
                var phase = 0.0
                var filteredValue = 0f
                val filterAlpha = 0.22f // Warm low-pass filter roll-off to eliminate aliasing/clicks
                
                while (isPlaying) {
                    val freq = targetFrequency.coerceIn(40.0f, 1800.0f)
                    val vol = volume.coerceIn(0.0f, 1.0f)
                    
                    for (i in buffer.indices) {
                        // Advance phase based on sample frequency
                        phase += (2.0 * Math.PI * freq) / sampleRate
                        if (phase > 2.0 * Math.PI) {
                            phase -= 2.0 * Math.PI
                        }
                        
                        // 2-Operator FM synthesis for rich, throaty F1 engine cylinder noise
                        val sub = sin(phase * 0.5).toFloat() // Low end bass rumble
                        val carrier = sin(phase + 0.65 * sin(phase * 3.0)).toFloat() // Mid-frequency growl
                        val highScream = sin(phase * 4.0 + 0.45 * sin(phase * 8.0)).toFloat() // High-frequency screaming valves
                        
                        val rawWave = (sub * 0.28f + carrier * 0.45f + highScream * 0.27f)
                        
                        // Smooth out with Low-Pass Filter
                        filteredValue += filterAlpha * (rawWave - filteredValue)
                        
                        val finalSample = (filteredValue * vol).coerceIn(-1.0f, 1.0f)
                        
                        // Convert float [-1.0, 1.0] to signed 16-bit PCM short [-32768, 32767]
                        buffer[i] = (finalSample * 32767f).toInt().toShort()
                    }
                    audioTrack?.write(buffer, 0, buffer.size)
                    
                    // Minor thread yield
                    Thread.sleep(8)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } catch (e: OutOfMemoryError) {
                e.printStackTrace()
            } finally {
                try {
                    audioTrack?.stop()
                    audioTrack?.release()
                } catch (e: Exception) {}
                audioTrack = null
            }
        }
    }

    fun stop() {
        isPlaying = false
    }
}
