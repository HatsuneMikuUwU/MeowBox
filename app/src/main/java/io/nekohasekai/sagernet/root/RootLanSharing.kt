package io.nekohasekai.sagernet.root

import android.content.Context
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.Logs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Lightweight root LAN / Hotspot tethering forwarding helper for MeowBox TUN (`tun0`).
 */
object RootLanSharing {
    private var lanSharingStarted = false
    private var lanShareJob: Job? = null

    fun startClientSharing(context: Context): Boolean {
        if (DataStore.rootLanSharing && RootManager.isRootAvailable()) {
            if (lanShareJob != null) return false
            lanSharingStarted = true
            lanShareJob = CoroutineScope(Dispatchers.IO).launch {
                applyLanForwardingRules(enable = true)
            }
        }
        return true
    }

    fun stopClientSharing(context: Context) {
        if (!lanSharingStarted) return
        lanSharingStarted = false
        runBlocking { lanShareJob?.cancelAndJoin() }
        lanShareJob = null
        applyLanForwardingRules(enable = false)
    }

    private fun applyLanForwardingRules(enable: Boolean) {
        val op = if (enable) "-I" else "-D"
        val cmds = buildList {
            if (enable) {
                add("sysctl -w net.ipv4.ip_forward=1")
            }
            add("iptables $op FORWARD -o tun0 -j ACCEPT")
            add("iptables $op FORWARD -i tun0 -m state --state RELATED,ESTABLISHED -j ACCEPT")
            add("iptables -t nat $op POSTROUTING -o tun0 -j MASQUERADE")
        }
        for (cmd in cmds) {
            val res = RootShell.exec(cmd)
            if (enable && !res.success) {
                Logs.w("RootLanSharing: failed `$cmd`: ${res.stderr}")
            }
        }
    }
}
