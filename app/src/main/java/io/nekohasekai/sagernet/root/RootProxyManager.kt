package io.nekohasekai.sagernet.root

import android.content.Context
import android.net.LocalServerSocket
import android.os.ParcelFileDescriptor
import android.os.Process
import android.os.SystemClock
import io.nekohasekai.sagernet.IPv6Mode
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ktx.isIpAddress
import java.io.File

/**
 * Installs and removes iptables / ip-rule routing that steers system-wide traffic
 * into sing-box's native `tun` inbound (`utun7788`), opened as root via `libroottun.so`
 * and passed into `:bg` over an abstract Unix socket (`SCM_RIGHTS`).
 */
object RootProxyManager {

    private const val CHAIN = "RNB_FILTER"
    private const val TUN = "utun7788"
    private const val TABLE = 2024
    private const val PRIORITY = 1000
    private const val FWMARK = 255
    private const val PROTECTED_VPN_MARK = "0x20000/0x20000"
    private const val MARK_SPEC = "0x20000000/0x20000000"
    private const val DNS_TETHER_UID = 1052
    private val systemNetworkBypassUids = listOf(1001, 1010, 1029, 1073)
    private const val TUN_ADDR_V4 = "198.18.0.1/15"
    private const val TUN_ADDR_V6 = "fdfe:dcba:9876::1/64"
    private const val ROOTTUN_BIN = "libroottun.so"
    private const val FWD_CHAIN = "RNB_FWD"
    private const val DNS_CHAIN = "RNB_DNS"
    private const val DNS_OUT_CHAIN = "RNB_DNS_OUT"
    private const val V6_CHAIN = "RNB6_FILTER"
    private const val V6_FWD_CHAIN = "RNB6_FWD"
    private const val V6_PRE_CHAIN = "RNB6_PRE"
    private const val FALLBACK_LAN_DNS = "1.1.1.1"
    private const val OOM_SCORE = "-1000"

    private val lock = Any()

    // Intranet & reserved CIDRs aligned with box_for_magisk (includes 100.64.0.0/10 carrier CGNAT)
    private val bypassCidrs = listOf(
        "0.0.0.0/8", "10.0.0.0/8", "100.64.0.0/10", "127.0.0.0/8",
        "169.254.0.0/16", "172.16.0.0/12", "192.0.0.0/24", "192.0.2.0/24",
        "192.88.99.0/24", "192.168.0.0/16", "198.51.100.0/24", "203.0.113.0/24",
        "224.0.0.0/4", "240.0.0.0/4", "255.255.255.255/32"
    )

    private val bypassCidrsV6 = listOf(
        "::/128", "::1/128", "::ffff:0:0/96", "100::/64",
        "fe80::/10", "fc00::/7", "ff00::/8"
    )

    private val lanInterfaces = listOf("ap+", "wlan+", "rndis+", "swlan+", "ncm+", "eth+")

    /** Opens `utun7788` via root (`libroottun.so`) and returns the detached TUN file descriptor for sing-box. */
    fun openRootTun(context: Context): Int {
        val bin = File(context.applicationInfo.nativeLibraryDir, ROOTTUN_BIN)
        check(bin.exists()) { "Root TUN helper binary missing at ${bin.absolutePath}" }
        val sockName = "meowbox_roottun_${Process.myPid()}_${SystemClock.elapsedRealtimeNanos()}"
        val safeBin = bin.absolutePath.replace("'", "'\\''")
        val cmd = "'$safeBin' $TUN '$sockName'"

        LocalServerSocket(sockName).use { server ->
            @Volatile var helperError: String? = null
            val helperThread = Thread({
                val res = RootShell.runInline(cmd, timeoutSeconds = 10)
                if (!res.success) {
                    helperError = res.output.ifBlank { "exit ${res.code}" }
                    runCatching { server.close() }
                }
            }, "roottun-helper").apply { start() }

            val client = try {
                server.accept()
            } catch (e: Exception) {
                helperThread.join(1000)
                throw IllegalStateException("Failed to open root TUN ($TUN): ${helperError ?: e.message}", e)
            }

            client.use { sock ->
                sock.soTimeout = 5000
                sock.inputStream.read()
                val fds = sock.ancillaryFileDescriptors
                if (fds.isNullOrEmpty()) {
                    throw IllegalStateException("Root TUN helper did not transfer file descriptor")
                }
                return ParcelFileDescriptor.dup(fds[0]).detachFd()
            }
        }
    }

