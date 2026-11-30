package io.nekohasekai.sagernet.fmt.shadowquic

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class ShadowQUICBean : AbstractBean() {
    @JvmField var subProtocol: Int = 0
    @JvmField var username: String = ""
    @JvmField var password: String = ""
    @JvmField var sni: String = ""
    @JvmField var alpn: String = ""
    @JvmField var initialMTU: Int = 0
    @JvmField var minimumMTU: Int = 0
    @JvmField var congestionControl: String = ""
    @JvmField var zeroRTT: Boolean = false
    @JvmField var udpOverStream: Boolean = false
    @JvmField var gso: Boolean = false
    @JvmField var keepAliveInterval: Int = 0
    @JvmField var mtuDiscovery: Boolean = false
    @JvmField var blackholeDetection: Boolean = false
    @JvmField var hopInterval: String = ""
    @JvmField var hopIntervalJitter: String = ""

    // SunnyQUIC
    @JvmField var extraPaths: String = ""
    @JvmField var maxPaths: Int = 0
    @JvmField var certificates: String = ""

    override fun initializeDefaultValues() {
        if (serverPort == null || serverPort == 0) serverPort = 443
        super.initializeDefaultValues()
        if (subProtocol == 0) subProtocol = SUB_PROTOCOL_SHADOW_QUIC
        if (alpn.isEmpty()) alpn = "h3"
        if (initialMTU == null || initialMTU == 0) initialMTU = 1300
        if (minimumMTU == null || minimumMTU == 0) minimumMTU = 1290
        if (congestionControl == null || congestionControl.isEmpty()) congestionControl = "bbr"
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(0)
        super.serialize(output)
        output.writeInt(subProtocol)
        output.writeString(username)
        output.writeString(password)
        output.writeString(sni)
        output.writeString(alpn)
        output.writeInt(initialMTU)
        output.writeInt(minimumMTU)
        output.writeString(congestionControl)
        output.writeBoolean(zeroRTT)
        output.writeBoolean(udpOverStream)
        output.writeBoolean(gso)
        output.writeInt(keepAliveInterval)
        output.writeBoolean(mtuDiscovery)
        output.writeBoolean(blackholeDetection)
        output.writeString(hopInterval)
        output.writeString(hopIntervalJitter)
        output.writeString(extraPaths)
        output.writeInt(maxPaths)
        output.writeString(certificates)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        subProtocol = input.readInt()
        username = input.readString() ?: ""
        password = input.readString() ?: ""
        sni = input.readString() ?: ""
        alpn = input.readString() ?: ""
        initialMTU = input.readInt()
        minimumMTU = input.readInt()
        congestionControl = input.readString() ?: ""
        zeroRTT = input.readBoolean()
        udpOverStream = input.readBoolean()
        gso = input.readBoolean()
        keepAliveInterval = input.readInt()
        mtuDiscovery = input.readBoolean()
        blackholeDetection = input.readBoolean()
        hopInterval = input.readString() ?: ""
        hopIntervalJitter = input.readString() ?: ""
        extraPaths = input.readString() ?: ""
        maxPaths = input.readInt()
        certificates = input.readString() ?: ""
    }


    override fun clone(): ShadowQUICBean {
        return KryoConverters.deserialize(ShadowQUICBean(), KryoConverters.serialize(this))
    }

    companion object {
        const val SUB_PROTOCOL_SHADOW_QUIC: Int = 0
        const val SUB_PROTOCOL_SUNNY_QUIC: Int = 1
        const val CONGESTION_CONTROL_BRUTAL: String = "brutal"
        @JvmField
        val CREATOR: Parcelable.Creator<ShadowQUICBean> = object : CREATOR<ShadowQUICBean>() {
            override fun newInstance(): ShadowQUICBean = ShadowQUICBean()
            override fun newArray(size: Int): Array<ShadowQUICBean?> = arrayOfNulls(size)
        }
    }
}
