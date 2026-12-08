package io.nekohasekai.sagernet.utils

import android.os.Build
import io.nekohasekai.sagernet.BuildConfig
import io.nekohasekai.sagernet.database.DataStore
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Dedicated GitHub Releases updater for MeowBox (Xray-core) and husi
 * (Hysteria2, Juicity, Mieru, ShadowQUIC) plugin APKs, completely separate from [AppUpdateManager].
 */
object PluginUpdateManager {

    data class PluginUpdateSource(
        val pluginId: String,
        val repo: String,
        val tagPrefix: String,
    )

    const val KEY_CACHED_PLUGIN_RELEASE = "plugin_update_cached_release"
    const val KEY_CACHED_PLUGIN_ID = "plugin_update_cached_id"
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 20_000

    private val sources = listOf(
        PluginUpdateSource("xray-plugin", "HatsuneMikuUwU/MeowBox", "plugin-xray"),
        PluginUpdateSource("mihomo-plugin", "HatsuneMikuUwU/MeowBox", "plugin-mihomo"),
        PluginUpdateSource("hysteria2-plugin", "xchacha20-poly1305/husi", "plugin-hysteria2"),
        PluginUpdateSource("juicity-plugin", "xchacha20-poly1305/husi", "plugin-juicity"),
        PluginUpdateSource("mieru-plugin", "xchacha20-poly1305/husi", "plugin-mieru"),
        PluginUpdateSource("shadowquic-plugin", "xchacha20-poly1305/husi", "plugin-shadowquic"),
    )

    fun saveCachedPendingRelease(pluginId: String, release: AppReleaseInfo) {
        DataStore.configurationStore.putString(KEY_CACHED_PLUGIN_ID, pluginId)
        DataStore.configurationStore.putString(KEY_CACHED_PLUGIN_RELEASE, AppUpdateManager.encodeRelease(release))
    }

    fun clearCachedPendingRelease() {
        DataStore.configurationStore.putString(KEY_CACHED_PLUGIN_ID, "")
        DataStore.configurationStore.putString(KEY_CACHED_PLUGIN_RELEASE, "")
    }

    fun getValidCachedPendingRelease(installedVersions: Map<String, String>): AppReleaseInfo? {
        val pluginId = DataStore.configurationStore.getString(KEY_CACHED_PLUGIN_ID, "").orEmpty()
        val cached = AppUpdateManager.readCachedRelease(KEY_CACHED_PLUGIN_RELEASE) ?: return null
        val installedVer = installedVersions[pluginId]
        if (!installedVer.isNullOrBlank() && compareSemver(extractSemver(cached.tagName), extractSemver(installedVer)) <= 0) {
            clearCachedPendingRelease()
            return null
        }
        return cached
    }

    fun isSupported(pluginId: String): Boolean = sources.any { it.pluginId == pluginId }

    suspend fun checkPluginUpdate(
        pluginId: String,
        installedVersion: String? = null,
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val source = sources.firstOrNull { it.pluginId == pluginId }
            ?: return@withContext UpdateCheckResult.UpToDate
        try {
            val releases = fetchRepoReleases(source.repo)
            resolveLatestForSource(source, releases, installedVersion)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UpdateCheckResult.Error(e.localizedMessage ?: e.javaClass.simpleName)
        }
    }

    /**
     * Checks all installed supported plugins (and defaults to xray-plugin if none installed),
     * caching one GitHub API request per repository.
     */
    suspend fun checkInstalledPlugins(
        installedVersions: Map<String, String>,
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            val targets = sources.filter { it.pluginId in installedVersions }
                .ifEmpty { listOf(sources.first()) }
            val repoCache = HashMap<String, JSONArray>()
            var lastError: String? = null

            for (source in targets) {
                val releases = repoCache.getOrPut(source.repo) {
                    try {
                        fetchRepoReleases(source.repo)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        lastError = e.localizedMessage ?: e.javaClass.simpleName
                        JSONArray()
                    }
                }
                if (releases.length() == 0) continue
                val res = resolveLatestForSource(source, releases, installedVersions[source.pluginId])
                if (res is UpdateCheckResult.Available) {
                    saveCachedPendingRelease(source.pluginId, res.release)
                    return@withContext res
                }
            }
            if (lastError != null && repoCache.values.all { it.length() == 0 }) {
                UpdateCheckResult.Error(lastError)
            } else {
                clearCachedPendingRelease()
                UpdateCheckResult.UpToDate
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UpdateCheckResult.Error(e.localizedMessage ?: e.javaClass.simpleName)
        }
    }

