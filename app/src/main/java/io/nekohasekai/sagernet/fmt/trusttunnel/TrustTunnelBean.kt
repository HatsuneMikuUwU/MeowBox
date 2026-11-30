package io.nekohasekai.sagernet.fmt.trusttunnel

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class TrustTunnelBean : AbstractBean() {
    @JvmField var username: String = ""
    @JvmField var password: String = ""
    @JvmField var healthCheck: Boolean = false

    @JvmField var quic: Boolean = false
    @JvmField var quicCongestionControl: String = ""

    @JvmField var serverName: String = ""
    @JvmField var alpn: String = ""
    @JvmField var certificates: String = ""
    @JvmField var certificateSha256: String = ""
    @JvmField var certPublicKeySha256: String = ""
    @JvmField var utlsFingerprint: String = ""
    @JvmField var allowInsecure: Boolean = false
    @JvmField var tlsFragment: Boolean = false
    @JvmField var tlsFragmentFallbackDelay: String = ""
    @JvmField var tlsRecordFragment: Boolean = false
    @JvmField var ech: Boolean = false
    @JvmField var echConfig: String = ""
    @JvmField var echQueryServerName: String = ""
    @JvmField var clientCert: String = ""
    @JvmField var clientKey: String = ""
    @JvmField var tlsSpoof: String = ""
    @JvmField var tlsSpoofMethod: String = ""

    override fun initializeDefaultValues() {
        if (serverPort == null || serverPort == 0) serverPort = 443
        super.initializeDefaultValues()
        if (quicCongestionControl.isEmpty()) quicCongestionControl = "bbr"
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(0)
        super.serialize(output)
        output.writeString(username)
        output.writeString(password)
        output.writeBoolean(healthCheck)
        output.writeBoolean(quic)
        output.writeString(quicCongestionControl)
        output.writeString(serverName)
        output.writeString(alpn)
        output.writeString(certificates)
        output.writeString(certificateSha256)
        output.writeString(certPublicKeySha256)
        output.writeString(utlsFingerprint)
        output.writeBoolean(allowInsecure)
        output.writeBoolean(tlsFragment)
        output.writeString(tlsFragmentFallbackDelay)
        output.writeBoolean(tlsRecordFragment)
        output.writeBoolean(ech)
        output.writeString(echConfig)
        output.writeString(echQueryServerName)
        output.writeString(clientCert)
        output.writeString(clientKey)
        output.writeString(tlsSpoof)
        output.writeString(tlsSpoofMethod)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        username = input.readString() ?: ""
        password = input.readString() ?: ""
        healthCheck = input.readBoolean()
        quic = input.readBoolean()
        quicCongestionControl = input.readString() ?: ""
        serverName = input.readString() ?: ""
        alpn = input.readString() ?: ""
        certificates = input.readString() ?: ""
        certificateSha256 = input.readString() ?: ""
        certPublicKeySha256 = input.readString() ?: ""
        utlsFingerprint = input.readString() ?: ""
        allowInsecure = input.readBoolean()
        tlsFragment = input.readBoolean()
        tlsFragmentFallbackDelay = input.readString() ?: ""
        tlsRecordFragment = input.readBoolean()
        ech = input.readBoolean()
        echConfig = input.readString() ?: ""
        echQueryServerName = input.readString() ?: ""
        clientCert = input.readString() ?: ""
        clientKey = input.readString() ?: ""
        tlsSpoof = input.readString() ?: ""
        tlsSpoofMethod = input.readString() ?: ""
    }

    override fun applyFeatureSettings(other: AbstractBean) {
        if (other !is TrustTunnelBean) return
        TrustTunnelBean bean = (other as TrustTunnelBean)
        bean.allowInsecure = allowInsecure
        bean.utlsFingerprint = utlsFingerprint
        bean.ech = ech
        bean.echConfig = echConfig
        bean.tlsFragment = tlsFragment
        bean.tlsFragmentFallbackDelay = tlsFragmentFallbackDelay
        bean.tlsRecordFragment = tlsRecordFragment
        bean.healthCheck = healthCheck
        bean.quicCongestionControl = quicCongestionControl
    }


    override fun clone(): TrustTunnelBean {
        return KryoConverters.deserialize(TrustTunnelBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<TrustTunnelBean> = object : CREATOR<TrustTunnelBean>() {
            override fun newInstance(): TrustTunnelBean = TrustTunnelBean()
            override fun newArray(size: Int): Array<TrustTunnelBean?> = arrayOfNulls(size)
        }
    }
}