    fun start(context: Context): Boolean = synchronized(lock) {
        teardownRulesOnly(context)
        val script = buildRoutingSetup(context) ?: return false
        val result = RootShell.runScript(context, "setup_rules.sh", script)
        if (!result.success) {
            Logs.e("RootProxyManager: setup failed, rolling back:\n${result.output}")
            teardownRulesOnly(context)
            return false
        }
        true
    }

    fun stop(context: Context) = synchronized(lock) {
        teardownRulesOnly(context)
        Logs.i("RootProxyManager: rules removed")
    }

    /** Fast health probe checking that `utun7788` is up and policy rule for table 2024 is active. */
    fun isHealthy(context: Context): Boolean = synchronized(lock) {
        val cmd = "ip link show $TUN >/dev/null 2>&1 && ip rule show | grep -q 'lookup $TABLE'"
        RootShell.runInline(cmd, timeoutSeconds = 5, logFailure = false).success
    }

    private fun teardownRulesOnly(context: Context) {
        RootShell.runScript(context, "teardown_rules.sh", buildTeardown(context))
    }

    private fun resolvePackageUids(context: Context, packages: List<String>): List<String> {
        val pm = context.packageManager
        val uids = LinkedHashSet<String>()
        for (pkg in packages) {
            try {
                val info = pm.getApplicationInfo(pkg, 0)
                uids.add(info.uid.toString())
            } catch (_: Exception) {
            }
        }
        return uids.toList()
    }

    private fun remoteDnsIps(): List<String> {
        return DataStore.remoteDns.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .map { it.substringAfter("://").substringBefore('/').substringBefore(':').trim('[', ']') }
            .filter { it.isIpAddress() }
            .toList()
    }

    private fun iptInitPreamble(): String = buildString {
        appendLine("IPT='iptables -w 5'")
        appendLine("iptables -w 1 -L -n >/dev/null 2>&1 || IPT='iptables'")
        appendLine("IP6T='ip6tables -w 5'")
        appendLine("ip6tables -w 1 -L -n >/dev/null 2>&1 || IP6T='ip6tables'")
    }

    private fun buildRoutingSetup(context: Context): String? {
        val appUid = context.applicationInfo.uid
        val mtu = DataStore.mtu.coerceIn(1280, 9000)
        val runDir = File(context.filesDir, RootShell.ROOT_RUNTIME_DIR)
        if (!runDir.isDirectory && !runDir.mkdirs()) {
            Logs.e("RootProxyManager: failed to create runtime directory at ${runDir.absolutePath}")
            return null
        }
        val oomGuardPid = File(runDir, "oomguard.pid").absolutePath
        val teardownScriptPath = File(runDir, "teardown_rules.sh").absolutePath
        val ipv6 = DataStore.ipv6Mode != IPv6Mode.DISABLE
        val lanShare = DataStore.rootLanSharing
        val corePid = Process.myPid()

        val perAppEnabled = DataStore.proxyApps
        val bypassApps = DataStore.bypass
        val selectedUids = if (perAppEnabled) {
            val pkgs = DataStore.individual.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
            if (pkgs.isNotEmpty()) resolvePackageUids(context, pkgs) else emptyList()
        } else {
            emptyList()
        }

        return buildString {
            appendLine("set -e")
            append(iptInitPreamble())
            appendLine("nohup sh -c 'while [ -d /proc/$corePid ]; do echo $OOM_SCORE > /proc/$corePid/oom_score_adj 2>/dev/null; sleep 5; done; [ -f \"$teardownScriptPath\" ] && sh \"$teardownScriptPath\" >/dev/null 2>&1' >/dev/null 2>&1 &")
            appendLine("echo \$! > '$oomGuardPid'")
            appendLine("i=0; while [ \$i -lt 30 ]; do ip link show $TUN >/dev/null 2>&1 && break; sleep 0.2; i=\$((i+1)); done")
            appendLine("ip link show $TUN >/dev/null 2>&1 || { echo 'sing-box tun device $TUN not present'; exit 1; }")
            appendLine("echo 0 > /proc/sys/net/ipv4/conf/$TUN/rp_filter 2>/dev/null || true")
            appendLine("echo 0 > /proc/sys/net/ipv4/conf/all/rp_filter 2>/dev/null || true")
            appendLine("echo 0 > /proc/sys/net/ipv4/conf/default/rp_filter 2>/dev/null || true")
            appendLine("ip addr replace $TUN_ADDR_V4 dev $TUN 2>/dev/null || ip addr add $TUN_ADDR_V4 dev $TUN 2>/dev/null || true")
            appendLine("ip link set dev $TUN mtu $mtu up")
            appendLine("ip route replace default dev $TUN table $TABLE mtu $mtu")
            appendLine("ip rule add fwmark $MARK_SPEC table $TABLE priority $PRIORITY")
            append(buildMangleMarking("\$IPT", false, appUid, perAppEnabled, bypassApps, selectedUids, lanShare))
            appendLine("\$IPT -t mangle -D POSTROUTING -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --clamp-mss-to-pmtu 2>/dev/null || true")
            appendLine("\$IPT -t mangle -A POSTROUTING -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --clamp-mss-to-pmtu 2>/dev/null || true")
            append(buildDnsDnat("\$IPT", false))
            if (lanShare) {
                append(buildLanShareSetup(ipv6, mtu))
            }
            appendLine("set +e")
            if (ipv6) {
                appendLine("ip -6 addr replace $TUN_ADDR_V6 dev $TUN 2>/dev/null || ip -6 addr add $TUN_ADDR_V6 dev $TUN 2>/dev/null || true")
                appendLine("ip -6 route replace default dev $TUN table $TABLE mtu $mtu 2>/dev/null || true")
                appendLine("ip -6 rule add fwmark $MARK_SPEC table $TABLE priority $PRIORITY 2>/dev/null || true")
                append(buildMangleMarking("\$IP6T", true, appUid, perAppEnabled, bypassApps, selectedUids, lanShare))
                appendLine("\$IP6T -t mangle -D POSTROUTING -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --clamp-mss-to-pmtu 2>/dev/null || true")
                appendLine("\$IP6T -t mangle -A POSTROUTING -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --clamp-mss-to-pmtu 2>/dev/null || true")
                append(buildDnsDnat("\$IP6T", true))
            } else {
                append(buildV6Blackhole(appUid, perAppEnabled, bypassApps, selectedUids))
            }
        }
    }

