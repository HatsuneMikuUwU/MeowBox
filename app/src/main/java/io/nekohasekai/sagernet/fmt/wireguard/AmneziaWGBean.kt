package io.nekohasekai.sagernet.fmt.wireguard

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class AmneziaWGBean : AbstractBean() {
    @JvmField var localAddress: String = ""
    @JvmField var privateKey: String = ""
    @JvmField var peerPublicKey: String = ""
    @JvmField var peerPreSharedKey: String = ""
    @JvmField var peerPersistentKeepalive: String = ""
    @JvmField var mtu: Int = 0
    @JvmField var reserved: String = ""

    // AWG 1.0 obfuscation parameters
    @JvmField var jc: Int = 0
    @JvmField var jmin: Int = 0
    @JvmField var jmax: Int = 0
    @JvmField var s1: Int = 0
    @JvmField var s2: Int = 0
    @JvmField var h1: String = ""
    @JvmField var h2: String = ""
    @JvmField var h3: String = ""
    @JvmField var h4: String = ""

    // AWG 1.5 signature chain parameters
    @JvmField var i1: String = ""
    @JvmField var i2: String = ""
    @JvmField var i3: String = ""
    @JvmField var i4: String = ""
    @JvmField var i5: String = ""

    // AWG 2.0 additional packet padding parameters
    @JvmField var s3: Int = 0
    @JvmField var s4: Int = 0

    // AWG 3.0 parameters
    @JvmField var headerProtectionKey: String = ""
    @JvmField var contentPaddingAddition: String = ""
    @JvmField var rekeyAfterTime: String = ""
    @JvmField var rekeyTimeout: String = ""
    @JvmField var rejectAfterTime: String = ""
    @JvmField var keepaliveTimeout: String = ""
    @JvmField var maxHandshakeAttempts: String = ""

    // AWG 3.1 parameters
    @JvmField var randomTrailers: Boolean = false
    @JvmField var disableCookies: Boolean = false

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (peerPersistentKeepalive.isEmpty()) peerPersistentKeepalive = "0"
        if (mtu == 0) mtu = 1280
        if (jc == 0) jc = 3
        if (jmin == 0) jmin = 50
        if (jmax == 0) jmax = 1000
        if (h1.isEmpty()) h1 = "1"
        if (h2.isEmpty()) h2 = "2"
        if (h3.isEmpty()) h3 = "3"
        if (h4.isEmpty()) h4 = "4"
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(4) // serialization version
        super.serialize(output)
        output.writeString(localAddress)
        output.writeString(privateKey)
        output.writeString(peerPublicKey)
        output.writeString(peerPreSharedKey)
        output.writeString(peerPersistentKeepalive)
        output.writeInt(mtu)
        output.writeString(reserved)
        output.writeInt(jc)
        output.writeInt(jmin)
        output.writeInt(jmax)
        output.writeInt(s1)
        output.writeInt(s2)
        output.writeString(h1)
        output.writeString(h2)
        output.writeInt(s3)
        output.writeInt(s4)
        output.writeString(h3)
        output.writeString(h4)
        output.writeString(i1)
        output.writeString(i2)
        output.writeString(i3)
        output.writeString(i4)
        output.writeString(i5)
        output.writeString(headerProtectionKey)
        output.writeString(contentPaddingAddition)
        output.writeString(rekeyAfterTime)
        output.writeString(rekeyTimeout)
        output.writeString(rejectAfterTime)
        output.writeString(keepaliveTimeout)
        output.writeString(maxHandshakeAttempts)
        output.writeBoolean(randomTrailers)
        output.writeBoolean(disableCookies)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        localAddress = input.readString() ?: ""
        privateKey = input.readString() ?: ""
        peerPublicKey = input.readString() ?: ""
        peerPreSharedKey = input.readString() ?: ""
        if (version >= 3) {
            peerPersistentKeepalive = input.readString() ?: ""
        } else if (version >= 2) {
            peerPersistentKeepalive = input.readInt().toString()
        }
        mtu = input.readInt()
        if (version >= 2) {
            reserved = input.readString() ?: ""
        }
        jc = input.readInt()
        jmin = input.readInt()
        jmax = input.readInt()
        s1 = input.readInt()
        s2 = input.readInt()
        h1 = input.readString() ?: ""
        h2 = input.readString() ?: ""
        s3 = input.readInt()
        s4 = input.readInt()
        h3 = input.readString() ?: ""
        h4 = input.readString() ?: ""
        i1 = input.readString() ?: ""
        i2 = input.readString() ?: ""
        i3 = input.readString() ?: ""
        i4 = input.readString() ?: ""
        i5 = input.readString() ?: ""
        if (version >= 3) {
            headerProtectionKey = input.readString() ?: ""
            contentPaddingAddition = input.readString() ?: ""
            rekeyAfterTime = input.readString() ?: ""
            rekeyTimeout = input.readString() ?: ""
            rejectAfterTime = input.readString() ?: ""
            keepaliveTimeout = input.readString() ?: ""
            maxHandshakeAttempts = input.readString() ?: ""
        }
        if (version >= 4) {
            randomTrailers = input.readBoolean()
            disableCookies = input.readBoolean()
        }
    }

    override fun canTCPing(): Boolean {
        return false
    }


    override fun clone(): AmneziaWGBean {
        return KryoConverters.deserialize(AmneziaWGBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<AmneziaWGBean> = object : CREATOR<AmneziaWGBean>() {
            override fun newInstance(): AmneziaWGBean = AmneziaWGBean()
            override fun newArray(size: Int): Array<AmneziaWGBean?> = arrayOfNulls(size)
        }
    }
}
