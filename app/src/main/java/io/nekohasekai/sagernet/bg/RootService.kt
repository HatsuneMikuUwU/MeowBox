package io.nekohasekai.sagernet.bg

import android.annotation.SuppressLint
import android.app.Service
import android.content.Intent
import android.os.PowerManager
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.root.RootProxyManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Foreground service for Root transparent proxy mode.
 */
class RootService : Service(), BaseService.Interface {
    override val data = BaseService.Data(this)
    override val tag: String get() = "SagerNetRootService"

    override fun createNotification(profileName: String): ServiceNotification =
        ServiceNotification(this, profileName, "service-proxy", true)

    override var wakeLock: PowerManager.WakeLock? = null
    override var upstreamInterfaceName: String? = null

    @SuppressLint("WakelockTimeout")
    override fun acquireWakeLock() {
        wakeLock = SagerNet.power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "sagernet:root")
            .apply { acquire() }
    }

    override suspend fun startProcesses() {
        super.startProcesses()
        val ok = withContext(Dispatchers.IO) {
            RootProxyManager.start(this@RootService)
        }
        if (!ok) {
            Logs.e("RootService: failed to install root routing rules")
            stopRunner(false, "Failed to start root mode (check root access and binary)")
        }
    }

    override fun killProcesses() {
        RootProxyManager.stop(this)
        super.killProcesses()
    }

    override fun onBind(intent: Intent) = super.onBind(intent)

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int =
        super<BaseService.Interface>.onStartCommand(intent, flags, startId)
}
