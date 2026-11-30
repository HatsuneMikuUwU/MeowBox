package io.nekohasekai.sagernet.fmt

import androidx.room.TypeConverter
import com.esotericsoftware.kryo.KryoException
import io.nekohasekai.sagernet.database.SubscriptionBean
import io.nekohasekai.sagernet.fmt.direct.DirectBean
import io.nekohasekai.sagernet.fmt.http.HttpBean
import io.nekohasekai.sagernet.fmt.hysteria.HysteriaBean
import io.nekohasekai.sagernet.fmt.internal.ChainBean
import io.nekohasekai.sagernet.fmt.internal.ProxySetBean
import io.nekohasekai.sagernet.fmt.juicity.JuicityBean
import io.nekohasekai.sagernet.fmt.masque.MASQUEBean
import io.nekohasekai.sagernet.fmt.masterdns.MasterDnsVPNBean
import io.nekohasekai.sagernet.fmt.mieru.MieruBean
import io.nekohasekai.sagernet.fmt.naive.NaiveBean
import io.nekohasekai.sagernet.fmt.openconnect.OpenConnectBean
import io.nekohasekai.sagernet.fmt.openvpn.OpenVPNBean
import io.nekohasekai.sagernet.fmt.plugin.CustomPluginBean
import io.nekohasekai.sagernet.fmt.shadowquic.ShadowQUICBean
import io.nekohasekai.sagernet.fmt.shadowsocks.ShadowsocksBean
import io.nekohasekai.sagernet.fmt.shadowsocksr.ShadowsocksRBean
import io.nekohasekai.sagernet.fmt.snell.SnellBean
import io.nekohasekai.sagernet.fmt.socks.SOCKSBean
import io.nekohasekai.sagernet.fmt.ssh.SSHBean
import io.nekohasekai.sagernet.fmt.tailscale.TailcatBean
import io.nekohasekai.sagernet.fmt.tailscale.TailscaleBean
import io.nekohasekai.sagernet.fmt.trojan.TrojanBean
import io.nekohasekai.sagernet.fmt.trojan_go.TrojanGoBean
import io.nekohasekai.sagernet.fmt.trusttunnel.TrustTunnelBean
import io.nekohasekai.sagernet.fmt.tuic.TuicBean
import io.nekohasekai.sagernet.fmt.v2ray.VMessBean
import io.nekohasekai.sagernet.fmt.wireguard.AmneziaWGBean
import io.nekohasekai.sagernet.fmt.wireguard.WireGuardBean
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ktx.byteBuffer
import moe.matsuri.nb4a.proxy.anytls.AnyTLSBean
import moe.matsuri.nb4a.proxy.byedpi.ByeDPIBean
import moe.matsuri.nb4a.proxy.config.ConfigBean
import moe.matsuri.nb4a.proxy.neko.NekoBean
import moe.matsuri.nb4a.proxy.shadowtls.ShadowTLSBean
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

object KryoConverters {

    private val NULL = ByteArray(0)

    @JvmStatic
    @TypeConverter
    fun serialize(bean: Serializable?): ByteArray {
        if (bean == null) return NULL
        val out = ByteArrayOutputStream()
        val buffer = out.byteBuffer()
        bean.serializeToBuffer(buffer)
        buffer.flush()
        buffer.close()
        return out.toByteArray()
    }

    @JvmStatic
    fun <T : Serializable> deserialize(bean: T, bytes: ByteArray?): T {
        if (bytes == null) return bean
        val input = ByteArrayInputStream(bytes)
        val buffer = input.byteBuffer()
        try {
            bean.deserializeFromBuffer(buffer)
        } catch (e: KryoException) {
            Logs.w(e)
        }
        bean.initializeDefaultValues()
        return bean
    }

    @JvmStatic @TypeConverter fun socksDeserialize(bytes: ByteArray?): SOCKSBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(SOCKSBean(), bytes)

    @JvmStatic @TypeConverter fun httpDeserialize(bytes: ByteArray?): HttpBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(HttpBean(), bytes)

    @JvmStatic @TypeConverter fun shadowsocksDeserialize(bytes: ByteArray?): ShadowsocksBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(ShadowsocksBean(), bytes)

    @JvmStatic @TypeConverter fun shadowsocksrDeserialize(bytes: ByteArray?): ShadowsocksRBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(ShadowsocksRBean(), bytes)

    @JvmStatic @TypeConverter fun configDeserialize(bytes: ByteArray?): ConfigBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(ConfigBean(), bytes)