    internal fun buildMangleMarking(
        cmd: String,
        isV6: Boolean,
        appUid: Int,
        perAppEnabled: Boolean,
        bypassApps: Boolean,
        selectedUids: List<String>,
        lanShare: Boolean,
    ): String {
        val allowMode = perAppEnabled && !bypassApps
        val bypassSelected = perAppEnabled && bypassApps && selectedUids.isNotEmpty()
        return buildString {
            appendLine("$cmd -t mangle -N $CHAIN 2>/dev/null || true")
            appendLine("$cmd -t mangle -F $CHAIN")
            appendLine("$cmd -t mangle -A $CHAIN -m mark --mark $FWMARK -j RETURN")
            appendLine("$cmd -t mangle -A $CHAIN -m mark --mark $PROTECTED_VPN_MARK -j RETURN")
            appendLine("$cmd -t mangle -A $CHAIN -m owner --uid-owner $appUid -j RETURN")
            appendLine("$cmd -t mangle -A $CHAIN -o lo -j RETURN")
            systemNetworkBypassUids.forEach {
                appendLine("$cmd -t mangle -A $CHAIN -m owner --uid-owner $it -j RETURN")
            }
            if (bypassSelected) {
                selectedUids.forEach { appendLine("$cmd -t mangle -A $CHAIN -m owner --uid-owner $it -j RETURN") }
            }
            if (!lanShare) appendLine("$cmd -t mangle -A $CHAIN -m owner --uid-owner $DNS_TETHER_UID -j RETURN")
            appendLine("$cmd -t mangle -A $CHAIN -p udp --dport 53 -j MARK --set-xmark $MARK_SPEC")
            appendLine("$cmd -t mangle -A $CHAIN -p tcp --dport 53 -j MARK --set-xmark $MARK_SPEC")
            appendLine("$cmd -t mangle -A $CHAIN -m addrtype --dst-type LOCAL -j RETURN 2>/dev/null || true")
            val cidrs = if (isV6) bypassCidrsV6 else bypassCidrs
            cidrs.forEach { appendLine("$cmd -t mangle -A $CHAIN -d $it -j RETURN") }
            if (isV6) {
                appendLine("for ip6 in \$(ip -6 addr show scope global 2>/dev/null | awk '/inet6/{print \$2}' | cut -d/ -f1); do $cmd -t mangle -A $CHAIN -d \"\$ip6\" -j RETURN 2>/dev/null || true; done")
            } else {
                appendLine("for ip4 in \$(ip -4 addr show 2>/dev/null | awk '/inet /{print \$2}' | cut -d/ -f1); do $cmd -t mangle -A $CHAIN -d \"\$ip4\" -j RETURN 2>/dev/null || true; done")
            }
            if (allowMode) {
                selectedUids.forEach { appendLine("$cmd -t mangle -A $CHAIN -m owner --uid-owner $it -j MARK --set-xmark $MARK_SPEC") }
            } else {
                appendLine("$cmd -t mangle -A $CHAIN -j MARK --set-xmark $MARK_SPEC")
            }
            appendLine("while $cmd -t mangle -D OUTPUT -j $CHAIN 2>/dev/null; do :; done")
            appendLine("$cmd -t mangle -A OUTPUT -j $CHAIN")
        }
    }

