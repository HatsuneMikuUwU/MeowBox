package io.nekohasekai.sagernet.fmt.shadowsocks

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

open class ShadowsocksBean : AbstractBean() {
    @JvmField var method: String = ""
    @JvmField var password: String = ""
    @JvmField var plugin: String = ""

    @JvmField var sUoT: Boolean = false

    @JvmField var enableMux: Boolean = false
    @JvmField var muxPadding: Boolean = false
    @JvmField var muxType: Int = 0
    @JvmField var muxConcurrency: Int = 0  // max_streams
    @JvmField var muxMode: Int = 0         // 0: max_streams, 1: connections
    @JvmField var muxMaxConnections: Int = 0
    @JvmField var muxMinStreams: Int = 0
    @JvmField var muxBrutal: Boolean = false
    @JvmField var muxBrutalUpMbps: Int = 0
    @JvmField var muxBrutalDownMbps: Int = 0

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()

        if (method.isBlank()) method = "aes-256-gcm"

        if (muxConcurrency == 0) muxConcurrency = 8
        if (muxMaxConnections == 0) muxMaxConnections = 4
        if (muxMinStreams == 0) muxMinStreams = 4
        if (muxBrutalUpMbps == 0) muxBrutalUpMbps = 100
        if (muxBrutalDownMbps == 0) muxBrutalDownMbps = 100
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(5)
        super.serialize(output)
        output.writeString(method)
        output.writeString(password)
        output.writeString(plugin)
        output.writeBoolean(sUoT)
        // v3
        output.writeBoolean(enableMux)
        output.writeBoolean(muxPadding)
        output.writeInt(muxType)
        output.writeInt(muxConcurrency)
        // v4
        output.writeInt(muxMode)
        output.writeInt(muxMaxConnections)
        output.writeInt(muxMinStreams)
        // v5
        output.writeBoolean(muxBrutal)
        output.writeInt(muxBrutalUpMbps)
        output.writeInt(muxBrutalDownMbps)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        method = input.readString() ?: ""
        password = input.readString() ?: ""
        plugin = input.readString() ?: ""
        sUoT = input.readBoolean()

        if (version >= 3) {
            enableMux = input.readBoolean()
            muxPadding = input.readBoolean()
            muxType = input.readInt()
            muxConcurrency = input.readInt()
        }
        // v4
        if (version >= 4) {
            muxMode = input.readInt()
            muxMaxConnections = input.readInt()
            muxMinStreams = input.readInt()
        }
        // v5
        if (version >= 5) {
            muxBrutal = input.readBoolean()
            muxBrutalUpMbps = input.readInt()
            muxBrutalDownMbps = input.readInt()
        }
    }


    override fun clone(): ShadowsocksBean {
        return KryoConverters.deserialize(ShadowsocksBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<ShadowsocksBean> = object : CREATOR<ShadowsocksBean>() {
            override fun newInstance(): ShadowsocksBean = ShadowsocksBean()
            override fun newArray(size: Int): Array<ShadowsocksBean?> = arrayOfNulls(size)
        }
    }
}
