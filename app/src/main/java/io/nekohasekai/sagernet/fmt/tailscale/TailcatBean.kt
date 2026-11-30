package io.nekohasekai.sagernet.fmt.tailscale

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class TailcatBean : AbstractBean() {
    @JvmField var privateKey: String = ""
    @JvmField var serverPublicKey: String = ""
    @JvmField var serverDiscoKey: String = ""
    @JvmField var preSharedKey: String = ""
    @JvmField var derpMapURL: String = ""
    @JvmField var derpRegion: Int = 0
    @JvmField var derpServers: String = ""

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (serverAddress == null || serverAddress.isEmpty()) serverAddress = "tailcat"
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(0)
        super.serialize(output)
        output.writeString(privateKey)
        output.writeString(serverPublicKey)
        output.writeString(serverDiscoKey)
        output.writeString(preSharedKey)
        output.writeString(derpMapURL)
        output.writeInt(derpRegion)
        output.writeString(derpServers)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        privateKey = input.readString() ?: ""
        serverPublicKey = input.readString() ?: ""
        serverDiscoKey = input.readString() ?: ""
        preSharedKey = input.readString() ?: ""
        derpMapURL = input.readString() ?: ""
        derpRegion = input.readInt()
        derpServers = input.readString() ?: ""
    }

    override fun displayAddress(): String {
        if (!derpServers.isEmpty()) return derpServers.split("[\r\n,]")[0]
        if (derpRegion > 0) return "DERP #" + derpRegion
        return "Tailcat"
    }

    override fun canTCPing(): Boolean {
        return false
    }


    override fun clone(): TailcatBean {
        return KryoConverters.deserialize(TailcatBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<TailcatBean> = object : CREATOR<TailcatBean>() {
            override fun newInstance(): TailcatBean = TailcatBean()
            override fun newArray(size: Int): Array<TailcatBean?> = arrayOfNulls(size)
        }
    }
}
