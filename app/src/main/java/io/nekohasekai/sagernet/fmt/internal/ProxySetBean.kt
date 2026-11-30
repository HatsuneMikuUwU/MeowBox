package io.nekohasekai.sagernet.fmt.internal

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.ConstantsKt
import io.nekohasekai.sagernet.fmt.KryoConverters

class ProxySetBean : InternalBean() {
    @JvmField var management: Int = 0
    @JvmField var type: Int = 0
    @JvmField var proxies: List<Long> = emptyList()
    @JvmField var groupId: Long = 0L
    @JvmField var groupFilterNotRegex: String = ""

    @JvmField var interruptExistConnections: Boolean = false

    @JvmField var testURL: String = ""
    @JvmField var interval: String = ""
    @JvmField var testIdleTimeout: String = ""
    @JvmField var testTolerance: Int = 0

    override fun displayName(): String {
        if (name.isNotBlank()) {
            return name
        }
        val hash = Math.abs(hashCode())
        if (management == MANAGEMENT_URLTEST) {
            return "URLTest " + hash
        }
        return "Selector " + hash
    }

    fun displayType(): String {
        if (management == MANAGEMENT_URLTEST) {
            return "URLTest"
        }
        return "Selector"
    }

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (management == null || (management != MANAGEMENT_SELECTOR && management != MANAGEMENT_URLTEST)) {
            management = MANAGEMENT_SELECTOR
        }
        if (type == null || (type != TYPE_LIST && type != TYPE_GROUP)) {
            type = TYPE_LIST
        }
        if (testURL == null || testURL.isEmpty()) testURL = ConstantsKt.CONNECTION_TEST_URL
        if (interval == null || interval.isEmpty()) interval = "3m"
        if (testIdleTimeout == null || testIdleTimeout.isEmpty()) testIdleTimeout = "3m"
        if (testTolerance == null || testTolerance < 0) testTolerance = 50
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(0)
        output.writeInt(management)
        output.writeInt(type)
        output.writeBoolean(interruptExistConnections)
        output.writeString(testURL)
        output.writeString(interval)
        output.writeString(testIdleTimeout)
        output.writeInt(testTolerance)
        output.writeInt(proxies.size())
        for (proxy in proxies) {
            output.writeLong(proxy)
        }
        output.writeLong(groupId)
        output.writeString(groupFilterNotRegex)
    }

    override fun deserialize(input: ByteBufferInput) {
        input.readInt() // version
        management = input.readInt()
        type = input.readInt()
        interruptExistConnections = input.readBoolean()
        testURL = input.readString() ?: ""
        interval = input.readString() ?: ""
        testIdleTimeout = input.readString() ?: ""
        testTolerance = input.readInt()
        val len = input.readInt()
        proxies = ArrayList()
        for (i in 0 until len) {
            proxies.add(input.readLong())
        }
        groupId = input.readLong()
        groupFilterNotRegex = input.readString() ?: ""
    }


    override fun clone(): ProxySetBean {
        return KryoConverters.deserialize(ProxySetBean(), KryoConverters.serialize(this))
    }

    companion object {
        const val MANAGEMENT_SELECTOR: Int = 0
        const val MANAGEMENT_URLTEST: Int = 1
        const val TYPE_LIST: Int = 0
        const val TYPE_GROUP: Int = 1
        @JvmField
        val CREATOR: Parcelable.Creator<ProxySetBean> = object : CREATOR<ProxySetBean>() {
            override fun newInstance(): ProxySetBean = ProxySetBean()
            override fun newArray(size: Int): Array<ProxySetBean?> = arrayOfNulls(size)
        }
    }
}