    private fun buildDnsDnat(cmd: String, v6: Boolean): String {
        val dns = remoteDnsIps().firstOrNull { it.contains(":") == v6 }
            ?: if (v6) return "" else FALLBACK_LAN_DNS
        val lanCidrs = if (v6) bypassCidrsV6 else bypassCidrs
        return buildString {
            if (v6) appendLine("if $cmd -t nat -S OUTPUT >/dev/null 2>&1; then")
            appendLine("$cmd -t nat -N $DNS_OUT_CHAIN 2>/dev/null || true")
            appendLine("$cmd -t nat -F $DNS_OUT_CHAIN")
            lanCidrs.forEach {
                appendLine("$cmd -t nat -A $DNS_OUT_CHAIN -m mark --mark $MARK_SPEC -d $it -p udp --dport 53 -j DNAT --to-destination $dns")
                appendLine("$cmd -t nat -A $DNS_OUT_CHAIN -m mark --mark $MARK_SPEC -d $it -p tcp --dport 53 -j DNAT --to-destination $dns")
            }
            appendLine("while $cmd -t nat -D OUTPUT -j $DNS_OUT_CHAIN 2>/dev/null; do :; done")
            appendLine("$cmd -t nat -A OUTPUT -j $DNS_OUT_CHAIN")
            if (v6) appendLine("fi")
        }
    }

    private fun buildV6Blackhole(
        appUid: Int,
        perAppEnabled: Boolean,
        bypassApps: Boolean,
        selectedUids: List<String>,
    ): String {
        val allowMode = perAppEnabled && !bypassApps
        val bypassSelected = perAppEnabled && bypassApps && selectedUids.isNotEmpty()
        val reject = "-j REJECT --reject-with icmp6-adm-prohibited"
        return buildString {
            appendLine("\$IP6T -t filter -N $V6_CHAIN 2>/dev/null || true")
            appendLine("\$IP6T -t filter -F $V6_CHAIN")
            appendLine("\$IP6T -t filter -A $V6_CHAIN -m mark --mark $FWMARK -j RETURN")
            appendLine("\$IP6T -t filter -A $V6_CHAIN -m mark --mark $PROTECTED_VPN_MARK -j RETURN")
            appendLine("\$IP6T -t filter -A $V6_CHAIN -m owner --uid-owner $appUid -j RETURN")
            appendLine("\$IP6T -t filter -A $V6_CHAIN -o lo -j RETURN")
            systemNetworkBypassUids.forEach {
                appendLine("\$IP6T -t filter -A $V6_CHAIN -m owner --uid-owner $it -j RETURN")
            }
            appendLine("\$IP6T -t filter -A $V6_CHAIN -m owner --uid-owner $DNS_TETHER_UID -j RETURN")
            bypassCidrsV6.forEach { appendLine("\$IP6T -t filter -A $V6_CHAIN -d $it -j RETURN") }
            if (bypassSelected) {
                selectedUids.forEach { appendLine("\$IP6T -t filter -A $V6_CHAIN -m owner --uid-owner $it -j RETURN") }
            }
            if (allowMode) {
                selectedUids.forEach { appendLine("\$IP6T -t filter -A $V6_CHAIN -m owner --uid-owner $it $reject") }
            } else {
                appendLine("\$IP6T -t filter -A $V6_CHAIN $reject")
            }
            appendLine("while \$IP6T -t filter -D OUTPUT -j $V6_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IP6T -t filter -A OUTPUT -j $V6_CHAIN")
        }
    }

