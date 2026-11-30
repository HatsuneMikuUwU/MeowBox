package io.nekohasekai.sagernet.fmt.socks

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class SOCKSBean : AbstractBean() {
    @JvmField var protocol: Int = 0

    @JvmField var sUoT: Boolean = false

    fun protocolVersion(): Int {
        when (protocol) {
            0, 1 -> return 4
            else -> return 5
        }
    }

    fun protocolName(): String {
        when (protocol) {
            0 -> return "SOCKS4"
            1 -> return "SOCKS4A"
            else -> return "SOCKS5"
        }
    }

    fun protocolVersionName(): String {
        when (protocol) {
            0 -> return "4"
            1 -> return "4a"
            else -> return "5"
        }
    }

    @JvmField var username: String = ""
    @JvmField var password: String = ""

    override fun network(): String {
        if (protocol < PROTOCOL_SOCKS5) return "tcp"
        return super.network()
    }

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()

        if (protocol == 0) protocol = PROTOCOL_SOCKS5
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(2)
        super.serialize(output)
        output.writeInt(protocol)
        output.writeString(username)
        output.writeString(password)
        output.writeBoolean(sUoT)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        if (version >= 1) {
            protocol = input.readInt()
        }
        username = input.readString() ?: ""
        password = input.readString() ?: ""
        if (version >= 2) {
            sUoT = input.readBoolean()
        }
    }


    override fun clone(): SOCKSBean {
        return KryoConverters.deserialize(SOCKSBean(), KryoConverters.serialize(this))
    }

    companion object {
        const val PROTOCOL_SOCKS4: Int = 0
        const val PROTOCOL_SOCKS4A: Int = 1
        const val PROTOCOL_SOCKS5: Int = 2
        @JvmField
        val CREATOR: Parcelable.Creator<SOCKSBean> = object : CREATOR<SOCKSBean>() {
            override fun newInstance(): SOCKSBean = SOCKSBean()
            override fun newArray(size: Int): Array<SOCKSBean?> = arrayOfNulls(size)
        }
    }
}
