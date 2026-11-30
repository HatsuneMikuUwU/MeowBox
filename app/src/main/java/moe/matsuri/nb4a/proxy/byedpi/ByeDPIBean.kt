package moe.matsuri.nb4a.proxy.byedpi

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class ByeDPIBean : AbstractBean() {
    @JvmField var cliStrategy: String = ""

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
    }

    override fun canICMPing(): Boolean {
        return false
    }

    override fun canTCPing(): Boolean {
        return false
    }

    override fun displayAddress(): String {
        return "byedpi"
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(0)
        super.serialize(output)
        output.writeString(cliStrategy)
    }

    override fun deserialize(input: ByteBufferInput) {
        input.readInt()
        super.deserialize(input)
        cliStrategy = input.readString() ?: ""
    }


    override fun clone(): ByeDPIBean {
        return KryoConverters.deserialize(ByeDPIBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<ByeDPIBean> = object : CREATOR<ByeDPIBean>() {
            override fun newInstance(): ByeDPIBean = ByeDPIBean()
            override fun newArray(size: Int): Array<ByeDPIBean?> = arrayOfNulls(size)
        }
    }
}
