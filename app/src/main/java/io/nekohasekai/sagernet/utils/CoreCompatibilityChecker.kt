package io.nekohasekai.sagernet.utils

import android.content.Context
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.fmt.hysteria.HysteriaBean
import io.nekohasekai.sagernet.fmt.internal.ChainBean
import io.nekohasekai.sagernet.fmt.masque.MASQUEBean
import io.nekohasekai.sagernet.fmt.shadowsocks.ShadowsocksBean
import io.nekohasekai.sagernet.fmt.v2ray.StandardV2RayBean
import io.nekohasekai.sagernet.fmt.wireguard.WireGuardBean
import io.nekohasekai.sagernet.mihomo.MihomoConfigBuilder
import io.nekohasekai.sagernet.xray.XrayConfigBuilder

/**
 * Validates that the active core selected in Protocol Core Providers (`sing-box`, `Xray-core`,
 * or `Mihomo`) actually supports all features used by a profile—and that the required plugin
 * is installed—so incompatible features are never silently ignored or bypassed.
 */
object CoreCompatibilityChecker {

    data class CoreIssue(
        val title: String,
        val message: String,
        val needsPluginInstall: Boolean,
    )

    private enum class SelectedCore(val displayName: String) {
        SING_BOX("sing-box (Core)"),
        XRAY("Xray-core (Plugin)"),
        MIHOMO("Mihomo (Plugin)"),
    }

    fun check(context: Context, entity: ProxyEntity): CoreIssue? {
        val bean = runCatching { entity.requireBean() }.getOrNull() ?: return null
        if (bean is ChainBean) {
            val hops = SagerDatabase.proxyDao.getEntities(bean.proxies)
            val byId = hops.associateBy { it.id }
            for (hopId in bean.proxies) {
                val hop = byId[hopId] ?: continue
                checkSingle(context, hop)?.let { return it }
            }
            return null
        }
        return checkSingle(context, entity)
    }

    private fun checkSingle(context: Context, entity: ProxyEntity): CoreIssue? {
        val bean = runCatching { entity.requireBean() }.getOrNull() ?: return null
        val selectedCore = when {
            MihomoConfigBuilder.shouldUseMihomoPlugin(entity) -> SelectedCore.MIHOMO
            XrayConfigBuilder.shouldUseXrayPlugin(entity) -> SelectedCore.XRAY
            else -> SelectedCore.SING_BOX
        }

        // 1. Verify selected plugin is installed
        if (selectedCore == SelectedCore.XRAY && !XrayConfigBuilder.isXrayPluginInstalled()) {
            return CoreIssue(
                title = context.getString(R.string.core_compat_plugin_required_title),
                message = context.getString(
                    R.string.core_compat_plugin_not_installed_msg,
                    entity.displayName(),
                    SelectedCore.XRAY.displayName,
                ),
                needsPluginInstall = true,
            )
        }
        if (selectedCore == SelectedCore.MIHOMO && !MihomoConfigBuilder.isMihomoPluginInstalled()) {
            return CoreIssue(
                title = context.getString(R.string.core_compat_plugin_required_title),
                message = context.getString(
                    R.string.core_compat_plugin_not_installed_msg,
                    entity.displayName(),
                    SelectedCore.MIHOMO.displayName,
                ),
                needsPluginInstall = true,
            )
        }

        // 2. Check feature compatibility against the selected core
        val mismatch: Pair<String, List<SelectedCore>>? = when (selectedCore) {
            SelectedCore.SING_BOX -> checkSingBoxUnsupported(bean)
            SelectedCore.XRAY -> checkXrayUnsupported(bean)
            SelectedCore.MIHOMO -> checkMihomoUnsupported(bean)
        }

        if (mismatch != null) {
            val (featureName, supportedCores) = mismatch
            val supportedNames = supportedCores.joinToString(" / ") { it.displayName }
            val needsInstall = supportedCores.any { core ->
                (core == SelectedCore.XRAY && !XrayConfigBuilder.isXrayPluginInstalled()) ||
                    (core == SelectedCore.MIHOMO && !MihomoConfigBuilder.isMihomoPluginInstalled())
            }
            val msgRes = if (needsInstall) {
                R.string.core_compat_feature_unsupported_install_msg
            } else {
                R.string.core_compat_feature_unsupported_switch_msg
            }
            return CoreIssue(
                title = context.getString(R.string.core_compat_unsupported_title),
                message = context.getString(
                    msgRes,
                    entity.displayName(),
                    featureName,
                    selectedCore.displayName,
                    supportedNames,
                ),
                needsPluginInstall = needsInstall,
            )
        }

        return null
    }

