package io.nekohasekai.sagernet.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import io.nekohasekai.sagernet.ktx.app
import io.nekohasekai.sagernet.ktx.listenForPackageChanges
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import moe.matsuri.nb4a.plugin.Plugins

object PackageCache {

    private data class Snapshot(
        val installedPackages: Map<String, PackageInfo>,
        val installedPluginPackages: Map<String, PackageInfo>,
        val installedApps: Map<String, ApplicationInfo>,
        val packageMap: Map<String, Int>,
        val uidMap: Map<Int, Set<String>>,
    )

    private val snapshot = MutableStateFlow<Snapshot?>(null)
    private val registered = AtomicBoolean(false)
    private val reloadLock = Any()
    private val labelMap = ConcurrentHashMap<String, String>()

    val installedPackages: Map<String, PackageInfo>
        get() = snapshot.value?.installedPackages.orEmpty()

    val installedPluginPackages: Map<String, PackageInfo>
        get() = snapshot.value?.installedPluginPackages.orEmpty()

    val installedApps: Map<String, ApplicationInfo>
        get() = snapshot.value?.installedApps.orEmpty()

    val packageMap: Map<String, Int>
        get() = snapshot.value?.packageMap.orEmpty()

    val uidMap: Map<Int, Set<String>>
        get() = snapshot.value?.uidMap.orEmpty()

    // called from init (suspend)
    fun register() {
        if (registered.getAndSet(true)) return
        reload()
        app.listenForPackageChanges(false) {
            reload()
            labelMap.clear()
        }
    }

    @SuppressLint("InlinedApi")
    fun reload() {
        synchronized(reloadLock) {
            val rawPackageInfo = app.packageManager.getInstalledPackages(
                PackageManager.MATCH_UNINSTALLED_PACKAGES
                    or PackageManager.GET_PERMISSIONS
                    or PackageManager.GET_PROVIDERS
                    or PackageManager.GET_META_DATA,
            )

            val newInstalledPackages = rawPackageInfo.filter {
                when (it.packageName) {
                    "android" -> true
                    else -> it.requestedPermissions?.contains(Manifest.permission.INTERNET) == true
                }
            }.associateBy { it.packageName }

            val newInstalledPluginPackages = rawPackageInfo.filter {
                Plugins.isExe(it)
            }.associateBy { it.packageName }

            val installed = app.packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            val newInstalledApps = installed.associateBy { it.packageName }
            val newPackageMap = installed.associate { it.packageName to it.uid }
            val newUidMap = HashMap<Int, HashSet<String>>()
            for (info in installed) {
                newUidMap.getOrPut(info.uid) { HashSet() }.add(info.packageName)
            }

            snapshot.value = Snapshot(
                installedPackages = newInstalledPackages,
                installedPluginPackages = newInstalledPluginPackages,
                installedApps = newInstalledApps,
                packageMap = newPackageMap,
                uidMap = newUidMap,
            )
        }
    }

    operator fun get(uid: Int): Set<String>? = snapshot.value?.uidMap?.get(uid)

    operator fun get(packageName: String): Int? = snapshot.value?.packageMap?.get(packageName)

    fun isLoaded(): Boolean = snapshot.value != null

    fun awaitLoadSync() {
        if (snapshot.value != null) {
            return
        }
        if (!registered.get()) {
            register()
            return
        }
        runBlocking {
            snapshot.filterNotNull().first()
        }
    }

    fun loadLabel(packageName: String): String {
        labelMap[packageName]?.let { return it }
        val info = snapshot.value?.installedApps?.get(packageName) ?: return packageName
        val label = info.loadLabel(app.packageManager).toString()
        labelMap[packageName] = label
        return label
    }
}
