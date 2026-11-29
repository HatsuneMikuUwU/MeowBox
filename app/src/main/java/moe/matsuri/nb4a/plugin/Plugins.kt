package moe.matsuri.nb4a.plugin

import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.ProviderInfo
import android.net.Uri
import android.os.Build
import android.widget.Toast
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.plugin.PluginManager.loadString
import io.nekohasekai.sagernet.utils.PackageCache

object Plugins {
    const val AUTHORITIES_PREFIX_HUSI_EXE = "fr.husi.plugin."
    const val AUTHORITIES_PREFIX_EXCLAVE_EXE = "com.github.dyhkwong."
    const val AUTHORITIES_PREFIX_SEKAI_EXE = "io.nekohasekai.sagernet.plugin."
    const val AUTHORITIES_PREFIX_NEKO_EXE = "moe.matsuri.exe."

    private val BUILTIN_PREFIXES = listOf(
        AUTHORITIES_PREFIX_HUSI_EXE,
        AUTHORITIES_PREFIX_EXCLAVE_EXE,
        AUTHORITIES_PREFIX_SEKAI_EXE,
        AUTHORITIES_PREFIX_NEKO_EXE,
    )

    const val ACTION_NATIVE_PLUGIN = "io.nekohasekai.sagernet.plugin.ACTION_NATIVE_PLUGIN"

    const val METADATA_KEY_ID = "io.nekohasekai.sagernet.plugin.id"
    const val METADATA_KEY_EXECUTABLE_PATH = "io.nekohasekai.sagernet.plugin.executable_path"

    private fun customPrefixes(): List<String> = DataStore.customPluginPrefix
        .lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() && it != "." }

    fun isExe(pkg: PackageInfo): Boolean {
        if (pkg.providers?.isEmpty() == true) return false
        val provider = pkg.providers?.get(0) ?: return false
        val auth = provider.authority ?: return false
        return BUILTIN_PREFIXES.any { auth.startsWith(it) }
                || customPrefixes().any { auth.startsWith(it) }
    }

    fun preferExePrefix(): String {
        return AUTHORITIES_PREFIX_HUSI_EXE
    }

    fun isUsingMatsuriExe(pluginId: String): Boolean {
        getPlugin(pluginId)?.apply {
            if (authority.startsWith(AUTHORITIES_PREFIX_NEKO_EXE)) {
                return true
            }
        }
        return false
    }

    fun displayExeProvider(pkgName: String): String {
        return when {
            pkgName.startsWith(AUTHORITIES_PREFIX_HUSI_EXE) -> "husi"
            pkgName.startsWith(AUTHORITIES_PREFIX_EXCLAVE_EXE) -> "Exclave"
            pkgName.startsWith(AUTHORITIES_PREFIX_SEKAI_EXE) -> "SagerNet"
            pkgName.startsWith(AUTHORITIES_PREFIX_NEKO_EXE) -> "Matsuri"
            customPrefixes().any { pkgName.startsWith(it) } -> "Custom"
            else -> "Unknown"
        }
    }

    fun getPlugin(pluginId: String): ProviderInfo? {
        if (pluginId.isBlank()) return null
        getPluginExternal(pluginId)?.let { return it }
        // internal so
        return ProviderInfo().apply { authority = AUTHORITIES_PREFIX_HUSI_EXE }
    }

    fun getPluginExternal(pluginId: String): ProviderInfo? {
        if (pluginId.isBlank()) return null

        var providers = getExtPluginOld(pluginId)
        if (providers.isEmpty()) providers = getExtPluginNew(pluginId)
        if (providers.isEmpty()) return null

        if (providers.size > 1) {
            for (prefix in BUILTIN_PREFIXES) {
                val matched = providers.filter { it.authority.startsWith(prefix) }
                if (matched.isNotEmpty()) {
                    providers = matched
                    break
                }
            }
        }

        if (providers.size > 1) {
            val message =
                "Conflicting plugins found from: ${providers.joinToString { it.packageName }}"
            Toast.makeText(SagerNet.application, message, Toast.LENGTH_LONG).show()
        }

        return providers[0]
    }

    private fun getExtPluginNew(pluginId: String): List<ProviderInfo> {
        PackageCache.awaitLoadSync()
        val pkgs = PackageCache.installedPluginPackages
            .map { it.value }
            .filter { it.providers?.get(0)?.loadString(METADATA_KEY_ID) == pluginId }
        return pkgs.mapNotNull { it.providers?.get(0) }
    }

    private fun buildUri(id: String, auth: String) = Uri.Builder()
        .scheme("plugin")
        .authority(auth)
        .path("/$id")
        .build()

    private fun getExtPluginOld(pluginId: String): List<ProviderInfo> {
        var flags = PackageManager.GET_META_DATA
        if (Build.VERSION.SDK_INT >= 24) {
            flags =
                flags or PackageManager.MATCH_DIRECT_BOOT_UNAWARE or PackageManager.MATCH_DIRECT_BOOT_AWARE
        }
        val listHusi = SagerNet.application.packageManager.queryIntentContentProviders(
            Intent(ACTION_NATIVE_PLUGIN, buildUri(pluginId, "fr.husi")), flags
        )
        val list1 = SagerNet.application.packageManager.queryIntentContentProviders(
            Intent(ACTION_NATIVE_PLUGIN, buildUri(pluginId, "io.nekohasekai.sagernet")), flags
        )
        val list2 = SagerNet.application.packageManager.queryIntentContentProviders(
            Intent(ACTION_NATIVE_PLUGIN, buildUri(pluginId, "moe.matsuri.lite")), flags
        )
        return (listHusi + list1 + list2).mapNotNull {
            it.providerInfo
        }.distinctBy { it.packageName }.filter { it.exported }
    }
}
