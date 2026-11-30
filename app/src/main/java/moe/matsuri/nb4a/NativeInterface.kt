package moe.matsuri.nb4a

import android.content.Context
import android.net.ConnectivityManager
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.DeadObjectException
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.os.Process
import androidx.annotation.RequiresApi
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.root.AutoRedirectRootClient
import io.nekohasekai.sagernet.root.IAutoRedirectHandler
import io.nekohasekai.sagernet.root.IAutoRedirectSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import libcore.AutoRedirectHandler
import libcore.AutoRedirectSession
import io.nekohasekai.sagernet.bg.ServiceNotification
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ktx.app
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.utils.PackageCache
import libcore.BoxPlatformInterface
import libcore.Libcore
import libcore.NB4AInterface
import java.net.InetSocketAddress

class NativeInterface : BoxPlatformInterface, NB4AInterface {

    //  libbox interface

    override fun autoDetectInterfaceControl(fd: Int) {
        DataStore.vpnService?.protect(fd)
    }

    override fun openTun(singTunOptionsJson: String, tunPlatformOptionsJson: String): Long {
        if (DataStore.vpnService == null) {
            throw Exception("no VpnService")
        }
        return DataStore.vpnService!!.startVpn(singTunOptionsJson, tunPlatformOptionsJson).toLong()
    }

    override fun useProcFS(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun findConnectionOwner(
        ipProto: Int, srcIp: String, srcPort: Int, destIp: String, destPort: Int
    ): Int {
        val uid = SagerNet.connectivity.getConnectionOwnerUid(
            ipProto, InetSocketAddress(srcIp, srcPort), InetSocketAddress(destIp, destPort)
        )
        if (uid == Process.INVALID_UID) {
            error("android: connection owner not found")
        }
        return uid
    }

    override fun packageNameByUid(uid: Int): String {
        PackageCache.awaitLoadSync()

        if (uid <= 1000L) {
            return "android"
        }

        val packageNames = PackageCache.uidMap[uid]
        if (!packageNames.isNullOrEmpty()) for (packageName in packageNames) {
            return packageName
        }

        error("unknown uid $uid")
    }

    override fun uidByPackageName(packageName: String): Int {
        PackageCache.awaitLoadSync()
        return PackageCache[packageName] ?: 0
    }

    @Suppress("DEPRECATION")
    override fun wifiState(): String {
        val connectionInfo: WifiInfo? = run {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val activeNet = SagerNet.underlyingNetwork ?: SagerNet.connectivity.activeNetwork
                val caps = activeNet?.let { SagerNet.connectivity.getNetworkCapabilities(it) }
                (caps?.transportInfo as? WifiInfo)
            } else {
                null
            }
        } ?: run {
            val wifiManager =
                app.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            wifiManager?.connectionInfo
        }
        if (connectionInfo == null) return ","
        var ssid = connectionInfo.ssid.orEmpty()
        if (ssid == "<unknown ssid>") {
            return ","
        }
        if (ssid.startsWith("\"") && ssid.endsWith("\"") && ssid.length >= 2) {
            ssid = ssid.substring(1, ssid.length - 1)
        }
        val bssid = connectionInfo.bssid.orEmpty()
        return "$ssid,$bssid"
    }

    override fun usePlatformAutoRedirect(): Boolean {
        if (DataStore.serviceMode != Key.MODE_ROOT) return false
        return AutoRedirectRootClient.rootAvailable ?: runBlocking(Dispatchers.IO) {
            AutoRedirectRootClient.checkRootAvailable()
        }
    }

    override fun createAutoRedirect(
        options: ByteArray?,
        handler: AutoRedirectHandler?,
    ): AutoRedirectSession {
        val opts = options ?: error("missing auto-redirect options")
        val cb = handler ?: error("missing auto-redirect handler")
        val binderHandler = object : IAutoRedirectHandler.Stub() {
            override fun writeLog(level: Int, message: String?) {
                cb.writeLog(level, message)
            }

            override fun judgeFlow(
                ipProtocol: Int,
                sourceAddress: String?,
                sourcePort: Int,
                destinationAddress: String?,
                destinationPort: Int,
                firstPacket: ByteArray?,
            ): Int = try {
                cb.judgeFlow(
                    ipProtocol,
                    sourceAddress.orEmpty(),
                    sourcePort,
                    destinationAddress.orEmpty(),
                    destinationPort,
                    firstPacket ?: ByteArray(0),
                )
            } catch (e: Exception) {
                throw IllegalStateException(e.message ?: e.toString())
            }

            override fun getRedirectListener(): ParcelFileDescriptor = try {
                ParcelFileDescriptor.adoptFd(cb.redirectListenerFileDescriptor())
            } catch (e: Exception) {
                throw IllegalStateException(e.message ?: e.toString())
            }

            override fun getRouteAddressSet(): ParcelFileDescriptor = try {
                ParcelFileDescriptor.adoptFd(cb.routeAddressSetFileDescriptor())
            } catch (e: Exception) {
                throw IllegalStateException(e.message ?: e.toString())
            }
        }
        val session = runBlocking(Dispatchers.IO) {
            AutoRedirectRootClient.startAutoRedirect(opts, binderHandler)
        }
        return RootAutoRedirectSessionWrapper(session)
    }

    private class RootAutoRedirectSessionWrapper(
        private val session: IAutoRedirectSession,
    ) : AutoRedirectSession, IBinder.DeathRecipient {
        init {
            session.asBinder().linkToDeath(this, 0)
        }

        override fun binderDied() {
            Logs.e("auto-redirect root service died, stopping service")
            SagerNet.stopService()
        }

        override fun close() {
            runCatching { session.asBinder().unlinkToDeath(this, 0) }
            try {
                session.close()
            } catch (_: DeadObjectException) {
            }
        }

        override fun updateRouteAddressSet() {
            session.updateRouteAddressSet()
        }
    }

    // nb4a interface

    override fun useOfficialAssets(): Boolean {
        return DataStore.rulesProvider == 0
    }

    override fun selector_OnProxySelected(selectorTag: String, tag: String) {
        if (selectorTag != "proxy") {
            Logs.d("other selector: $selectorTag")
            return
        }
        Libcore.resetAllConnections(true)
        DataStore.baseService?.apply {
            runOnDefaultDispatcher {
                val id = data.proxy!!.config.profileTagMap
                    .filterValues { it == tag }.keys.firstOrNull() ?: -1
                val ent = SagerDatabase.proxyDao.getById(id) ?: return@runOnDefaultDispatcher
                // traffic & title
                data.proxy?.apply {
                    looper?.selectMain(id)
                    displayProfileName = ServiceNotification.genTitle(ent)
                    data.notification?.postNotificationTitle(displayProfileName)
                }
                // post binder
                data.binder.broadcast { b ->
                    b.cbSelectorUpdate(id)
                }
            }
        }
    }

}
