package io.nekohasekai.sagernet.fmt.shadowsocksr

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class ShadowsocksRBean : AbstractBean() {
    @JvmField var method: String = ""
    @JvmField var password: String = ""
    @JvmField var protocol: String = ""
    @JvmField var protocolParam: String = ""
    @JvmField var obfs: String = ""
    @JvmField var obfsParam: String = ""

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()

        if (method.isBlank()) method = "none"
        if (protocol.isBlank()) protocol = "origin"
        if (obfs.isBlank()) obfs = "plain"
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(0)
        super.serialize(output)
        output.writeString(method)
        output.writeString(password)
        output.writeString(protocol)
        output.writeString(protocolParam)
        output.writeString(obfs)
        output.writeString(obfsParam)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        method = input.readString() ?: ""
        password = input.readString() ?: ""
        protocol = input.readString() ?: ""
        protocolParam = input.readString() ?: ""
        obfs = input.readString() ?: ""
        obfsParam = input.readString() ?: ""
    }


    override fun clone(): ShadowsocksRBean {
        return KryoConverters.deserialize(ShadowsocksRBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<ShadowsocksRBean> = object : CREATOR<ShadowsocksRBean>() {
            override fun newInstance(): ShadowsocksRBean = ShadowsocksRBean()
            override fun newArray(size: Int): Array<ShadowsocksRBean?> = arrayOfNulls(size)
        }
    }
}
