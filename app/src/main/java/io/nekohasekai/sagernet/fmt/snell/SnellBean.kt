package io.nekohasekai.sagernet.fmt.snell

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class SnellBean : AbstractBean() {
    @JvmField var psk: String = ""
    @JvmField var userKey: String = ""
    @JvmField var version: Int = 0      // 1-6
    @JvmField var obfsMode: String = ""      // "", "http", "tls"
    @JvmField var obfsHost: String = ""
    @JvmField var mode: String = ""          // v6: "", "default", "unshaped", "unsafe-raw"
    @JvmField var quicProxyMode: Boolean = false // v6: legacy v5 QUIC Proxy compatibility
    @JvmField var reuse: Boolean = false
    @JvmField var network: String = ""       // "tcp", "udp", "tcp,udp"

    override fun initializeDefaultValues() {
        if (serverPort == 0) serverPort = 443
        if (version == 0) version = 4
        if (mode == null || mode.isEmpty()) mode = "default"

        super.initializeDefaultValues()
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(4) // version
        super.serialize(output)
        output.writeString(psk)
        output.writeInt(version)
        output.writeString(obfsMode)
        output.writeString(obfsHost)
        output.writeBoolean(reuse)
        output.writeString(network)
        output.writeString(userKey)
        output.writeString(mode)
        output.writeBoolean(quicProxyMode)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        psk = input.readString() ?: ""
        this.version = input.readInt()
        obfsMode = input.readString() ?: ""
        obfsHost = input.readString() ?: ""
        reuse = input.readBoolean()
        if (version >= 2) {
            network = input.readString() ?: ""
        }
        if (version >= 3) {
            userKey = input.readString() ?: ""
            mode = input.readString() ?: ""
        }
        if (version >= 4) {
            quicProxyMode = input.readBoolean()
        }
    }


    override fun clone(): SnellBean {
        return KryoConverters.deserialize(SnellBean(), KryoConverters.serialize(this))
    }


    override fun displayName(): String {
        return name
    }


    override fun displayAddress(): String {
        return serverAddress
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<SnellBean> = object : CREATOR<SnellBean>() {
            override fun newInstance(): SnellBean = SnellBean()
            override fun newArray(size: Int): Array<SnellBean?> = arrayOfNulls(size)
        }
    }
}
