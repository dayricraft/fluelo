package com.aibuddy.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.aibuddy.R
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Hardware-mixed low-latency UI Sound Effects engine powered by Android SoundPool.
 * Uses USAGE_MEDIA so interaction sounds follow Media Volume (remaining audible even
 * when phone ringer is on Vibrate/DND, matching Duolingo and modern learning apps)
 * while automatically muting during active Gemini Live voice calls.
 */
object UiSoundEffects {

    private enum class SfxKey(val rawResId: Int, val volume: Float) {
        TAP(R.raw.sfx_tap, 0.55f),
        FLIP(R.raw.sfx_flip, 0.72f),
        SWIPE(R.raw.sfx_swipe, 0.68f),
        BOOKMARK(R.raw.sfx_bookmark, 0.78f),
        CORRECT(R.raw.sfx_correct, 0.85f),
        WRONG(R.raw.sfx_wrong, 0.75f),
        COMPLETE(R.raw.sfx_complete, 0.90f),
        STREAK(R.raw.sfx_streak, 0.92f)
    }

    @Volatile
    private var soundPool: SoundPool? = null
    private val soundIds = ConcurrentHashMap<SfxKey, Int>()
    private val loadedIds = ConcurrentHashMap.newKeySet<Int>()
    private val isInitialized = AtomicBoolean(false)

    @Volatile
    private var liveCallActive: Boolean = false

    fun init(context: Context) {
        if (!isInitialized.compareAndSet(false, true)) return
        val appCtx = context.applicationContext
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val pool = SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attrs)
                .build()

            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    loadedIds.add(sampleId)
                }
            }

            SfxKey.entries.forEach { key ->
                val id = pool.load(appCtx, key.rawResId, 1)
                if (id > 0) {
                    soundIds[key] = id
                }
            }
            soundPool = pool
        } catch (_: Throwable) {
            // Safe no-op in JVM unit test environments without Android SoundPool HAL
            isInitialized.set(false)
        }
    }

    fun setLiveCallActive(active: Boolean) {
        liveCallActive = active
    }

    fun playTap(context: Context? = null) = play(context, SfxKey.TAP)
    fun playFlip(context: Context? = null) = play(context, SfxKey.FLIP)
    fun playSwipe(context: Context? = null) = play(context, SfxKey.SWIPE)
    fun playBookmark(context: Context? = null) = play(context, SfxKey.BOOKMARK)
    fun playCorrect(context: Context? = null) = play(context, SfxKey.CORRECT)
    fun playWrong(context: Context? = null) = play(context, SfxKey.WRONG)
    fun playComplete(context: Context? = null) = play(context, SfxKey.COMPLETE)
    fun playStreak(context: Context? = null) = play(context, SfxKey.STREAK)

    private fun play(context: Context?, key: SfxKey) {
        if (liveCallActive) return
        if (!isInitialized.get() && context != null) {
            init(context)
        }
        val pool = soundPool ?: return
        val id = soundIds[key] ?: return
        try {
            pool.play(id, key.volume, key.volume, 1, 0, 1.0f)
        } catch (_: Throwable) {
        }
    }

    // Retained DSP helpers for unit-testable waveform synthesis verification
    internal fun synthesizeTone(
        startFreq: Double,
        endFreq: Double,
        durationMs: Int,
        volume: Double,
        decay: Double
    ): ShortArray {
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count.coerceAtLeast(1)
            val freq = startFreq + (endFreq - startFreq) * t
            phase += 2.0 * PI * freq / sampleRate
            val attack = (i / 40.0).coerceAtMost(1.0)
            val env = attack * exp(-decay * t)
            val sample = sin(phase) * env * volume
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    internal fun synthesizeHarmonicNote(
        freq: Double,
        durationMs: Int,
        volume: Double,
        decay: Double
    ): ShortArray {
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val tSec = i.toDouble() / sampleRate
            val tNorm = i.toDouble() / count.coerceAtLeast(1)
            val attack = (i / 55.0).coerceAtMost(1.0)
            val env = attack * exp(-decay * tNorm)
            val wave = sin(2.0 * PI * freq * tSec) * 0.78 +
                sin(2.0 * PI * freq * 2.0 * tSec) * 0.16 +
                sin(2.0 * PI * freq * 3.0 * tSec) * 0.06
            val sample = wave * env * volume
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }
}
