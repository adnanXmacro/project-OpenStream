package com.openstreambyadnan.app

import android.content.Context
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Copies the bundled dashboard to private storage and starts the Python servers once. */
object BackendRuntime {
    const val WEB_URL = "http://127.0.0.1:3000/"
    private const val HEALTH_URL = "http://127.0.0.1:8000/health"

    @Volatile private var started = false

    @Synchronized
    fun start(context: Context) {
        if (started) return
        val app = context.applicationContext
        val www = File(app.filesDir, "www")
        syncWww(app, www)

        if (!Python.isStarted()) Python.start(AndroidPlatform(app))
        Python.getInstance().getModule("launcher")
            .callAttr("start", www.absolutePath, File(app.filesDir, "data").absolutePath)
        started = true
    }

    /** Blocks until the API answers /health (or timeout). Call off the main thread. */
    fun waitUntilReady(timeoutMs: Long = 90_000): Boolean {
        val end = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < end) {
            try {
                val c = URL(HEALTH_URL).openConnection() as HttpURLConnection
                c.connectTimeout = 1500
                c.readTimeout = 1500
                val ok = c.responseCode in 200..299
                c.disconnect()
                if (ok) return true
            } catch (_: Exception) { /* not up yet */ }
            Thread.sleep(500)
        }
        return false
    }

    private fun syncWww(app: Context, dest: File) {
        if (app.assets.list("")?.contains("www") != true) return
        val prefs = app.getSharedPreferences("openstream", Context.MODE_PRIVATE)
        val stamp = BuildConfig.VERSION_CODE
        if (dest.exists() && prefs.getInt("www_version", -1) == stamp) return
        dest.deleteRecursively()
        copyAsset(app, "www", dest)
        check(File(dest, "_next").exists()) {
            "assets/www/_next is missing from the APK (CSS/JS dropped). " +
            "Check androidResources.ignoreAssetsPattern in app/build.gradle.kts."
        }
        prefs.edit().putInt("www_version", stamp).apply()
    }

    private fun copyAsset(app: Context, path: String, dest: File) {
        val children = app.assets.list(path) ?: emptyArray()
        if (children.isEmpty()) {
            dest.parentFile?.mkdirs()
            app.assets.open(path).use { i -> dest.outputStream().use { o -> i.copyTo(o) } }
        } else {
            dest.mkdirs()
            for (name in children) copyAsset(app, "$path/$name", File(dest, name))
        }
    }
}