    private fun buildLanShareSetup(ipv6: Boolean, mtu: Int): String {
        val dns = remoteDnsIps().firstOrNull { !it.contains(":") } ?: FALLBACK_LAN_DNS
        val lanCidrs = listOf("10.0.0.0/8", "172.16.0.0/12", "192.168.0.0/16")
        return buildString {
            appendLine("set +e")
            appendLine("echo 1 > /proc/sys/net/ipv4/ip_forward 2>/dev/null || true")
            appendLine("\$IPT -N $FWD_CHAIN 2>/dev/null || true")
            appendLine("\$IPT -F $FWD_CHAIN")
            appendLine("\$IPT -A $FWD_CHAIN -i $TUN -j ACCEPT")
            appendLine("\$IPT -A $FWD_CHAIN -o $TUN -j ACCEPT")
            appendLine("while \$IPT -D FORWARD -j $FWD_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IPT -I FORWARD -j $FWD_CHAIN")
            appendLine("\$IPT -t mangle -D FORWARD -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --set-mss 1350 2>/dev/null || true")
            appendLine("\$IPT -t mangle -A FORWARD -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --set-mss 1350")
            appendLine("\$IPT -t nat -N $DNS_CHAIN 2>/dev/null || true")
            appendLine("\$IPT -t nat -F $DNS_CHAIN")
            lanInterfaces.forEach { iface ->
                lanCidrs.forEach { cidr ->
                    appendLine("\$IPT -t nat -A $DNS_CHAIN -i $iface -d $cidr -p udp --dport 53 -j DNAT --to $dns")
                }
            }
            appendLine("while \$IPT -t nat -D PREROUTING -j $DNS_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IPT -t nat -A PREROUTING -j $DNS_CHAIN")
            appendLine("ip rule add iif lo goto 6000 pref 5000 2>/dev/null || true")
            appendLine("ip rule add iif $TUN lookup main suppress_prefixlength 0 pref 5010 2>/dev/null || true")
            appendLine("ip rule add iif $TUN goto 6000 pref 5020 2>/dev/null || true")
            appendLine("ip rule add to 10.0.0.0/8 lookup main pref 5025 2>/dev/null || true")
            appendLine("ip rule add to 172.16.0.0/12 lookup main pref 5026 2>/dev/null || true")
            appendLine("ip rule add to 192.168.0.0/16 lookup main pref 5027 2>/dev/null || true")
            appendLine("ip rule add from 10.0.0.0/8 lookup $TABLE pref 5030 2>/dev/null || true")
            appendLine("ip rule add from 172.16.0.0/12 lookup $TABLE pref 5040 2>/dev/null || true")
            appendLine("ip rule add from 192.168.0.0/16 lookup $TABLE pref 5050 2>/dev/null || true")
            appendLine("ip rule add nop pref 6000 2>/dev/null || true")

            appendLine("\$IP6T -N $V6_FWD_CHAIN 2>/dev/null || true")
            appendLine("\$IP6T -F $V6_FWD_CHAIN")
            appendLine("while \$IP6T -D FORWARD -j $V6_FWD_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IP6T -I FORWARD -j $V6_FWD_CHAIN")
            if (ipv6) {
                appendLine("\$IP6T -A $V6_FWD_CHAIN -i $TUN -j ACCEPT")
                appendLine("\$IP6T -A $V6_FWD_CHAIN -o $TUN -j ACCEPT")
                appendLine("\$IP6T -t mangle -N $V6_PRE_CHAIN 2>/dev/null || true")
                appendLine("\$IP6T -t mangle -F $V6_PRE_CHAIN")
                lanInterfaces.forEach { iface ->
                    appendLine("\$IP6T -t mangle -A $V6_PRE_CHAIN -i $iface -p udp --dport 53 -j MARK --set-xmark $MARK_SPEC")
                    appendLine("\$IP6T -t mangle -A $V6_PRE_CHAIN -i $iface -p tcp --dport 53 -j MARK --set-xmark $MARK_SPEC")
                    bypassCidrsV6.forEach { cidr ->
                        appendLine("\$IP6T -t mangle -A $V6_PRE_CHAIN -i $iface -d $cidr -j RETURN")
                    }
                    appendLine("\$IP6T -t mangle -A $V6_PRE_CHAIN -i $iface -j MARK --set-xmark $MARK_SPEC")
                }
                appendLine("while \$IP6T -t mangle -D PREROUTING -j $V6_PRE_CHAIN 2>/dev/null; do :; done")
                appendLine("\$IP6T -t mangle -A PREROUTING -j $V6_PRE_CHAIN")
                appendLine("\$IP6T -A $V6_FWD_CHAIN -j REJECT --reject-with icmp6-no-route")
            } else {
                appendLine("\$IP6T -A $V6_FWD_CHAIN -j REJECT --reject-with icmp6-no-route")
            }
        }
    }

