package io.nekohasekai.sagernet.fmt.http

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.KryoConverters
import io.nekohasekai.sagernet.fmt.v2ray.StandardV2RayBean

class HttpBean : StandardV2RayBean() {
    @JvmField var username: String = ""
    @JvmField var password: String = ""
    @JvmField var httpVersion: Int = 0
    @JvmField var disableVersionFallback: Boolean = false

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(1)
        super.serialize(output)
        output.writeString(username)
        output.writeString(password)
        output.writeInt(httpVersion)
        output.writeBoolean(disableVersionFallback)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        username = input.readString() ?: ""
        password = input.readString() ?: ""
        if (version >= 1) {
            httpVersion = input.readInt()
            disableVersionFallback = input.readBoolean()
        }
    }


    override fun clone(): HttpBean {
        return KryoConverters.deserialize(HttpBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<HttpBean> = object : CREATOR<HttpBean>() {
            override fun newInstance(): HttpBean = HttpBean()
            override fun newArray(size: Int): Array<HttpBean?> = arrayOfNulls(size)
        }
    }
}
