package moe.matsuri.nb4a.proxy.shadowtls

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.KryoConverters
import io.nekohasekai.sagernet.fmt.v2ray.StandardV2RayBean

class ShadowTLSBean : StandardV2RayBean() {
    @JvmField var version: Int = 0
    @JvmField var password: String = ""

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()

        security = "tls"
        if (version == 0) version = 3
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(0)
        super.serialize(output)
        output.writeInt(version)
        output.writeString(password)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version_ = input.readInt()
        super.deserialize(input)
        version = input.readInt()
        password = input.readString() ?: ""
    }


    override fun clone(): ShadowTLSBean {
        return KryoConverters.deserialize(ShadowTLSBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<ShadowTLSBean> = object : CREATOR<ShadowTLSBean>() {
            override fun newInstance(): ShadowTLSBean = ShadowTLSBean()
            override fun newArray(size: Int): Array<ShadowTLSBean?> = arrayOfNulls(size)
        }
    }
}
