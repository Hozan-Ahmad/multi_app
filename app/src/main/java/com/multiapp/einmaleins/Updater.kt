package com.multiapp.einmaleins

import android.app.Activity
import android.app.AlertDialog
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Eine veröffentlichte Version auf GitHub. */
data class Release(val versionCode: Int, val apkUrl: String) {
    companion object {
        /** Liest die Antwort von GitHub; der Tag heißt z. B. „v12“ für Versionsnummer 12. */
        fun parse(json: String): Release? = runCatching {
            val obj = JSONObject(json)
            val code = obj.getString("tag_name").removePrefix("v").toInt()
            val assets = obj.getJSONArray("assets")
            val url = (0 until assets.length())
                .map { assets.getJSONObject(it) }
                .first { it.getString("name").endsWith(".apk") }
                .getString("browser_download_url")
            Release(code, url)
        }.getOrNull()
    }
}

/**
 * Prüft beim Start, ob es auf GitHub eine neuere Version gibt, lädt sie auf Wunsch herunter
 * und übergibt sie dem Android-Installer. Ohne Internet passiert einfach nichts.
 */
object Updater {
    private var checkedThisRun = false
    private val main = Handler(Looper.getMainLooper())

    fun checkOnce(activity: Activity) {
        if (checkedThisRun || BuildConfig.UPDATE_URL.isEmpty()) return
        checkedThisRun = true
        Thread {
            val release = runCatching { Release.parse(httpGet(BuildConfig.UPDATE_URL)) }.getOrNull()
            if (release != null && release.versionCode > BuildConfig.VERSION_CODE) {
                main.post { if (!activity.isFinishing) ask(activity, release) }
            }
        }.start()
    }

    private fun ask(activity: Activity, release: Release) {
        AlertDialog.Builder(activity)
            .setTitle("Neue Version da! 🎉")
            .setMessage("Version 1.${release.versionCode} ist fertig. Jetzt aktualisieren?\nDeine Sterne bleiben erhalten.")
            .setPositiveButton("Aktualisieren") { _, _ -> start(activity, release) }
            .setNegativeButton("Später", null)
            .show()
    }

    private fun start(activity: Activity, release: Release) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !activity.packageManager.canRequestPackageInstalls()) {
            // Einmalig erlauben, dass diese App Updates installieren darf.
            checkedThisRun = false
            Toast.makeText(activity, "Bitte „Aus dieser Quelle zulassen“ einschalten und zurückkommen.", Toast.LENGTH_LONG).show()
            activity.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${activity.packageName}")),
            )
            return
        }
        val appContext = activity.applicationContext
        Toast.makeText(activity, "Update wird geladen …", Toast.LENGTH_SHORT).show()
        Thread {
            val result = runCatching { install(appContext, release.apkUrl) }
            if (result.isFailure) {
                main.post { Toast.makeText(appContext, "Update fehlgeschlagen. Bitte später nochmal.", Toast.LENGTH_LONG).show() }
            }
        }.start()
    }

    private fun install(context: Context, apkUrl: String) {
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            .apply { setAppPackageName(context.packageName) }
        val sessionId = installer.createSession(params)
        installer.openSession(sessionId).use { session ->
            val conn = open(apkUrl)
            conn.inputStream.use { input ->
                session.openWrite("update.apk", 0, conn.contentLengthLong).use { out ->
                    input.copyTo(out)
                    session.fsync(out)
                }
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0)
            val callback = PendingIntent.getBroadcast(
                context, sessionId, Intent(context, InstallReceiver::class.java), flags,
            )
            session.commit(callback.intentSender)
        }
    }

    private fun open(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 30_000
            instanceFollowRedirects = true
        }

    private fun httpGet(url: String): String =
        open(url).apply { setRequestProperty("Accept", "application/vnd.github+json") }.inputStream.bufferedReader().use { it.readText() }
}

/** Bekommt vom Android-Installer Bescheid, ob die Bestätigung angezeigt werden muss oder etwas schiefging. */
class InstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                @Suppress("DEPRECATION")
                val confirm = intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT) ?: return
                context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            PackageInstaller.STATUS_SUCCESS -> Unit
            else -> Toast.makeText(context, "Update konnte nicht installiert werden.", Toast.LENGTH_LONG).show()
        }
    }
}
