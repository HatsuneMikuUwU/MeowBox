package io.nekohasekai.sagernet.fmt.masque

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class MASQUEBean : AbstractBean() {
    @JvmField var username: String = ""
    @JvmField var password: String = ""
    @JvmField var path: String = ""
    @JvmField var httpVersion: Int = 0
    @JvmField var disableVersionFallback: Boolean = false
    @JvmField var mtu: Int = 0
    @JvmField var enableTLS: Boolean = true
    @JvmField var sni: String = ""
    @JvmField var allowInsecure: Boolean = false
    @JvmField var disableSNI: Boolean = false
    @JvmField var alpn: String = ""
    @JvmField var certificates: String = ""
    @JvmField var utlsFingerprint: String = ""
    @JvmField var echConfig: String = ""
    @JvmField var headers: String = ""
    @JvmField var certPublicKeySha256: String = ""
    @JvmField var clientCert: String = ""
    @JvmField var clientKey: String = ""
    @JvmField var enableECH: Boolean = false
    @JvmField var echQueryServerName: String = ""
    @JvmField var tlsFragment: Boolean = false
    @JvmField var tlsFragmentFallbackDelay: String = ""
    @JvmField var tlsRecordFragment: Boolean = false
    @JvmField var tlsSpoof: String = ""
    @JvmField var tlsSpoofMethod: String = ""
    @JvmField var udpMapping: String = ""
    @JvmField var udpFiltering: String = ""
    @JvmField var udpNatMax: Int = 0
    @JvmField var onDemand: Boolean = false

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (serverPort == null || serverPort == 0) serverPort = 443
        if (httpVersion == 0) httpVersion = 3
        if (mtu == null || mtu == 0) mtu = 1280
        // default handled in property initializer: enableTLS = true
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(2)
        super.serialize(output)
        output.writeString(username)
        output.writeString(password)
        output.writeString(path)
        output.writeInt(httpVersion)
        output.writeBoolean(disableVersionFallback)
        output.writeInt(mtu)
        output.writeBoolean(enableTLS)
        output.writeString(sni)
        output.writeBoolean(allowInsecure)
        output.writeBoolean(disableSNI)
        output.writeString(alpn)
        output.writeString(certificates)
        output.writeString(utlsFingerprint)
        output.writeString(echConfig)
        output.writeString(headers)
        output.writeString(certPublicKeySha256)
        output.writeString(clientCert)
        output.writeString(clientKey)
        output.writeBoolean(enableECH)
        output.writeString(echQueryServerName)
        output.writeBoolean(tlsFragment)
        output.writeString(tlsFragmentFallbackDelay)
        output.writeBoolean(tlsRecordFragment)
        output.writeString(tlsSpoof)
        output.writeString(tlsSpoofMethod)
        output.writeString(udpMapping)
        output.writeString(udpFiltering)
        output.writeInt(udpNatMax)
        output.writeBoolean(onDemand)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        username = input.readString() ?: ""
        password = input.readString() ?: ""
        path = input.readString() ?: ""
        httpVersion = input.readInt()
        disableVersionFallback = input.readBoolean()
        mtu = input.readInt()
        enableTLS = input.readBoolean()
        sni = input.readString() ?: ""
        allowInsecure = input.readBoolean()
        disableSNI = input.readBoolean()
        alpn = input.readString() ?: ""
        certificates = input.readString() ?: ""
        utlsFingerprint = input.readString() ?: ""
        echConfig = input.readString() ?: ""
        if (version >= 1) {
            headers = input.readString() ?: ""
            certPublicKeySha256 = input.readString() ?: ""
            clientCert = input.readString() ?: ""
            clientKey = input.readString() ?: ""
            enableECH = input.readBoolean()
            echQueryServerName = input.readString() ?: ""
            tlsFragment = input.readBoolean()
            tlsFragmentFallbackDelay = input.readString() ?: ""
            tlsRecordFragment = input.readBoolean()
            tlsSpoof = input.readString() ?: ""
            tlsSpoofMethod = input.readString() ?: ""
        }
        if (version >= 2) {
            udpMapping = input.readString() ?: ""
            udpFiltering = input.readString() ?: ""
            udpNatMax = input.readInt()
            onDemand = input.readBoolean()
        }
    }


    override fun clone(): MASQUEBean {
        return KryoConverters.deserialize(MASQUEBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<MASQUEBean> = object : CREATOR<MASQUEBean>() {
            override fun newInstance(): MASQUEBean = MASQUEBean()
            override fun newArray(size: Int): Array<MASQUEBean?> = arrayOfNulls(size)
        }
    }
}
