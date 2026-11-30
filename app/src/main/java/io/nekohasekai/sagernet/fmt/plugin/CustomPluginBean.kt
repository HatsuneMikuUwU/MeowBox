package io.nekohasekai.sagernet.fmt.plugin

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class CustomPluginBean : AbstractBean() {
    @JvmField var pluginId: String = ""
    @JvmField var executablePath: String = ""
    @JvmField var commandArgs: String = ""
    @JvmField var configFileName: String = ""
    @JvmField var config: String = ""
    @JvmField var environment: String = ""
    @JvmField var supportProtect: Boolean = false

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (configFileName == null || configFileName.trim().isEmpty()) {
            configFileName = DEFAULT_CONFIG_FILE_NAME
        }
    }

    override fun canMapping(): Boolean {
        return !serverAddress.isEmpty() && serverPort >= 1 && serverPort <= 65535
    }

    override fun canTCPing(): Boolean {
        return canMapping()
    }

    override fun displayAddress(): String {
        if (canMapping()) {
            return super.displayAddress()
        }
        if (!pluginId.isEmpty()) {
            return pluginId
        }
        return "Custom Plugin"
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(0)
        super.serialize(output)
        output.writeString(pluginId)
        output.writeString(executablePath)
        output.writeString(commandArgs)
        output.writeString(configFileName)
        output.writeString(config)
        output.writeString(environment)
        output.writeBoolean(supportProtect)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        pluginId = input.readString() ?: ""
        executablePath = input.readString() ?: ""
        commandArgs = input.readString() ?: ""
        configFileName = input.readString() ?: ""
        config = input.readString() ?: ""
        environment = input.readString() ?: ""
        supportProtect = input.readBoolean()
    }


    override fun clone(): CustomPluginBean {
        return KryoConverters.deserialize(CustomPluginBean(), KryoConverters.serialize(this))
    }

    companion object {
        const val DEFAULT_CONFIG_FILE_NAME: String = "config.json"
        @JvmField
        val CREATOR: Parcelable.Creator<CustomPluginBean> = object : CREATOR<CustomPluginBean>() {
            override fun newInstance(): CustomPluginBean = CustomPluginBean()
            override fun newArray(size: Int): Array<CustomPluginBean?> = arrayOfNulls(size)
        }
    }
}
