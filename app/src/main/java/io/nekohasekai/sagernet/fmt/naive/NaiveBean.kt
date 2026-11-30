package io.nekohasekai.sagernet.fmt.naive

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class NaiveBean : AbstractBean() {
    /**
     * Available proto: https, quic.
     */
    @JvmField var proto: String = ""
    @JvmField var username: String = ""
    @JvmField var password: String = ""
    @JvmField var extraHeaders: String = ""
    @JvmField var sni: String = ""
    @JvmField var certificates: String = ""
    @JvmField var insecureConcurrency: Int = 0

    // sing-box socks
    @JvmField var sUoT: Boolean = false
    @JvmField var noPostQuantum: Boolean = false
    @JvmField var idleTimeout: Int = 0
    @JvmField var tunnelTimeout: Int = 0

    override fun initializeDefaultValues() {
        if (serverPort == 0) serverPort = 443
        super.initializeDefaultValues()
        if (proto.isEmpty()) proto = "https"
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(4)
        super.serialize(output)
        output.writeString(proto)
        output.writeString(username)
        output.writeString(password)
        // note: sequence is different from SagerNet,,,
        output.writeString(extraHeaders)
        output.writeString(certificates)
        output.writeString(sni)
        output.writeInt(insecureConcurrency)
        output.writeBoolean(sUoT)
        output.writeBoolean(noPostQuantum)
        output.writeInt(idleTimeout)
        output.writeInt(tunnelTimeout)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        proto = input.readString() ?: ""
        username = input.readString() ?: ""
        password = input.readString() ?: ""
        extraHeaders = input.readString() ?: ""
        if (version >= 2) {
            certificates = input.readString() ?: ""
            sni = input.readString() ?: ""
        }
        if (version >= 1) {
            insecureConcurrency = input.readInt()
        }
        if (version >= 3) {
            sUoT = input.readBoolean()
        }
        if (version >= 4) {
            noPostQuantum = input.readBoolean()
            idleTimeout = input.readInt()
            tunnelTimeout = input.readInt()
        }
    }


    override fun clone(): NaiveBean {
        return KryoConverters.deserialize(NaiveBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<NaiveBean> = object : CREATOR<NaiveBean>() {
            override fun newInstance(): NaiveBean = NaiveBean()
            override fun newArray(size: Int): Array<NaiveBean?> = arrayOfNulls(size)
        }
    }
}
