package com.multiapp.einmaleins

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** Erzeugt Töne direkt im Code – so braucht die App keine Audio-Dateien. */
object Chime {
    const val SAMPLE_RATE = 44_100

    /** C – E – G nach oben: ein kurzes, fröhliches „Richtig!“-Glöckchen. */
    private val CORRECT_NOTES = listOf(1046.5 to 0.0, 1318.5 to 0.08, 1568.0 to 0.16)
    private const val NOTE_LENGTH = 0.35
    private const val VOLUME = 0.28

    fun correctSamples(): ShortArray {
        val totalSeconds = CORRECT_NOTES.maxOf { it.second } + NOTE_LENGTH
        val samples = ShortArray((totalSeconds * SAMPLE_RATE).toInt())
        for ((freq, start) in CORRECT_NOTES) {
            val offset = (start * SAMPLE_RATE).toInt()
            val length = (NOTE_LENGTH * SAMPLE_RATE).toInt()
            for (i in 0 until length) {
                val idx = offset + i
                if (idx >= samples.size) break
                val t = i.toDouble() / SAMPLE_RATE
                val attack = minOf(1.0, t / 0.005)          // kein Knacksen am Anfang
                val decay = exp(-t * 9.0)                    // ausklingen wie eine Glocke
                val tone = sin(2 * PI * freq * t) + 0.3 * sin(4 * PI * freq * t)
                val mixed = samples[idx] + (tone / 1.3 * attack * decay * VOLUME * Short.MAX_VALUE)
                samples[idx] = mixed.coerceIn(Short.MIN_VALUE.toDouble(), Short.MAX_VALUE.toDouble()).toInt().toShort()
            }
        }
        return samples
    }
}

/** Spielt die Töne ab; berücksichtigt den Ton-an/aus-Schalter. */
class Sounds(private val progress: Progress) {
    private val samples = Chime.correctSamples()
    private val track: AudioTrack? = runCatching {
        AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(Chime.SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size * 2)
            .build()
            .also { it.write(samples, 0, samples.size) }
    }.getOrNull()

    fun playCorrect() {
        if (!progress.soundOn) return
        val t = track ?: return
        runCatching {
            if (t.playState == AudioTrack.PLAYSTATE_PLAYING) t.stop()
            t.reloadStaticData()
            t.play()
        }
    }

    fun release() {
        track?.release()
    }
}
