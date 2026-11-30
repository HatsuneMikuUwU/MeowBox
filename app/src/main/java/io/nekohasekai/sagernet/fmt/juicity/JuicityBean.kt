package io.nekohasekai.sagernet.fmt.juicity

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class JuicityBean : AbstractBean() {
    @JvmField var uuid: String = ""
    @JvmField var password: String = ""
    @JvmField var sni: String = ""
    @JvmField var pinnedCertchainSha256: String = ""
    @JvmField var allowInsecure: Boolean = false

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(1)
        super.serialize(output)
        output.writeString(uuid)
        output.writeString(password)
        output.writeString(sni)
        output.writeString(pinnedCertchainSha256)
        output.writeBoolean(allowInsecure)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        uuid = input.readString() ?: ""
        password = input.readString() ?: ""
        sni = input.readString() ?: ""
        pinnedCertchainSha256 = input.readString() ?: ""
        allowInsecure = input.readBoolean()
    }

    override fun canTCPing(): Boolean {
        return false
    }


    override fun clone(): JuicityBean {
        return KryoConverters.deserialize(JuicityBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<JuicityBean> = object : CREATOR<JuicityBean>() {
            override fun newInstance(): JuicityBean = JuicityBean()
            override fun newArray(size: Int): Array<JuicityBean?> = arrayOfNulls(size)
        }
    }
}
