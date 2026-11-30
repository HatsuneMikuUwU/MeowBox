package io.nekohasekai.sagernet.root

import android.content.Intent
import android.os.IBinder
import android.os.RemoteException
import android.util.Log
import com.topjohnwu.superuser.ipc.RootService
import libcore.AutoRedirectHandler
import libcore.AutoRedirectSession
import libcore.Libcore
import java.io.IOException

/**
 * Privileged libsu RootService hosting sing-box's native AutoRedirect engine.
 */
class AutoRedirectRootServer : RootService() {

    private val sessions = mutableSetOf<AutoRedirectSessionBinder>()
    private val lifecycleLock = Any()
    private var destroyed = false

    private val binder = object : IRootService.Stub() {
        override fun destroy() {
            stopSelf()
        }

        override fun startAutoRedirect(
            options: ByteArray?,
            handler: IAutoRedirectHandler?,
        ): IAutoRedirectSession {
            if (options == null || handler == null) {
                throw IllegalArgumentException("missing auto-redirect options or handler")
            }
            synchronized(lifecycleLock) {
                if (destroyed) {
                    throw IllegalStateException("root service is shutting down")
                }
                return try {
                    startAutoRedirectLocked(options, handler)
                } catch (e: Exception) {
                    throw IllegalStateException(e.message ?: e.toString())
                }
            }
        }

        private fun startAutoRedirectLocked(
            options: ByteArray,
            handler: IAutoRedirectHandler,
        ): IAutoRedirectSession {
            val session = Libcore.newAutoRedirectService(
                options,
                object : AutoRedirectHandler {
                    override fun writeLog(level: Int, message: String?) {
                        try {
                            handler.writeLog(level, message)
                        } catch (_: RemoteException) {
                        }
                    }

                    override fun judgeFlow(
                        ipProtocol: Int,
                        sourceAddress: String?,
                        sourcePort: Int,
                        destinationAddress: String?,
                        destinationPort: Int,
                        firstPacket: ByteArray?,
                    ): Int = try {
                        handler.judgeFlow(
                            ipProtocol,
                            sourceAddress.orEmpty(),
                            sourcePort,
                            destinationAddress.orEmpty(),
                            destinationPort,
                            firstPacket ?: ByteArray(0),
                        )
                    } catch (e: RemoteException) {
                        throw IOException(e)
                    }

                    override fun redirectListenerFileDescriptor(): Int = try {
                        val listener = handler.redirectListener
                            ?: throw IOException("no redirect listener")
                        listener.detachFd()
                    } catch (e: RemoteException) {
                        throw IOException(e)
                    }

                    override fun routeAddressSetFileDescriptor(): Int = try {
                        val addressSet = handler.routeAddressSet
                            ?: throw IOException("no route address set")
                        addressSet.detachFd()
                    } catch (e: RemoteException) {
                        throw IOException(e)
                    }
                },
            )
            val sessionBinder = AutoRedirectSessionBinder(session, handler.asBinder())
            synchronized(sessions) {
                sessions.add(sessionBinder)
            }
            try {
                handler.asBinder().linkToDeath(sessionBinder, 0)
            } catch (e: RemoteException) {
                sessionBinder.closeSession()
                throw e
            }
            return sessionBinder
        }
    }

    override fun onBind(intent: Intent): IBinder = binder

    override fun onDestroy() {
        synchronized(lifecycleLock) {
            destroyed = true
            val active = synchronized(sessions) { sessions.toList() }
            for (s in active) {
                runCatching { s.closeSession() }
            }
        }
        super.onDestroy()
    }

    private inner class AutoRedirectSessionBinder(
        private val session: AutoRedirectSession,
        private val handlerBinder: IBinder,
    ) : IAutoRedirectSession.Stub(),
        IBinder.DeathRecipient {

        private var closed = false

        override fun binderDied() {
            Log.w("AutoRedirectRootServer", "auto-redirect handler died, closing session")
            closeSession()
        }

        override fun close() {
            try {
                closeSession()
            } catch (e: Exception) {
                throw IllegalStateException(e.message ?: e.toString())
            }
            runCatching { handlerBinder.unlinkToDeath(this, 0) }
        }

        override fun updateRouteAddressSet() {
            try {
                session.updateRouteAddressSet()
            } catch (e: Exception) {
                throw IllegalStateException(e.message ?: e.toString())
            }
        }

        fun closeSession() {
            synchronized(this) {
                if (closed) return
                closed = true
                try {
                    session.close()
                } finally {
                    synchronized(sessions) {
                        sessions.remove(this)
                    }
                }
            }
        }
    }
}