    private fun buildTeardown(context: Context): String {
        val runDir = File(context.filesDir, RootShell.ROOT_RUNTIME_DIR)
        val oomGuardPid = File(runDir, "oomguard.pid").absolutePath
        val corePid = Process.myPid()
        return buildString {
            append(iptInitPreamble())
            for (cmd in listOf("\$IPT", "\$IP6T")) {
                appendLine("while $cmd -t mangle -D OUTPUT -j $CHAIN 2>/dev/null; do :; done")
                appendLine("$cmd -t mangle -F $CHAIN 2>/dev/null || true")
                appendLine("$cmd -t mangle -X $CHAIN 2>/dev/null || true")
                appendLine("while $cmd -t mangle -D POSTROUTING -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --clamp-mss-to-pmtu 2>/dev/null; do :; done")
            }
            appendLine("while \$IP6T -t filter -D OUTPUT -j $V6_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IP6T -t filter -F $V6_CHAIN 2>/dev/null || true")
            appendLine("\$IP6T -t filter -X $V6_CHAIN 2>/dev/null || true")
            appendLine("if [ -f '$oomGuardPid' ]; then P=\$(cat '$oomGuardPid'); kill \"\$P\" 2>/dev/null || true; kill -9 \"\$P\" 2>/dev/null || true; fi")
            appendLine("rm -f '$oomGuardPid'")
            appendLine("while ip rule del fwmark $MARK_SPEC table $TABLE priority $PRIORITY 2>/dev/null; do :; done")
            appendLine("while ip -6 rule del fwmark $MARK_SPEC table $TABLE priority $PRIORITY 2>/dev/null; do :; done")
            appendLine("while ip rule del fwmark 1 table $TABLE priority $PRIORITY 2>/dev/null; do :; done")
            appendLine("while ip -6 rule del fwmark 1 table $TABLE priority $PRIORITY 2>/dev/null; do :; done")
            appendLine("ip route flush table $TABLE 2>/dev/null || true")
            appendLine("ip -6 route flush table $TABLE 2>/dev/null || true")
            appendLine("while \$IPT -D FORWARD -j $FWD_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IPT -F $FWD_CHAIN 2>/dev/null || true")
            appendLine("\$IPT -X $FWD_CHAIN 2>/dev/null || true")
            appendLine("while \$IPT -t mangle -D FORWARD -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --set-mss 1350 2>/dev/null; do :; done")
            appendLine("while \$IPT -t nat -D PREROUTING -j $DNS_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IPT -t nat -F $DNS_CHAIN 2>/dev/null || true")
            appendLine("\$IPT -t nat -X $DNS_CHAIN 2>/dev/null || true")
            appendLine("while \$IPT -t nat -D OUTPUT -j $DNS_OUT_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IPT -t nat -F $DNS_OUT_CHAIN 2>/dev/null || true")
            appendLine("\$IPT -t nat -X $DNS_OUT_CHAIN 2>/dev/null || true")
            appendLine("while \$IP6T -t nat -D OUTPUT -j $DNS_OUT_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IP6T -t nat -F $DNS_OUT_CHAIN 2>/dev/null || true")
            appendLine("\$IP6T -t nat -X $DNS_OUT_CHAIN 2>/dev/null || true")
            appendLine("while \$IP6T -D FORWARD -j $V6_FWD_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IP6T -F $V6_FWD_CHAIN 2>/dev/null || true")
            appendLine("\$IP6T -X $V6_FWD_CHAIN 2>/dev/null || true")
            appendLine("while \$IP6T -t mangle -D PREROUTING -j $V6_PRE_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IP6T -t mangle -F $V6_PRE_CHAIN 2>/dev/null || true")
            appendLine("\$IP6T -t mangle -X $V6_PRE_CHAIN 2>/dev/null || true")
            for (pref in listOf(5000, 5010, 5020, 5025, 5026, 5027, 5030, 5040, 5050, 6000)) {
                appendLine("while ip rule del pref $pref 2>/dev/null; do :; done")
            }
            appendLine("ip link set dev $TUN down 2>/dev/null || true")
            appendLine("echo 0 > /proc/$corePid/oom_score_adj 2>/dev/null || true")
        }
    }
}
