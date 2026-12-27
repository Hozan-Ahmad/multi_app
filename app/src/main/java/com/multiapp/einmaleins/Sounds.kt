package com.multiapp.einmaleins

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Alle Töne der App: [notes] = Tonhöhe in Hertz und Beginn in Sekunden, [length] = so lange klingt jeder Ton,
 * [decay] = wie schnell er ausklingt, [volume] = Lautstärke.
 */
enum class Sound(val notes: List<Pair<Double, Double>>, val length: Double, val decay: Double, val volume: Double) {
    /** C – E – G nach oben: ein kurzes, fröhliches Glöckchen. */
    RIGHT(listOf(1046.5 to 0.0, 1318.5 to 0.08, 1568.0 to 0.16), 0.35, 9.0, 0.28),

    /** Zwei weiche, tiefere Töne nach unten: „noch nicht“. Leiser als [RIGHT], ein Fehler ist nichts Schlimmes. */
    WRONG(listOf(659.3 to 0.0, 523.3 to 0.16), 0.32, 8.0, 0.26),

    /** Runde geschafft: kleine Fanfare für die Volksschule. */
    DONE(listOf(784.0 to 0.0, 1046.5 to 0.13, 1318.5 to 0.26, 1568.0 to 0.39, 1046.5 to 0.39), 0.75, 4.5, 0.2),

    /** Runde geschafft, ruhig: für die Mittelschule. */
    DONE_CALM(listOf(784.0 to 0.0, 1046.5 to 0.14), 0.5, 6.0, 0.22),

    /** Schatztruhe: schnell nach oben, dann funkelt es. */
    TREASURE(listOf(784.0 to 0.0, 1046.5 to 0.07, 1318.5 to 0.14, 1568.0 to 0.21, 2093.0 to 0.28, 2637.0 to 0.46, 3136.0 to 0.58, 2637.0 to 0.7), 0.6, 6.0, 0.18),

    /** Münzen klimpern: kleiner Fund und Einkauf. */
    COIN(listOf(1975.5 to 0.0, 2637.0 to 0.08), 0.35, 9.0, 0.2);

    companion object {
        fun done(calm: Boolean): Sound = if (calm) DONE_CALM else DONE
    }
}

/** Erzeugt Töne direkt im Code – so braucht die App keine Audio-Dateien. */
object Chime {
    const val SAMPLE_RATE = 44_100
    private const val FADE = 0.02

    fun samples(sound: Sound): ShortArray {
        val length = (sound.length * SAMPLE_RATE).toInt()
        val mix = DoubleArray((sound.notes.maxOf { it.second } * SAMPLE_RATE).toInt() + length)
        for ((freq, start) in sound.notes) {
            val offset = (start * SAMPLE_RATE).toInt()
            for (i in 0 until length) {
                val t = i.toDouble() / SAMPLE_RATE
                // Weich hinein und hinaus, damit es nicht knackst; dazwischen klingt es aus wie eine Glocke.
                val edge = minOf(1.0, t / 0.005, (sound.length - t) / FADE)
                val tone = sin(2 * PI * freq * t) + 0.3 * sin(4 * PI * freq * t)
                mix[offset + i] += tone / 1.3 * edge * exp(-t * sound.decay) * sound.volume
            }
        }
        return ShortArray(mix.size) { (mix[it].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort() }
    }
}

/** Einmal kurz vibrieren für „noch nicht“; auf Geräten ohne Motor passiert nichts. */
object Buzz {
    /** Kürzer spürt man es auf manchen Handys nicht: Einfache Motoren können nur an und aus. */
    const val MILLIS = 300L

    @Suppress("DEPRECATION") // die neuen Wege gibt es erst ab Android 12 und 13
    private fun motor(context: Context): Vibrator? =
        (context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)?.takeIf { it.hasVibrator() }

    fun isPossible(context: Context): Boolean = motor(context) != null

    @Suppress("DEPRECATION")
    fun play(context: Context) {
        val motor = motor(context) ?: return
        // Als Spiel angemeldet wie die Töne, sonst sperrt „Lautlos“ auch das Vibrieren.
        val game = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            motor.vibrate(VibrationEffect.createOneShot(MILLIS, VibrationEffect.DEFAULT_AMPLITUDE), game)
        } else {
            motor.vibrate(MILLIS, game)
        }
    }
}

/** Spielt die Töne ab; berücksichtigt die Schalter für Ton und Vibrieren. */
class Sounds(private val progress: Progress) {
    private val tracks = mutableMapOf<Sound, AudioTrack?>()

    private fun build(sound: Sound): AudioTrack? = runCatching {
        val samples = Chime.samples(sound)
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

    fun play(sound: Sound) {
        if (!progress.soundOn) return
        // Der vorige Ton hört auf, sonst klingen zwei durcheinander.
        tracks.values.forEach { old -> runCatching { if (old?.playState == AudioTrack.PLAYSTATE_PLAYING) old.stop() } }
        val track = tracks.getOrPut(sound) { build(sound) } ?: return
        runCatching {
            track.reloadStaticData()
            track.play()
        }
    }

    /** Falsche Antwort: Ton und Vibrieren haben eigene Schalter. */
    fun wrong(context: Context) {
        play(Sound.WRONG)
        if (progress.vibrateOn) Buzz.play(context)
    }

    fun release() {
        tracks.values.forEach { it?.release() }
        tracks.clear()
    }
}
