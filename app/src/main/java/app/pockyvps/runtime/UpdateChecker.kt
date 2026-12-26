package app.pockyvps.runtime

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

data class UpdateInfo(
    val latestVersion: String,
    val releaseUrl: String,
    val apkUrl: String?,
    val notes: String,
)

/**
 * Checks GitHub Releases for a newer PockyVPS. The app only checks
 * and links out; downloading and installing stays with Android's
 * normal flow, and an in-place update needs the same signing key
 * as the installed build.
 */
object UpdateChecker {
    private const val LATEST_RELEASE =
        "https://api.github.com/repos/arifinsiddiqzisan/PockyVPS" +
            "/releases/latest"

    fun check(currentVersion: String, onResult: (UpdateInfo?) -> Unit) {
        thread(isDaemon = true, name = "pocky-update-check") {
            val info = runCatching {
                val connection = URL(LATEST_RELEASE)
                    .openConnection() as HttpURLConnection
                connection.setRequestProperty(
                    "Accept", "application/vnd.github+json"
                )
                connection.setRequestProperty("User-Agent", "PockyVPS")
                connection.connectTimeout = 10_000
                connection.readTimeout = 10_000
                val body = connection.inputStream
                    .bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val tag = json.optString("tag_name")
                    .removePrefix("v").trim()
                val assets = json.optJSONArray("assets")
                var apkUrl: String? = null
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        if (asset.optString("name")
                                .endsWith(".apk", ignoreCase = true)
                        ) {
                            apkUrl = asset.optString(
                                "browser_download_url"
                            ).ifBlank { null }
                            break
                        }
                    }
                }
                UpdateInfo(
                    latestVersion = tag,
                    releaseUrl = json.optString("html_url"),
                    apkUrl = apkUrl,
                    notes = json.optString("body").take(600),
                ).takeIf { isNewer(it.latestVersion, currentVersion) }
            }.getOrNull()
            onResult(info)
        }
    }

    /** Compare dotted versions numerically, e.g. 1.10.0 > 1.9.9. */
    fun isNewer(latest: String, current: String): Boolean {
        fun parts(version: String) = version.split(".")
            .map { it.filter { c -> c.isDigit() }.toIntOrNull() ?: 0 }
        val a = parts(latest)
        val b = parts(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }
}