    private fun checkSingBoxUnsupported(bean: Any): Pair<String, List<SelectedCore>>? = when (bean) {
        is StandardV2RayBean -> {
            val t = bean.type?.trim()?.lowercase().orEmpty()
            when {
                t == "xhttp" || t == "splithttp" -> {
                    val cores = if (bean.isVLESS) listOf(SelectedCore.XRAY, SelectedCore.MIHOMO) else listOf(SelectedCore.XRAY)
                    "XHTTP / SplitHTTP" to cores
                }

                t == "kcp" -> "mKCP" to listOf(SelectedCore.XRAY)

                t == "xdrive" -> "XDrive" to listOf(SelectedCore.XRAY)

                bean.isVLESS && !bean.vlessEncryption.isNullOrBlank() && bean.vlessEncryption != "none" ->
                    "VLESS Encryption" to listOf(SelectedCore.XRAY, SelectedCore.MIHOMO)

                !bean.finalMask.isNullOrBlank() -> "FinalMask" to listOf(SelectedCore.XRAY)

                else -> null
            }
        }

        is ShadowsocksBean -> {
            val t = bean.type?.trim()?.lowercase().orEmpty()
            when {
                t == "xhttp" || t == "splithttp" -> "XHTTP / SplitHTTP" to listOf(SelectedCore.XRAY)
                t == "kcp" -> "mKCP" to listOf(SelectedCore.XRAY)
                t == "xdrive" -> "XDrive" to listOf(SelectedCore.XRAY)
                !bean.finalMask.isNullOrBlank() -> "FinalMask" to listOf(SelectedCore.XRAY)
                else -> null
            }
        }

        is WireGuardBean -> if (!bean.finalMask.isNullOrBlank()) "FinalMask" to listOf(SelectedCore.XRAY) else null

        is MASQUEBean -> if (!bean.finalMask.isNullOrBlank()) "FinalMask" to listOf(SelectedCore.XRAY) else null

        is HysteriaBean -> if (bean.protocolVersion == 2) {
            when {
                !bean.finalMask.isNullOrBlank() -> "FinalMask" to listOf(SelectedCore.XRAY)

                bean.obfsType.equals("gecko", ignoreCase = true) ->
                    "Gecko Obfs" to listOf(SelectedCore.XRAY, SelectedCore.MIHOMO)

                else -> null
            }
        } else {
            null
        }

        else -> null
    }

    private fun checkXrayUnsupported(bean: Any): Pair<String, List<SelectedCore>>? {
        val t = when (bean) {
            is StandardV2RayBean -> bean.type?.trim()?.lowercase().orEmpty()
            is ShadowsocksBean -> bean.type?.trim()?.lowercase().orEmpty()
            else -> ""
        }
        return when (t) {
            "h2", "http" -> "HTTP / H2" to listOf(SelectedCore.SING_BOX, SelectedCore.MIHOMO)
            "h3", "quic" -> "QUIC / H3" to listOf(SelectedCore.SING_BOX)
            else -> null
        }
    }

    private fun checkMihomoUnsupported(bean: Any): Pair<String, List<SelectedCore>>? = when (bean) {
        is StandardV2RayBean -> {
            val t = bean.type?.trim()?.lowercase().orEmpty()
            when {
                t == "xdrive" -> "XDrive" to listOf(SelectedCore.XRAY)
                (t == "xhttp" || t == "splithttp") && !bean.isVLESS -> "XHTTP / SplitHTTP" to listOf(SelectedCore.XRAY)
                t == "kcp" -> "mKCP" to listOf(SelectedCore.XRAY)
                t == "h3" || t == "quic" -> "QUIC / H3" to listOf(SelectedCore.SING_BOX)
                !bean.finalMask.isNullOrBlank() -> "FinalMask" to listOf(SelectedCore.XRAY)
                else -> null
            }
        }

        is ShadowsocksBean -> {
            val t = bean.type?.trim()?.lowercase().orEmpty()
            when {
                t == "xhttp" || t == "splithttp" -> "XHTTP / SplitHTTP" to listOf(SelectedCore.XRAY)
                t == "kcp" -> "mKCP" to listOf(SelectedCore.XRAY)
                t == "xdrive" -> "XDrive" to listOf(SelectedCore.XRAY)
                !bean.finalMask.isNullOrBlank() -> "FinalMask" to listOf(SelectedCore.XRAY)
                else -> null
            }
        }

        is WireGuardBean -> if (!bean.finalMask.isNullOrBlank()) "FinalMask" to listOf(SelectedCore.XRAY) else null

        is MASQUEBean -> when {
            !bean.finalMask.isNullOrBlank() -> "FinalMask" to listOf(SelectedCore.XRAY)

            bean.warpPrivateKey.isNullOrBlank() || bean.warpPublicKey.isNullOrBlank() ->
                "MASQUE (non-WARP)" to listOf(SelectedCore.SING_BOX, SelectedCore.XRAY)

            else -> null
        }

        is HysteriaBean -> if (bean.protocolVersion == 2 && !bean.finalMask.isNullOrBlank()) {
            "FinalMask" to listOf(SelectedCore.XRAY)
        } else {
            null
        }

        else -> null
    }
}