    private fun fetchRepoReleases(repo: String): JSONArray {
        val url = "https://api.github.com/repos/$repo/releases?per_page=30"
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "MeowBox/${BuildConfig.VERSION_NAME}")
        }
        val code = conn.responseCode
        if (code !in 200..299) {
            conn.disconnect()
            error("HTTP $code")
        }
        val raw = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()
        return JSONArray(raw)
    }

    private fun resolveLatestForSource(
        source: PluginUpdateSource,
        releases: JSONArray,
        installedVersion: String?,
    ): UpdateCheckResult {
        val prefix = source.tagPrefix.lowercase()
        var bestCandidate: AppReleaseInfo? = null

        for (i in 0 until releases.length()) {
            val obj = releases.optJSONObject(i) ?: continue
            if (obj.optBoolean("draft", false)) continue
            val tag = obj.optString("tag_name").trim()
            val lowerTag = tag.lowercase()
            if (!lowerTag.startsWith("$prefix-") && lowerTag != prefix && !lowerTag.contains(prefix)) continue

            val prerelease = obj.optBoolean("prerelease", false)
            val info = parsePluginRelease(source.repo, obj, tag, prerelease)
            if (info.apkDownloadUrl.isNullOrBlank()) continue

            if (bestCandidate == null || compareSemver(extractSemver(info.tagName), extractSemver(bestCandidate.tagName)) > 0) {
                bestCandidate = info
            }
        }

        if (bestCandidate == null) {
            return UpdateCheckResult.UpToDate
        }

        if (!installedVersion.isNullOrBlank()) {
            val cmp = compareSemver(extractSemver(bestCandidate.tagName), extractSemver(installedVersion))
            if (cmp <= 0) {
                return UpdateCheckResult.UpToDate
            }
        }

        return UpdateCheckResult.Available(bestCandidate)
    }

    private fun parsePluginRelease(
        repo: String,
        obj: JSONObject,
        tag: String,
        prerelease: Boolean,
    ): AppReleaseInfo {
        val matchedAsset = pickBestPluginApkAsset(obj.optJSONArray("assets"))
        return AppReleaseInfo(
            tagName = tag,
            name = obj.optString("name").ifBlank { tag },
            body = obj.optString("body").trim(),
            htmlUrl = obj.optString("html_url").ifBlank {
                "https://github.com/$repo/releases/tag/$tag"
            },
            isPrerelease = prerelease,
            apkDownloadUrl = matchedAsset?.optString("browser_download_url")?.takeIf { it.isNotBlank() },
            apkFileName = matchedAsset?.optString("name")?.takeIf { it.isNotBlank() },
            apkSizeBytes = matchedAsset?.optLong("size", -1L) ?: -1L,
        )
    }

    private fun pickBestPluginApkAsset(assets: JSONArray?): JSONObject? {
        if (assets == null || assets.length() == 0) return null
        val apks = mutableListOf<JSONObject>()
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name")
            if (name.endsWith(".apk", ignoreCase = true)) {
                apks.add(asset)
            }
        }
        if (apks.isEmpty()) return null

        val abis = Build.SUPPORTED_ABIS.orEmpty()
        for (abi in abis) {
            val match = apks.firstOrNull { it.optString("name").contains(abi, ignoreCase = true) }
            if (match != null) return match
        }
        return apks.firstOrNull { it.optString("name").contains("universal", ignoreCase = true) }
            ?: apks.firstOrNull()
    }

    private fun extractSemver(raw: String): List<Int> {
        val match = Regex("""(\d+)\.(\d+)(?:\.(\d+))?""").find(raw) ?: return listOf(0, 0, 0)
        return listOf(
            match.groupValues[1].toIntOrNull() ?: 0,
            match.groupValues[2].toIntOrNull() ?: 0,
            match.groupValues[3].toIntOrNull() ?: 0,
        )
    }

    private fun compareSemver(a: List<Int>, b: List<Int>): Int {
        for (i in 0 until 3) {
            val diff = a.getOrElse(i) { 0 }.compareTo(b.getOrElse(i) { 0 })
            if (diff != 0) return diff
        }
        return 0
    }
}
