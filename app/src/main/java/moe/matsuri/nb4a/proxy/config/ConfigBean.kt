package moe.matsuri.nb4a.proxy.config

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.KryoConverters
import io.nekohasekai.sagernet.fmt.internal.InternalBean
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import moe.matsuri.nb4a.utils.JsonUtil

class ConfigBean : InternalBean() {
    @JvmField var type: Int = 0 // 0=config 1=outbound
    @JvmField var config: String = ""

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(0)
        super.serialize(output)
        output.writeInt(type)
        output.writeString(config)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        type = input.readInt()
        config = input.readString() ?: ""
    }

    override fun displayName(): String {
        if (name.isNotBlank()) {
            return name
        } else {
            return "Custom " + Math.abs(hashCode())
        }
    }

    fun displayType(): String {
        if (type == 1 && config.isNotBlank()) {
            try {
                val json = JsonUtil.parseJsonObject(config)
                if (json != null && json.containsKey("type")) {
                    val typeEl = json["type"]
                    if (typeEl is JsonPrimitive) {
                        return typeEl.content + " (sing-box)"
                    }
                }
            } catch (_: Exception) {
            }
        }
        return if (type == 0) "sing-box config" else "sing-box outbound"
    }


    override fun clone(): ConfigBean {
        return KryoConverters.deserialize(ConfigBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<ConfigBean> = object : CREATOR<ConfigBean>() {
            override fun newInstance(): ConfigBean = ConfigBean()
            override fun newArray(size: Int): Array<ConfigBean?> = arrayOfNulls(size)
        }
    }
}
