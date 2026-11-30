package io.nekohasekai.sagernet.fmt.hysteria

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters
import io.nekohasekai.sagernet.ktx.wrapIPV6Host
import kotlin.text.StringsKt

class HysteriaBean : AbstractBean() {
    @JvmField var protocolVersion: Int = 0

    // Use serverPorts instead of serverPort
    @JvmField var serverPorts: String = ""
    @JvmField var bbrProfile: String = ""
    @JvmField var disableSNI: Boolean = false
    @JvmField var clientCert: String = ""
    @JvmField var clientKey: String = ""
    @JvmField var certPublicKeySha256: String = ""
    @JvmField var certificateSha256: String = ""
    @JvmField var enableECH: Boolean = false
    @JvmField var echConfig: String = ""
    @JvmField var echQueryServerName: String = ""
    @JvmField var idleTimeout: String = ""
    @JvmField var keepAlivePeriod: String = ""
    @JvmField var initialPacketSize: Int = 0
    @JvmField var maxConcurrentStreams: Int = 0
    @JvmField var hopIntervalMax: String = ""
    @JvmField var disableChromeParrot: Boolean = false
    @JvmField var realmServerUrl: String = ""
    @JvmField var realmToken: String = ""
    @JvmField var realmId: String = ""
    @JvmField var realmStunServers: String = ""
    @JvmField var realmIpVersion: Int = 0

    // HY1 & 2

    @JvmField var authPayload: String = ""
    @JvmField var obfuscation: String = ""
    @JvmField var sni: String = ""
    @JvmField var caText: String = ""
    @JvmField var uploadMbps: Int = 0
    @JvmField var downloadMbps: Int = 0
    @JvmField var allowInsecure: Boolean = false
    @JvmField var streamReceiveWindow: Int = 0
    @JvmField var connectionReceiveWindow: Int = 0
    @JvmField var disableMtuDiscovery: Boolean = false
    @JvmField var hopInterval: Int = 0

    // HY1

    @JvmField var alpn: String = ""

    @JvmField var authPayloadType: Int = 0

    @JvmField var protocol: Int = 0

    override fun canMapping(): Boolean {
        return protocol != PROTOCOL_FAKETCP
    }

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (protocolVersion == 0) protocolVersion = 2

        if (authPayloadType == 0) authPayloadType = TYPE_NONE
        if (protocol == 0) protocol = PROTOCOL_UDP

        if (protocolVersion == 1) {
            if (uploadMbps == 0) uploadMbps = 10
            if (downloadMbps == 0) downloadMbps = 50
        } else {
        }

        if (hopInterval == 0) hopInterval = 10
        if (serverPorts.isEmpty()) serverPorts = "443"
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(10)
        super.serialize(output)

        output.writeInt(protocolVersion)

        output.writeInt(authPayloadType)
        output.writeString(authPayload)
        output.writeInt(protocol)
        output.writeString(obfuscation)
        output.writeString(sni)
        output.writeString(alpn)

        output.writeInt(uploadMbps)
        output.writeInt(downloadMbps)
        output.writeBoolean(allowInsecure)

        output.writeString(caText)
        output.writeInt(streamReceiveWindow)
        output.writeInt(connectionReceiveWindow)
        output.writeBoolean(disableMtuDiscovery)
        output.writeInt(hopInterval)
        output.writeString(serverPorts)
        // v8 (husi-dev parity)
        output.writeString(bbrProfile)
        output.writeBoolean(disableSNI)
        output.writeString(clientCert)
        output.writeString(clientKey)
        output.writeString(certPublicKeySha256)
        output.writeString(certificateSha256)
        output.writeBoolean(enableECH)
        output.writeString(echConfig)
        output.writeString(echQueryServerName)
        output.writeString(idleTimeout)
        output.writeString(keepAlivePeriod)
        output.writeInt(initialPacketSize)
        output.writeInt(maxConcurrentStreams)
        // v9 (husi-dev parity)
        output.writeString(hopIntervalMax)
        output.writeBoolean(disableChromeParrot)
        output.writeString(realmServerUrl)
        output.writeString(realmToken)
        output.writeString(realmId)
        output.writeString(realmStunServers)
        output.writeInt(realmIpVersion)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        if (version >= 7) {
            protocolVersion = input.readInt()
        } else {
            protocolVersion = 1
        }
        authPayloadType = input.readInt()
        authPayload = input.readString() ?: ""
        if (version >= 3) {
            protocol = input.readInt()
        }
        obfuscation = input.readString() ?: ""
        sni = input.readString() ?: ""
        if (version >= 2) {
            alpn = input.readString() ?: ""
        }
        uploadMbps = input.readInt()
        downloadMbps = input.readInt()
        allowInsecure = input.readBoolean()
        if (version >= 1) {
            caText = input.readString() ?: ""
            streamReceiveWindow = input.readInt()
            connectionReceiveWindow = input.readInt()
            if (version != 4) disableMtuDiscovery = input.readBoolean() // note: skip 4
        }
        if (version >= 5) {
            hopInterval = input.readInt()
        }
        if (version >= 6) {
            serverPorts = input.readString() ?: ""
        } else {
            // old update to new
            if (HysteriaFmtKt.isMultiPort(serverAddress)) {
                serverPorts = StringsKt.substringAfterLast(serverAddress, ":", serverAddress)
                serverAddress = StringsKt.substringBeforeLast(serverAddress, ":", serverAddress)
            } else {
                serverPorts = serverPort.toString()
            }
        }
        if (version >= 8) {
            bbrProfile = input.readString() ?: ""
            disableSNI = input.readBoolean()
            clientCert = input.readString() ?: ""
            clientKey = input.readString() ?: ""
            certPublicKeySha256 = input.readString() ?: ""
            certificateSha256 = input.readString() ?: ""
            enableECH = input.readBoolean()
            echConfig = input.readString() ?: ""
            echQueryServerName = input.readString() ?: ""
            idleTimeout = input.readString() ?: ""
            keepAlivePeriod = input.readString() ?: ""
            initialPacketSize = input.readInt()
            maxConcurrentStreams = input.readInt()
        }
        if (version >= 9) {
            hopIntervalMax = input.readString() ?: ""
            disableChromeParrot = input.readBoolean()
        }
        if (version >= 10) {
            realmServerUrl = input.readString() ?: ""
            realmToken = input.readString() ?: ""
            realmId = input.readString() ?: ""
            realmStunServers = input.readString() ?: ""
            realmIpVersion = input.readInt()
        }
    }

    override fun displayAddress(): String {
        return serverAddress.wrapIPV6Host() + ":" + serverPorts
    }

    override fun canTCPing(): Boolean {
        return false
    }


    override fun clone(): HysteriaBean {
        return KryoConverters.deserialize(HysteriaBean(), KryoConverters.serialize(this))
    }

    companion object {
        const val TYPE_NONE: Int = 0
        const val TYPE_STRING: Int = 1
        const val TYPE_BASE64: Int = 2
        const val PROTOCOL_UDP: Int = 0
        const val PROTOCOL_FAKETCP: Int = 1
        const val PROTOCOL_WECHAT_VIDEO: Int = 2
        @JvmField
        val CREATOR: Parcelable.Creator<HysteriaBean> = object : CREATOR<HysteriaBean>() {
            override fun newInstance(): HysteriaBean = HysteriaBean()
            override fun newArray(size: Int): Array<HysteriaBean?> = arrayOfNulls(size)
        }
    }
}
