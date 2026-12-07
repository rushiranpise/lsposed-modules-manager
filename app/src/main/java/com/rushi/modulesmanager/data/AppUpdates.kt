package com.rushi.modulesmanager.data

import com.rushi.modulesmanager.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

/**
 * Checks the latest published release of Modules Manager itself.
 *
 * The public GitHub API allows 60 requests an hour without a token, so the caller decides when
 * this runs; the app asks at most once a day and whenever the user taps the row.
 */
class AppUpdates(private val client: OkHttpClient) {

    data class Release(val version: String, val url: String, val publishedAt: String?)

    /** The newest stable release, or null when GitHub cannot be read. */
    suspend fun latest(): Release? = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("https://api.github.com/repos/$REPOSITORY/releases/latest")
                .header("Accept", "application/vnd.github+json")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body?.string() ?: return@use null
                val obj = JSONObject(body)
                if (obj.optBoolean("prerelease") || obj.optBoolean("draft")) return@use null
                val tag = obj.optString("tag_name").trim()
                val url = obj.optString("html_url").trim()
                if (tag.isEmpty() || url.isEmpty()) return@use null
                Release(
                    version = tag.removePrefix("v").removePrefix("V"),
                    url = url,
                    publishedAt = obj.optString("published_at")
                        .takeIf { it.isNotBlank() && it != "null" },
                )
            }
        }.getOrNull()
    }

    /** Whether [candidate] is a newer dotted version than the running build. */
    fun isNewer(candidate: String, current: String = BuildConfig.VERSION_NAME): Boolean =
        compareDottedVersions(candidate, current) > 0

    private companion object {
        const val REPOSITORY = "rushiranpise/lsposed-modules-manager"
    }
}

/**
 * Compares version names such as 2.3.1 and 2.4 the way a person reads them. Anything that is
 * not a number in a segment counts as zero, so a stray suffix cannot make a build look newer.
 */
internal fun compareDottedVersions(left: String, right: String): Int {
    fun parts(raw: String): List<Long> = raw.trim()
        .removePrefix("v")
        .removePrefix("V")
        .split('.', '-', '+', ' ')
        .map { it.takeWhile(Char::isDigit).toLongOrNull() ?: 0L }
    val a = parts(left)
    val b = parts(right)
    for (index in 0 until maxOf(a.size, b.size)) {
        val x = a.getOrNull(index) ?: 0L
        val y = b.getOrNull(index) ?: 0L
        if (x != y) return x.compareTo(y)
    }
    return 0
}
