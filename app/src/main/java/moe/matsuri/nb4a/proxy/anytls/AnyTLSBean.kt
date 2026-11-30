package moe.matsuri.nb4a.proxy.anytls

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class AnyTLSBean : AbstractBean() {
    @JvmField var password: String = ""
    @JvmField var sni: String = ""
    @JvmField var alpn: String = ""
    @JvmField var certificates: String = ""
    @JvmField var utlsFingerprint: String = ""
    @JvmField var allowInsecure: Boolean = false
    // In sing-box, this seemed can be used with REALITY.
    // But even mihomo appended many options, it still not provide REALITY.
    // https://github.com/anytls/anytls-go/blob/4636d90462fa21a510420512d7706a9acf69c7b9/docs/faq.md?plain=1#L25-L37

    @JvmField var echConfig: String = ""
    @JvmField var realityPubKey: String = ""
    @JvmField var realityShortId: String = ""
    @JvmField var idleSessionCheckInterval: String = ""
    @JvmField var idleSessionTimeout: String = ""
    @JvmField var minIdleSession: Int = 0
    @JvmField var disableSNI: Boolean = false
    @JvmField var clientCert: String = ""
    @JvmField var clientKey: String = ""
    @JvmField var certPublicKeySha256: String = ""
    @JvmField var certificateSha256: String = ""
    @JvmField var echQueryServerName: String = ""
    @JvmField var tlsFragment: Boolean = false
    @JvmField var tlsFragmentFallbackDelay: String = ""
    @JvmField var tlsRecordFragment: Boolean = false
    @JvmField var tlsSpoof: String = ""
    @JvmField var tlsSpoofMethod: String = ""
    @JvmField var clientMetadata: String = ""

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(3)
        super.serialize(output)
        output.writeString(password)
        output.writeString(sni)
        output.writeString(alpn)
        output.writeString(certificates)
        output.writeString(utlsFingerprint)
        output.writeBoolean(allowInsecure)
        output.writeString(echConfig)
        output.writeString(realityPubKey)
        output.writeString(realityShortId)
        // v2 (husi-dev parity)
        output.writeString(idleSessionCheckInterval)
        output.writeString(idleSessionTimeout)
        output.writeInt(minIdleSession)
        output.writeBoolean(disableSNI)
        output.writeString(clientCert)
        output.writeString(clientKey)
        output.writeString(certPublicKeySha256)
        output.writeString(certificateSha256)
        output.writeString(echQueryServerName)
        output.writeBoolean(tlsFragment)
        output.writeString(tlsFragmentFallbackDelay)
        output.writeBoolean(tlsRecordFragment)
        output.writeString(tlsSpoof)
        output.writeString(tlsSpoofMethod)
        // v3
        output.writeString(clientMetadata)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        password = input.readString() ?: ""
        sni = input.readString() ?: ""
        alpn = input.readString() ?: ""
        certificates = input.readString() ?: ""
        utlsFingerprint = input.readString() ?: ""
        allowInsecure = input.readBoolean()
        echConfig = input.readString() ?: ""
        if (version >= 1) {
            realityPubKey = input.readString() ?: ""
            realityShortId = input.readString() ?: ""
        } else {
            realityPubKey = ""
            realityShortId = ""
        }
        if (version >= 2) {
            idleSessionCheckInterval = input.readString() ?: ""
            idleSessionTimeout = input.readString() ?: ""
            minIdleSession = input.readInt()
            disableSNI = input.readBoolean()
            clientCert = input.readString() ?: ""
            clientKey = input.readString() ?: ""
            certPublicKeySha256 = input.readString() ?: ""
            certificateSha256 = input.readString() ?: ""
            echQueryServerName = input.readString() ?: ""
            tlsFragment = input.readBoolean()
            tlsFragmentFallbackDelay = input.readString() ?: ""
            tlsRecordFragment = input.readBoolean()
            tlsSpoof = input.readString() ?: ""
            tlsSpoofMethod = input.readString() ?: ""
        }
        if (version >= 3) {
            clientMetadata = input.readString() ?: ""
        }
    }


    override fun clone(): AnyTLSBean {
        return KryoConverters.deserialize(AnyTLSBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<AnyTLSBean> = object : CREATOR<AnyTLSBean>() {
            override fun newInstance(): AnyTLSBean = AnyTLSBean()
            override fun newArray(size: Int): Array<AnyTLSBean?> = arrayOfNulls(size)
        }
    }
}
