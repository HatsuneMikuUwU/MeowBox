package io.nekohasekai.sagernet.fmt.direct

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class DirectBean : AbstractBean() {
    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (serverAddress == null || serverAddress.isEmpty()) serverAddress = "direct"
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(0)
        super.serialize(output)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
    }

    override fun displayAddress(): String {
        return "direct"
    }

    override fun canTCPing(): Boolean {
        return false
    }


    override fun clone(): DirectBean {
        return KryoConverters.deserialize(DirectBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<DirectBean> = object : CREATOR<DirectBean>() {
            override fun newInstance(): DirectBean = DirectBean()
            override fun newArray(size: Int): Array<DirectBean?> = arrayOfNulls(size)
        }
    }
}
