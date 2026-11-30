package io.nekohasekai.sagernet.root

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import com.topjohnwu.superuser.Shell
import com.topjohnwu.superuser.ipc.RootService
import io.nekohasekai.sagernet.BuildConfig
import io.nekohasekai.sagernet.SagerNet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Client managing libsu root shell checks and IPC binding to [AutoRedirectRootServer].
 */
object AutoRedirectRootClient {
    init {
        Shell.enableVerboseLogging = BuildConfig.DEBUG
        runCatching {
            Shell.setDefaultBuilder(
                Shell.Builder.create()
                    .setFlags(Shell.FLAG_MOUNT_MASTER)
                    .setTimeout(10),
            )
        }
    }

    @Volatile
    var rootAvailable: Boolean? = null
        private set

    private var service: IRootService? = null
    private var connection: ServiceConnection? = null
    private val connectionMutex = Mutex()

    suspend fun checkRootAvailable(): Boolean {
        runCatching { Shell.getCachedShell()?.close() }
        return suspendCancellableCoroutine { continuation ->
            Shell.getShell { shell ->
                val available = shell.isRoot
                rootAvailable = available
                continuation.resume(available)
            }
        }
    }

    suspend fun bindService(): IRootService = connectionMutex.withLock {
        service?.let {
            if (it.asBinder().isBinderAlive) return it
            service = null
        }

        if (Shell.isAppGrantedRoot() == false) {
            throw IOException("root permission denied")
        }

        return withContext(Dispatchers.Main) {
            suspendCancellableCoroutine { continuation ->
                val conn = object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                        val svc = IRootService.Stub.asInterface(binder)
                        service = svc
                        connection = this
                        if (continuation.isActive) {
                            continuation.resume(svc)
                        }
                    }

                    override fun onServiceDisconnected(name: ComponentName?) {
                        service = null
                        connection = null
                    }
                }
                val intent = Intent(SagerNet.application, AutoRedirectRootServer::class.java)
                try {
                    RootService.bind(intent, conn)
                } catch (e: Exception) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(e)
                    }
                }
            }
        }
    }

    suspend fun startAutoRedirect(
        options: ByteArray,
        handler: IAutoRedirectHandler,
    ): IAutoRedirectSession {
        val svc = bindService()
        return svc.startAutoRedirect(options, handler)
    }

    fun unbind() {
        val conn = connection ?: return
        connection = null
        service = null
        runCatching {
            RootService.unbind(conn)
        }
    }
}
