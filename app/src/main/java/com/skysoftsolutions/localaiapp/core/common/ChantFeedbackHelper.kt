package com.skysoftsolutions.localaiapp.core.common

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

@Singleton
class ChantFeedbackHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private val soundPool: SoundPool by lazy {
        SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    }

    @Volatile
    private var tapSoundId: Int = 0

    @Volatile
    private var bellSoundId: Int = 0

    @Volatile
    private var tapLoaded: Boolean = false

    @Volatile
    private var bellLoaded: Boolean = false

    init {
        preloadSounds()
    }

    private fun preloadSounds() {
        runCatching {
            val soundDir = File(context.cacheDir, "chant_sounds").apply { mkdirs() }
            val beadFile = File(soundDir, "tulsi_bead_v2.wav")
            val bellFile = File(soundDir, "temple_bell_v2.wav")

            if (!beadFile.exists()) {
                writeWavFile(beadFile, generateTulsiBeadPcm(), SAMPLE_RATE)
            }
            if (!bellFile.exists()) {
                writeWavFile(bellFile, generateTempleBellPcm(), SAMPLE_RATE)
            }

            soundPool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    if (sampleId == tapSoundId) tapLoaded = true
                    if (sampleId == bellSoundId) bellLoaded = true
                }
            }
            tapSoundId = soundPool.load(beadFile.absolutePath, 1)
            bellSoundId = soundPool.load(bellFile.absolutePath, 1)
        }
    }

    fun onChantTap(vibrateEnabled: Boolean, soundEnabled: Boolean) {
        if (vibrateEnabled) {
            performVibration(durationMs = 18L, amplitude = 85)
        }
        if (soundEnabled && tapLoaded && tapSoundId != 0) {
            soundPool.play(tapSoundId, 0.75f, 0.75f, 1, 0, 1.0f)
        }
    }

    fun onMalaComplete(vibrateEnabled: Boolean, soundEnabled: Boolean) {
        if (vibrateEnabled) {
            performMalaPatternVibration()
        }
        if (soundEnabled && bellLoaded && bellSoundId != 0) {
            soundPool.play(bellSoundId, 0.9f, 0.9f, 2, 0, 1.0f)
        }
    }

    private fun performVibration(durationMs: Long, amplitude: Int) {
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
        }
    }

    private fun performMalaPatternVibration() {
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            val timings = longArrayOf(0, 60, 70, 90)
            val amplitudes = intArrayOf(0, 160, 0, 230)
            v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        }
    }

    /**
     * Generates a warm, organic wooden/Tulsi mala bead tap with a smooth 3ms attack
     * and natural decay (no harsh sine beep or click pop).
     */
    private fun generateTulsiBeadPcm(): ShortArray {
        val durationMs = 55
        val count = (SAMPLE_RATE * durationMs) / 1000
        val attackSamples = (SAMPLE_RATE * 3) / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val decay = exp(-t * 85.0)
            val tailFade = if (i > count - attackSamples) {
                (count - i).toDouble() / attackSamples
            } else {
                1.0
            }
            val wave = sin(2.0 * PI * 320.0 * t) * 0.55 +
                sin(2.0 * PI * 510.0 * t) * 0.30 +
                sin(2.0 * PI * 860.0 * t) * 0.15
            (wave * attack * decay * tailFade * Short.MAX_VALUE * 0.45)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    /**
     * Generates a soft devotional temple chime for 108-bead mala completion.
     */
    private fun generateTempleBellPcm(): ShortArray {
        val durationMs = 650
        val count = (SAMPLE_RATE * durationMs) / 1000
        val attackSamples = (SAMPLE_RATE * 8) / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val decay = exp(-t * 5.2)
            val tailFade = if (i > count - attackSamples) {
                (count - i).toDouble() / attackSamples
            } else {
                1.0
            }
            val wave = sin(2.0 * PI * 660.0 * t) * 0.50 +
                sin(2.0 * PI * 990.0 * t) * 0.28 +
                sin(2.0 * PI * 1320.0 * t) * 0.22
            (wave * attack * decay * tailFade * Short.MAX_VALUE * 0.55)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    private fun writeWavFile(file: File, pcm: ShortArray, sampleRate: Int) {
        val dataSize = pcm.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM subchunk size
            putShort(1) // AudioFormat = PCM
            putShort(1) // Channels = Mono
            putInt(sampleRate)
            putInt(sampleRate * 2) // ByteRate
            putShort(2) // BlockAlign
            putShort(16) // BitsPerSample
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }.array()

        val pcmBytes = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN).apply {
            pcm.forEach { putShort(it) }
        }.array()

        FileOutputStream(file).use { fos ->
            fos.write(header)
            fos.write(pcmBytes)
        }
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
