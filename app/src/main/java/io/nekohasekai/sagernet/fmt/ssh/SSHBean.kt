package io.nekohasekai.sagernet.fmt.ssh

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class SSHBean : AbstractBean() {
    @JvmField var username: String = ""
    @JvmField var authType: Int = 0
    @JvmField var password: String = ""
    @JvmField var privateKey: String = ""
    @JvmField var privateKeyPassphrase: String = ""
    @JvmField var publicKey: String = ""
    @JvmField var sshCipher: String = ""
    @JvmField var sshMac: String = ""
    @JvmField var sshKexAlgorithm: String = ""

    override fun initializeDefaultValues() {
        if (serverPort == 0) serverPort = 22

        super.initializeDefaultValues()

        if (username.isEmpty()) username = "root"
        if (authType == 0) authType = AUTH_TYPE_PASSWORD
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(1)
        super.serialize(output)
        output.writeString(username)
        output.writeInt(authType)
        when (authType) {
            AUTH_TYPE_NONE -> {}
            AUTH_TYPE_PASSWORD -> output.writeString(password)
            AUTH_TYPE_PRIVATE_KEY -> {
                output.writeString(privateKey)
                output.writeString(privateKeyPassphrase)
            }
        }
        output.writeString(publicKey)
        output.writeString(sshCipher)
        output.writeString(sshMac)
        output.writeString(sshKexAlgorithm)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        username = input.readString() ?: ""
        authType = input.readInt()
        when (authType) {
            AUTH_TYPE_NONE -> {}
            AUTH_TYPE_PASSWORD -> password = input.readString() ?: ""
            AUTH_TYPE_PRIVATE_KEY -> {
                privateKey = input.readString() ?: ""
                privateKeyPassphrase = input.readString() ?: ""
            }
        }
        publicKey = input.readString() ?: ""
        if (version >= 1) {
            sshCipher = input.readString() ?: ""
            sshMac = input.readString() ?: ""
            sshKexAlgorithm = input.readString() ?: ""
        }
    }


    override fun clone(): SSHBean {
        return KryoConverters.deserialize(SSHBean(), KryoConverters.serialize(this))
    }

    companion object {
        const val AUTH_TYPE_NONE: Int = 0
        const val AUTH_TYPE_PASSWORD: Int = 1
        const val AUTH_TYPE_PRIVATE_KEY: Int = 2
        @JvmField
        val CREATOR: Parcelable.Creator<SSHBean> = object : CREATOR<SSHBean>() {
            override fun newInstance(): SSHBean = SSHBean()
            override fun newArray(size: Int): Array<SSHBean?> = arrayOfNulls(size)
        }
    }
}
