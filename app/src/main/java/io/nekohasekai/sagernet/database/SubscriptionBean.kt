package io.nekohasekai.sagernet.database

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.Serializable

class SubscriptionBean : Serializable() {
    @JvmField var type: Int = 0
    @JvmField var link: String = ""
    @JvmField var token: String = ""
    @JvmField var forceResolve: Boolean = false
    @JvmField var deduplication: Boolean = false
    @JvmField var updateWhenConnectedOnly: Boolean = false
    @JvmField var customUserAgent: String = ""
    @JvmField var autoUpdate: Boolean = false
    @JvmField var autoUpdateDelay: Int = 0
    @JvmField var lastUpdated: Int = 0
    @JvmField var filterMode: Int = 0
    @JvmField var filterRegex: String = ""
    @JvmField var serverDnsResolver: String = ""
    @JvmField var hwidEnabled: Boolean = false
    @JvmField var spoofApp: Int = 0
    @JvmField var hwid: String = ""
    @JvmField var spoofDevice: Boolean = false
    @JvmField var devicePresetId: String = ""
    @JvmField var deviceHeaders: String = ""

    // SIP008

    @JvmField var bytesUsed: Long = 0L
    @JvmField var bytesRemaining: Long = 0L

    // Open Online Config

    @JvmField var username: String = ""
    @JvmField var expiryDate: Int = 0
    @JvmField var protocols: List<String> = emptyList()


    // https://github.com/crossutility/Quantumult/blob/master/extra-subscription-feature.md

    @JvmField var subscriptionUserinfo: String = ""

    

    override fun serializeToBuffer(output: ByteBufferOutput) {
        output.writeInt(4)

        output.writeInt(type)

        output.writeString(link)

        output.writeBoolean(forceResolve)
        output.writeBoolean(deduplication)
        output.writeBoolean(updateWhenConnectedOnly)
        output.writeString(customUserAgent)
        output.writeBoolean(autoUpdate)
        output.writeInt(autoUpdateDelay)
        output.writeInt(lastUpdated)

        output.writeString(subscriptionUserinfo)

        // v2
        output.writeInt(filterMode)
        output.writeString(filterRegex)

        // v3
        output.writeString(serverDnsResolver)

        // v4
        output.writeBoolean(Boolean.TRUE.equals(hwidEnabled))
        output.writeInt(spoofApp != null ? spoofApp : 0)
        output.writeString(hwid)
        output.writeBoolean(Boolean.TRUE.equals(spoofDevice))
        output.writeString(devicePresetId)
        output.writeString(deviceHeaders)
    }

    fun serializeForShare(output: ByteBufferOutput) {
        output.writeInt(0)

        output.writeInt(type)

        output.writeString(link)

        output.writeBoolean(forceResolve)
        output.writeBoolean(deduplication)
        output.writeBoolean(updateWhenConnectedOnly)
        output.writeString(customUserAgent)
    }

    override fun deserializeFromBuffer(input: ByteBufferInput) {
        val version = input.readInt()

        type = input.readInt()
        link = input.readString() ?: ""
        forceResolve = input.readBoolean()
        deduplication = input.readBoolean()
        updateWhenConnectedOnly = input.readBoolean()
        customUserAgent = input.readString() ?: ""
        autoUpdate = input.readBoolean()
        autoUpdateDelay = input.readInt()
        lastUpdated = input.readInt()
        subscriptionUserinfo = input.readString() ?: ""

        // v2
        if (version >= 2) {
            filterMode = input.readInt()
            filterRegex = input.readString() ?: ""
        }

        if (version >= 3) {
            serverDnsResolver = input.readString() ?: ""
        }

        if (version >= 4) {
            hwidEnabled = input.readBoolean()
            spoofApp = input.readInt()
            hwid = input.readString() ?: ""
            spoofDevice = input.readBoolean()
            devicePresetId = input.readString() ?: ""
            deviceHeaders = input.readString() ?: ""
        }
    }

    fun deserializeFromShare(input: ByteBufferInput) {
        val version = input.readInt()

        type = input.readInt()
        link = input.readString() ?: ""
        forceResolve = input.readBoolean()
        deduplication = input.readBoolean()
        updateWhenConnectedOnly = input.readBoolean()
        customUserAgent = input.readString() ?: ""
    }

    override fun initializeDefaultValues() {
        if (autoUpdateDelay == 0) autoUpdateDelay = 1440


    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<SubscriptionBean> = object : CREATOR<SubscriptionBean>() {
            override fun newInstance(): SubscriptionBean = SubscriptionBean()
            override fun newArray(size: Int): Array<SubscriptionBean?> = arrayOfNulls(size)
        }
    }
}
