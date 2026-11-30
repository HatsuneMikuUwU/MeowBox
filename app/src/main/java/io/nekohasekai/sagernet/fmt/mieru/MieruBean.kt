package io.nekohasekai.sagernet.fmt.mieru

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class MieruBean : AbstractBean() {
    @JvmField var protocol: String = ""
    @JvmField var username: String = ""
    @JvmField var password: String = ""
    @JvmField var mtu: Int = 0
    @JvmField var trafficPattern: String = ""

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (protocol.isEmpty()) protocol = "TCP"
        if (mtu == 0) mtu = 1400
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(1)
        super.serialize(output)
        output.writeString(protocol)
        output.writeString(username)
        output.writeString(password)
        if (protocol.equals("UDP")) {
            output.writeInt(mtu)
        }
        output.writeString(trafficPattern)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        protocol = input.readString() ?: ""
        username = input.readString() ?: ""
        password = input.readString() ?: ""
        if (protocol.equals("UDP")) {
            mtu = input.readInt()
        }
        if (version >= 1) {
            trafficPattern = input.readString() ?: ""
        }
    }


    override fun clone(): MieruBean {
        return KryoConverters.deserialize(MieruBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<MieruBean> = object : CREATOR<MieruBean>() {
            override fun newInstance(): MieruBean = MieruBean()
            override fun newArray(size: Int): Array<MieruBean?> = arrayOfNulls(size)
        }
    }
}
