package com.example.game

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class SoundEngine(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var hapticsEnabled: Boolean = true

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = appContext.getSystemService(VibratorManager::class.java)
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    fun playJump(doubleJump: Boolean = false) {
        if (soundEnabled) {
            val start = if (doubleJump) 380.0 else 250.0
            val end = if (doubleJump) 860.0 else 610.0
            playSweep(start, end, 95, 0.24f, Wave.SQUARE)
        }
        vibrate(14)
    }

    fun playDuck() {
        if (soundEnabled) playSweep(310.0, 140.0, 75, 0.16f, Wave.TRIANGLE)
    }

    fun playSlam() {
        if (soundEnabled) {
            playSweep(180.0, 48.0, 160, 0.36f, Wave.NOISE_MIX)
        }
        vibrate(32)
    }

    fun playDash(nova: Boolean = false) {
        if (soundEnabled) {
            if (nova) {
                playSweep(240.0, 1280.0, 190, 0.35f, Wave.NOISE_MIX)
            } else {
                playSweep(520.0, 180.0, 130, 0.28f, Wave.NOISE_MIX)
            }
        }
        vibrate(if (nova) 40 else 20)
    }

    fun playAmber(combo: Int) {
        if (!soundEnabled) return
        val base = 580.0 + (combo.coerceAtMost(20) * 28.0)
        playSweep(base, base * 1.32, 65, 0.18f, Wave.SINE)
    }

    fun playNearMiss() {
        if (soundEnabled) playSweep(720.0, 1180.0, 70, 0.16f, Wave.TRIANGLE)
        vibrate(12)
    }

    fun playParry() {
        if (soundEnabled) {
            playSweep(640.0, 1480.0, 130, 0.30f, Wave.SQUARE)
        }
        vibrate(30)
    }

    fun playHit() {
        if (soundEnabled) playSweep(190.0, 55.0, 220, 0.40f, Wave.NOISE_MIX)
        vibrate(65)
    }

    fun playShieldBreak() {
        if (soundEnabled) playSweep(880.0, 220.0, 180, 0.32f, Wave.SQUARE)
        vibrate(45)
    }

    fun playBossWarn() {
        if (soundEnabled) playSweep(160.0, 92.0, 320, 0.35f, Wave.SQUARE)
        vibrate(50)
    }

    fun playBossHit() {
        if (soundEnabled) playSweep(310.0, 110.0, 85, 0.24f, Wave.NOISE_MIX)
        vibrate(18)
    }

    fun playBossDefeat() {
        if (soundEnabled) {
            scope.launch {
                val notes = listOf(440.0, 554.0, 659.0, 880.0)
                notes.forEach { freq ->
                    emitToneBlocking(freq, freq * 1.04, 110, 0.28f, Wave.SQUARE)
                }
            }
        }
        vibrate(80)
    }

    fun playCardPick() {
        if (soundEnabled) playSweep(480.0, 1020.0, 140, 0.26f, Wave.SINE)
        vibrate(22)
    }

    fun playOverdrive() {
        if (soundEnabled) playSweep(280.0, 1160.0, 250, 0.30f, Wave.SQUARE)
        vibrate(45)
    }

    fun playMilestone() {
        if (soundEnabled) {
            scope.launch {
                listOf(523.0, 659.0, 784.0).forEach { freq ->
                    emitToneBlocking(freq, freq * 1.03, 75, 0.22f, Wave.SINE)
                }
            }
        }
        vibrate(24)
    }

    fun playCrit() {
        if (soundEnabled) playSweep(920.0, 1420.0, 90, 0.24f, Wave.SQUARE)
        vibrate(20)
    }

    fun playDailyGift() {
        if (soundEnabled) {
            scope.launch {
                listOf(523.0, 659.0, 784.0, 1046.0).forEach { freq ->
                    emitToneBlocking(freq, freq * 1.05, 95, 0.26f, Wave.TRIANGLE)
                }
            }
        }
        vibrate(38)
    }

    fun playAchievement() {
        if (soundEnabled) {
            scope.launch {
                listOf(587.0, 784.0, 987.0, 1175.0).forEach { freq ->
                    emitToneBlocking(freq, freq * 1.03, 105, 0.28f, Wave.SINE)
                }
            }
        }
        vibrate(55)
    }

    fun playGameOver() {
        if (soundEnabled) {
            scope.launch {
                listOf(392.0, 330.0, 262.0, 174.0).forEach { freq ->
                    emitToneBlocking(freq, freq * 0.92, 130, 0.26f, Wave.TRIANGLE)
                }
            }
        }
        vibrate(95)
    }

    private fun vibrate(ms: Long) {
        if (!hapticsEnabled) return
        val v = vibrator ?: return
        runCatching {
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(ms)
            }
        }
    }

    private enum class Wave { SINE, SQUARE, TRIANGLE, NOISE_MIX }

    private fun playSweep(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        volume: Float,
        wave: Wave,
    ) {
        scope.launch {
            emitToneBlocking(startHz, endHz, durationMs, volume, wave)
        }
    }

    private fun emitToneBlocking(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        volume: Float,
        wave: Wave,
    ) {
        runCatching {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            if (count <= 0) return
            val samples = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val hz = startHz + (endHz - startHz) * t
                phase += (2.0 * PI * hz) / sampleRate
                val raw = when (wave) {
                    Wave.SINE -> sin(phase)
                    Wave.SQUARE -> if (sin(phase) >= 0) 0.72 else -0.72
                    Wave.TRIANGLE -> (2.0 / PI) * kotlin.math.asin(sin(phase))
                    Wave.NOISE_MIX -> 0.55 * (if (sin(phase) >= 0) 0.7 else -0.7) + 0.45 * (Random.nextDouble() * 2.0 - 1.0)
                }
                val env = (1.0 - t) * (if (i < 60) i / 60.0 else 1.0)
                val valShort = (raw * env * volume * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                samples[i] = valShort.toShort()
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep((durationMs + 20).toLong())
            track.release()
        }
    }
}
