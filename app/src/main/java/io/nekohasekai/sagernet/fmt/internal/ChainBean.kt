package io.nekohasekai.sagernet.fmt.internal

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.KryoConverters

class ChainBean : InternalBean() {
    @JvmField var proxies: List<Long> = emptyList()

    override fun displayName(): String {
        if (name.isNotBlank()) {
            return name
        } else {
            return "Chain " + Math.abs(hashCode())
        }
    }

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()

        if (proxies == null) {
            proxies = ArrayList()
        }
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(1)
        output.writeInt(proxies.size)
        for (proxy in proxies) {
            output.writeLong(proxy)
        }
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        if (version < 1) {
            input.readString()
            input.readInt()
        }
        val length = input.readInt()
        val list = ArrayList<Long>(length)
        for (i in 0 until length) {
            list.add(input.readLong())
        }
        proxies = list
    }


    override fun clone(): ChainBean {
        return KryoConverters.deserialize(ChainBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<ChainBean> = object : CREATOR<ChainBean>() {
            override fun newInstance(): ChainBean = ChainBean()
            override fun newArray(size: Int): Array<ChainBean?> = arrayOfNulls(size)
        }
    }
}
