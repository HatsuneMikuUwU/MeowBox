package io.nekohasekai.sagernet.fmt.tailscale

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class TailscaleBean : AbstractBean() {
    @JvmField var stateDirectory: String = ""
    @JvmField var authKey: String = ""
    @JvmField var controlURL: String = ""
    @JvmField var ephemeral: Boolean = false
    @JvmField var hostname: String = ""
    @JvmField var acceptRoutes: Boolean = false
    @JvmField var exitNode: String = ""
    @JvmField var exitNodeAllowLANAccess: Boolean = false
    @JvmField var advertiseRoutes: String = ""
    @JvmField var advertiseExitNode: Boolean = false
    @JvmField var advertiseTags: String = ""
    @JvmField var listenPort: Int = 0
    @JvmField var taildropDirectory: String = ""
    @JvmField var sshServer: Boolean = false
    @JvmField var relayServerPort: Int = 0
    @JvmField var relayServerStaticEndpoints: String = ""
    @JvmField var onDemand: Boolean = false

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (serverAddress == null || serverAddress.isEmpty()) serverAddress = "tailscale"
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(2)
        super.serialize(output)
        output.writeString(stateDirectory)
        output.writeString(authKey)
        output.writeString(controlURL)
        output.writeBoolean(ephemeral)
        output.writeString(hostname)
        output.writeBoolean(acceptRoutes)
        output.writeString(exitNode)
        output.writeBoolean(exitNodeAllowLANAccess)
        output.writeString(advertiseRoutes)
        output.writeBoolean(advertiseExitNode)
        output.writeString(advertiseTags)
        output.writeInt(listenPort)
        output.writeString(taildropDirectory)
        output.writeBoolean(sshServer)
        output.writeInt(relayServerPort)
        output.writeString(relayServerStaticEndpoints)
        output.writeBoolean(onDemand)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        stateDirectory = input.readString() ?: ""
        authKey = input.readString() ?: ""
        controlURL = input.readString() ?: ""
        ephemeral = input.readBoolean()
        hostname = input.readString() ?: ""
        acceptRoutes = input.readBoolean()
        exitNode = input.readString() ?: ""
        exitNodeAllowLANAccess = input.readBoolean()
        advertiseRoutes = input.readString() ?: ""
        advertiseExitNode = input.readBoolean()
        advertiseTags = input.readString() ?: ""
        listenPort = input.readInt()
        if (version >= 1) {
            taildropDirectory = input.readString() ?: ""
            sshServer = input.readBoolean()
        }
        if (version >= 2) {
            relayServerPort = input.readInt()
            relayServerStaticEndpoints = input.readString() ?: ""
            onDemand = input.readBoolean()
        }
    }

    override fun displayAddress(): String {
        if (!hostname.isEmpty()) return hostname
        if (!controlURL.isEmpty()) return controlURL
        return "Tailscale"
    }

    override fun canTCPing(): Boolean {
        return false
    }


    override fun clone(): TailscaleBean {
        return KryoConverters.deserialize(TailscaleBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<TailscaleBean> = object : CREATOR<TailscaleBean>() {
            override fun newInstance(): TailscaleBean = TailscaleBean()
            override fun newArray(size: Int): Array<TailscaleBean?> = arrayOfNulls(size)
        }
    }
}
