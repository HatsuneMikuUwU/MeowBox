package moe.matsuri.nb4a.proxy.neko

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters
import io.nekohasekai.sagernet.ktx.Logs
import org.json.JSONObject

class NekoBean : AbstractBean() {
    @JvmField var plgId: String = ""
    @JvmField var protocolId: String = ""
    @JvmField var sharedStorage: JSONObject = JSONObject()

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (plgId.isEmpty()) plgId = "moe.matsuri.plugin.donotexist"
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(0)
        super.serialize(output)
        output.writeString(plgId)
        output.writeString(protocolId)
        output.writeString(sharedStorage.toString())
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        plgId = input.readString() ?: ""
        protocolId = input.readString() ?: ""
        sharedStorage = tryParseJSON(input.readString())
    }



    fun displayType(): String {
        return "invalid"
    }

    override fun canMapping(): Boolean {
        return false
    }

    override fun canICMPing(): Boolean {
        return false
    }

    override fun canTCPing(): Boolean {
        return false
    }


    override fun clone(): NekoBean {
        return KryoConverters.deserialize(NekoBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmStatic
        fun tryParseJSON(input: String?): JSONObject {
            return try {
                if (input.isNullOrBlank()) JSONObject() else JSONObject(input)
            } catch (_: Exception) {
                JSONObject()
            }
        }
        @JvmField
        val CREATOR: Parcelable.Creator<NekoBean> = object : CREATOR<NekoBean>() {
            override fun newInstance(): NekoBean = NekoBean()
            override fun newArray(size: Int): Array<NekoBean?> = arrayOfNulls(size)
        }
    }
}
