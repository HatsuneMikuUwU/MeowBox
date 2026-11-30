package io.nekohasekai.sagernet.fmt.tuic

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class TuicBean : AbstractBean() {
    @JvmField var token: String = ""
    @JvmField var caText: String = ""
    @JvmField var udpRelayMode: String = ""
    @JvmField var congestionController: String = ""
    @JvmField var alpn: String = ""
    @JvmField var disableSNI: Boolean = false
    @JvmField var reduceRTT: Boolean = false
    @JvmField var mtu: Int = 0
    @JvmField var sni: String = ""

    // TUIC zep

    @JvmField var fastConnect: Boolean = false
    @JvmField var allowInsecure: Boolean = false

    // TUIC v5

    @JvmField var customJSON: String = ""
    @JvmField var protocolVersion: Int = 0
    @JvmField var uuid: String = ""
    @JvmField var clientCert: String = ""
    @JvmField var clientKey: String = ""
    @JvmField var certPublicKeySha256: String = ""
    @JvmField var certificateSha256: String = ""
    @JvmField var enableECH: Boolean = false
    @JvmField var echConfig: String = ""
    @JvmField var echQueryServerName: String = ""
    @JvmField var disablePathMtuDiscovery: Boolean = false
    @JvmField var idleTimeout: String = ""
    @JvmField var keepAlivePeriod: String = ""
    @JvmField var initialPacketSize: Int = 0
    @JvmField var maxConcurrentStreams: Int = 0
    @JvmField var streamReceiveWindow: Int = 0
    @JvmField var connectionReceiveWindow: Int = 0

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (udpRelayMode.isEmpty()) udpRelayMode = "native"
        if (congestionController.isEmpty()) congestionController = "cubic"
        if (mtu == 0) mtu = 1400
        if (protocolVersion == 0) protocolVersion = 5
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(3)
        super.serialize(output)
        output.writeString(token)
        output.writeString(caText)
        output.writeString(udpRelayMode)
        output.writeString(congestionController)
        output.writeString(alpn)
        output.writeBoolean(disableSNI)
        output.writeBoolean(reduceRTT)
        output.writeInt(mtu)
        output.writeString(sni)
        output.writeBoolean(fastConnect)
        output.writeBoolean(allowInsecure)
        output.writeString(customJSON)
        output.writeInt(protocolVersion)
        output.writeString(uuid)
        // v3 (husi-dev parity)
        output.writeString(clientCert)
        output.writeString(clientKey)
        output.writeString(certPublicKeySha256)
        output.writeString(certificateSha256)
        output.writeBoolean(enableECH)
        output.writeString(echConfig)
        output.writeString(echQueryServerName)
        output.writeBoolean(disablePathMtuDiscovery)
        output.writeString(idleTimeout)
        output.writeString(keepAlivePeriod)
        output.writeInt(initialPacketSize)
        output.writeInt(maxConcurrentStreams)
        output.writeInt(streamReceiveWindow)
        output.writeInt(connectionReceiveWindow)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        token = input.readString() ?: ""
        caText = input.readString() ?: ""
        udpRelayMode = input.readString() ?: ""
        congestionController = input.readString() ?: ""
        alpn = input.readString() ?: ""
        disableSNI = input.readBoolean()
        reduceRTT = input.readBoolean()
        mtu = input.readInt()
        sni = input.readString() ?: ""
        if (version >= 1) {
            fastConnect = input.readBoolean()
            allowInsecure = input.readBoolean()
        }
        if (version >= 2) {
            customJSON = input.readString() ?: ""
            protocolVersion = input.readInt()
            uuid = input.readString() ?: ""
        } else {
            protocolVersion = 4
        }
        if (version >= 3) {
            clientCert = input.readString() ?: ""
            clientKey = input.readString() ?: ""
            certPublicKeySha256 = input.readString() ?: ""
            certificateSha256 = input.readString() ?: ""
            enableECH = input.readBoolean()
            echConfig = input.readString() ?: ""
            echQueryServerName = input.readString() ?: ""
            disablePathMtuDiscovery = input.readBoolean()
            idleTimeout = input.readString() ?: ""
            keepAlivePeriod = input.readString() ?: ""
            initialPacketSize = input.readInt()
            maxConcurrentStreams = input.readInt()
            streamReceiveWindow = input.readInt()
            connectionReceiveWindow = input.readInt()
        }
    }

    override fun canTCPing(): Boolean {
        return false
    }


    override fun clone(): TuicBean {
        return KryoConverters.deserialize(TuicBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<TuicBean> = object : CREATOR<TuicBean>() {
            override fun newInstance(): TuicBean = TuicBean()
            override fun newArray(size: Int): Array<TuicBean?> = arrayOfNulls(size)
        }
    }
}
