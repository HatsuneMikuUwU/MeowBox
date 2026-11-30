package io.nekohasekai.sagernet.fmt

import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.ktx.unwrapIPV6Host
import io.nekohasekai.sagernet.ktx.wrapIPV6Host
import moe.matsuri.nb4a.utils.JsonUtil
import java.util.Arrays

abstract class AbstractBean : Serializable() {

    @JvmField var serverAddress: String = ""
    @JvmField var serverPort: Int = 0

    @JvmField var name: String = ""

    @JvmField var customOutboundJson: String = ""
    @JvmField var customConfigJson: String = ""

    @Transient @JvmField var finalAddress: String = ""
    @Transient @JvmField var finalPort: Int = 0

    open fun displayName(): String {
        return if (name.isNotBlank()) name else displayAddress()
    }

    open fun displayAddress(): String {
        return "${serverAddress.wrapIPV6Host()}:$serverPort"
    }

    open fun network(): String = "tcp,udp"

    open fun canICMPing(): Boolean = true

    open fun canTCPing(): Boolean = true

    open fun canMapping(): Boolean = true

    override fun initializeDefaultValues() {
        if (serverAddress.isBlank()) {
            serverAddress = "127.0.0.1"
        } else if (serverAddress.startsWith("[") && serverAddress.endsWith("]")) {
            serverAddress = serverAddress.unwrapIPV6Host()
        }
        if (serverPort == 0) {
            serverPort = 1080
        }
        finalAddress = serverAddress
        finalPort = serverPort
    }

    @Transient
    private var serializeWithoutName: Boolean = false

    override fun serializeToBuffer(output: ByteBufferOutput) {
        serialize(output)

        output.writeInt(1)
        if (!serializeWithoutName) {
            output.writeString(name)
        }
        output.writeString(customOutboundJson)
        output.writeString(customConfigJson)
    }

    override fun deserializeFromBuffer(input: ByteBufferInput) {
        deserialize(input)

        @Suppress("UNUSED_VARIABLE")
        val extraVersion = input.readInt()

        name = input.readString() ?: ""
        customOutboundJson = input.readString() ?: ""
        customConfigJson = input.readString() ?: ""
    }

    open fun serialize(output: ByteBufferOutput) {
        output.writeString(serverAddress)
        output.writeInt(serverPort)
    }

    open fun deserialize(input: ByteBufferInput) {
        serverAddress = input.readString() ?: ""
        serverPort = input.readInt()
    }

    abstract override fun clone(): AbstractBean

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        return try {
            serializeWithoutName = true
            (other as AbstractBean).serializeWithoutName = true
            Arrays.equals(KryoConverters.serialize(this), KryoConverters.serialize(other))
        } finally {
            serializeWithoutName = false
            (other as AbstractBean).serializeWithoutName = false
        }
    }

    override fun hashCode(): Int {
        return try {
            serializeWithoutName = true
            Arrays.hashCode(KryoConverters.serialize(this))
        } finally {
            serializeWithoutName = false
        }
    }

    override fun toString(): String {
        return "${javaClass.simpleName} ${JsonUtil.toJson(this)}"
    }
}