    @JvmStatic @TypeConverter fun vmessDeserialize(bytes: ByteArray?): VMessBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(VMessBean(), bytes)

    @JvmStatic @TypeConverter fun trojanDeserialize(bytes: ByteArray?): TrojanBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(TrojanBean(), bytes)

    @JvmStatic @TypeConverter fun trojanGoDeserialize(bytes: ByteArray?): TrojanGoBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(TrojanGoBean(), bytes)

    @JvmStatic @TypeConverter fun mieruDeserialize(bytes: ByteArray?): MieruBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(MieruBean(), bytes)

    @JvmStatic @TypeConverter fun naiveDeserialize(bytes: ByteArray?): NaiveBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(NaiveBean(), bytes)

    @JvmStatic @TypeConverter fun hysteriaDeserialize(bytes: ByteArray?): HysteriaBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(HysteriaBean(), bytes)

    @JvmStatic @TypeConverter fun sshDeserialize(bytes: ByteArray?): SSHBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(SSHBean(), bytes)

    @JvmStatic @TypeConverter fun wireguardDeserialize(bytes: ByteArray?): WireGuardBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(WireGuardBean(), bytes)

    @JvmStatic @TypeConverter fun amneziaWGDeserialize(bytes: ByteArray?): AmneziaWGBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(AmneziaWGBean(), bytes)

    @JvmStatic @TypeConverter fun masterDnsVPNDeserialize(bytes: ByteArray?): MasterDnsVPNBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(MasterDnsVPNBean(), bytes)

    @JvmStatic @TypeConverter fun byeDPIDeserialize(bytes: ByteArray?): ByeDPIBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(ByeDPIBean(), bytes)

    @JvmStatic @TypeConverter fun tuicDeserialize(bytes: ByteArray?): TuicBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(TuicBean(), bytes)

    @JvmStatic @TypeConverter fun juicityDeserialize(bytes: ByteArray?): JuicityBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(JuicityBean(), bytes)

    @JvmStatic @TypeConverter fun shadowTLSDeserialize(bytes: ByteArray?): ShadowTLSBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(ShadowTLSBean(), bytes)

    @JvmStatic @TypeConverter fun anyTLSDeserialize(bytes: ByteArray?): AnyTLSBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(AnyTLSBean(), bytes)

    @JvmStatic @TypeConverter fun snellDeserialize(bytes: ByteArray?): SnellBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(SnellBean(), bytes)

    @JvmStatic @TypeConverter fun directDeserialize(bytes: ByteArray?): DirectBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(DirectBean(), bytes)

    @JvmStatic @TypeConverter fun tailscaleDeserialize(bytes: ByteArray?): TailscaleBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(TailscaleBean(), bytes)

    @JvmStatic @TypeConverter fun tailcatDeserialize(bytes: ByteArray?): TailcatBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(TailcatBean(), bytes)

    @JvmStatic @TypeConverter fun masqueDeserialize(bytes: ByteArray?): MASQUEBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(MASQUEBean(), bytes)

    @JvmStatic @TypeConverter fun openVPNDeserialize(bytes: ByteArray?): OpenVPNBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(OpenVPNBean(), bytes)

    @JvmStatic @TypeConverter fun openConnectDeserialize(bytes: ByteArray?): OpenConnectBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(OpenConnectBean(), bytes)

    @JvmStatic @TypeConverter fun chainDeserialize(bytes: ByteArray?): ChainBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(ChainBean(), bytes)

    @JvmStatic @TypeConverter fun proxySetDeserialize(bytes: ByteArray?): ProxySetBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(ProxySetBean(), bytes)

    @JvmStatic @TypeConverter fun trustTunnelDeserialize(bytes: ByteArray?): TrustTunnelBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(TrustTunnelBean(), bytes)

    @JvmStatic @TypeConverter fun shadowQUICDeserialize(bytes: ByteArray?): ShadowQUICBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(ShadowQUICBean(), bytes)

    @JvmStatic @TypeConverter fun customPluginDeserialize(bytes: ByteArray?): CustomPluginBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(CustomPluginBean(), bytes)

    @JvmStatic @TypeConverter fun nekoDeserialize(bytes: ByteArray?): NekoBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(NekoBean(), bytes)

    @JvmStatic @TypeConverter fun subscriptionDeserialize(bytes: ByteArray?): SubscriptionBean? =
        if (bytes == null || bytes.isEmpty()) null else deserialize(SubscriptionBean(), bytes)
}
