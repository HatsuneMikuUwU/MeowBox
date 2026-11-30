package io.nekohasekai.sagernet.fmt.wireguard

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

open class WireGuardBean : AbstractBean() {
    @JvmField var localAddress: String = ""
    @JvmField var privateKey: String = ""
    @JvmField var peerPublicKey: String = ""
    @JvmField var peerPreSharedKey: String = ""
    @JvmField var mtu: Int = 0
    @JvmField var reserved: String = ""
    @JvmField var listenPort: Int = 0
    @JvmField var persistentKeepaliveInterval: Int = 0
    @JvmField var udpTimeout: String = ""
    @JvmField var udpMapping: String = ""
    @JvmField var udpFiltering: String = ""
    @JvmField var udpNatMax: Int = 0
    @JvmField var onDemand: Boolean = false

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (mtu == 0) mtu = 1420
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(4)
        super.serialize(output)
        output.writeString(localAddress)
        output.writeString(privateKey)
        output.writeString(peerPublicKey)
        output.writeString(peerPreSharedKey)
        output.writeInt(mtu)
        output.writeString(reserved)
        output.writeInt(listenPort)
        output.writeInt(persistentKeepaliveInterval)
        output.writeString(udpTimeout)
        output.writeString(udpMapping)
        output.writeString(udpFiltering)
        output.writeInt(udpNatMax)
        output.writeBoolean(onDemand)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        localAddress = input.readString() ?: ""
        privateKey = input.readString() ?: ""
        peerPublicKey = input.readString() ?: ""
        peerPreSharedKey = input.readString() ?: ""
        mtu = input.readInt()
        reserved = input.readString() ?: ""
        if (version >= 3) {
            listenPort = input.readInt()
            persistentKeepaliveInterval = input.readInt()
        }
        if (version >= 4) {
            udpTimeout = input.readString() ?: ""
            udpMapping = input.readString() ?: ""
            udpFiltering = input.readString() ?: ""
            udpNatMax = input.readInt()
            onDemand = input.readBoolean()
        }
    }

    override fun canTCPing(): Boolean {
        return false
    }


    override fun clone(): WireGuardBean {
        return KryoConverters.deserialize(WireGuardBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<WireGuardBean> = object : CREATOR<WireGuardBean>() {
            override fun newInstance(): WireGuardBean = WireGuardBean()
            override fun newArray(size: Int): Array<WireGuardBean?> = arrayOfNulls(size)
        }
    }
}
