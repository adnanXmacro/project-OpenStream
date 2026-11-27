package com.openstreambyadnan.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Reads YOUR version.json (same format AnyFilm uses) and offers the APK download.
 * Disabled when BuildConfig.UPDATE_JSON_URL is empty.
 */
object UpdateChecker {
    fun check(activity: Activity) {
        val url = BuildConfig.UPDATE_JSON_URL
        if (url.isBlank()) return
        Thread {
            try {
                val c = URL(url).openConnection() as HttpURLConnection
                c.connectTimeout = 8000
                c.readTimeout = 8000
                val json = JSONObject(c.inputStream.bufferedReader().use { it.readText() })
                val code = json.optInt("versionCode", 0)
                val link = json.optString("downloadUrl", "")
                if (code <= BuildConfig.VERSION_CODE || !link.startsWith("https://")) return@Thread
                val force = json.optBoolean("forceUpdate", false)
                val name = json.optString("versionName", "")
                val log = json.optString("changelog", "")
                activity.runOnUiThread {
                    if (activity.isFinishing) return@runOnUiThread
                    val b = AlertDialog.Builder(activity)
                        .setTitle("Update available $name")
                        .setMessage(log)
                        .setCancelable(!force)
                        .setPositiveButton("Download") { _, _ ->
                            activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
                        }
                    if (!force) b.setNegativeButton("Later", null)
                    b.show()
                }
            } catch (_: Exception) { /* offline or bad JSON: ignore */ }
        }.start()
    }
}
