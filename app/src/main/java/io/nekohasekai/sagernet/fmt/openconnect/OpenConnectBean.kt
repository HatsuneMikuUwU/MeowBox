package io.nekohasekai.sagernet.fmt.openconnect

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class OpenConnectBean : AbstractBean() {
    @JvmField var server: String = ""
    @JvmField var flavor: String = ""
    @JvmField var username: String = ""
    @JvmField var password: String = ""
    @JvmField var authGroup: String = ""
    @JvmField var reportedOS: String = ""
    @JvmField var userAgent: String = ""
    @JvmField var allowInsecureCrypto: Boolean = false
    @JvmField var tlsInsecure: Boolean = false
    @JvmField var tlsServerName: String = ""
    @JvmField var tlsPeerFingerprint: String = ""
    @JvmField var certificateAuthority: String = ""
    @JvmField var clientCertificate: String = ""
    @JvmField var clientKey: String = ""
    @JvmField var clientKeyPassword: String = ""
    @JvmField var localHostname: String = ""
    @JvmField var mcaCertificate: String = ""
    @JvmField var mcaKey: String = ""
    @JvmField var mcaKeyPassword: String = ""
    @JvmField var cookie: String = ""
    @JvmField var clientVersion: String = ""
    @JvmField var tokenMode: String = ""
    @JvmField var tokenSecret: String = ""
    @JvmField var tokenPin: String = ""
    @JvmField var tokenDeviceId: String = ""
    @JvmField var mobilePlatformVersion: String = ""
    @JvmField var mobileDeviceType: String = ""
    @JvmField var mobileDeviceUniqueId: String = ""
    @JvmField var csdWrapperPath: String = ""
    @JvmField var hipWrapperPath: String = ""
    @JvmField var tnccWrapperPath: String = ""
    @JvmField var fortinetHostCheck: String = ""
    @JvmField var noUdp: Boolean = false
    @JvmField var dtlsLocalPort: Int = 0
    @JvmField var compressionDisabled: Boolean = false
    @JvmField var compressionMode: String = ""
    @JvmField var ipv6Disabled: Boolean = false
    @JvmField var httpKeepAliveDisabled: Boolean = false
    @JvmField var xmlPostDisabled: Boolean = false
    @JvmField var externalAuthDisabled: Boolean = false
    @JvmField var passwordAuthenticationDisabled: Boolean = false
    @JvmField var tcpKeepAliveEnabled: Boolean = false
    @JvmField var pfs: Boolean = false
    @JvmField var mtu: Int = 0
    @JvmField var baseMtu: Int = 0
    @JvmField var dpdInterval: String = ""
    @JvmField var reconnectTimeout: String = ""
    @JvmField var trojanInterval: String = ""
    @JvmField var queueLength: Int = 0
    @JvmField var udpTimeout: String = ""
    @JvmField var udpMapping: String = ""
    @JvmField var udpFiltering: String = ""
    @JvmField var udpNatMax: Int = 0
    @JvmField var onDemand: Boolean = false

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (serverPort == null || serverPort == 0) serverPort = 443
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(2)
        super.serialize(output)
        output.writeString(server)
        output.writeString(flavor)
        output.writeString(username)
        output.writeString(password)
        output.writeString(authGroup)
        output.writeString(reportedOS)
        output.writeString(userAgent)
        output.writeBoolean(allowInsecureCrypto)
        output.writeBoolean(tlsInsecure)
        output.writeString(tlsServerName)
        output.writeString(tlsPeerFingerprint)
        output.writeString(certificateAuthority)
        output.writeString(clientCertificate)
        output.writeString(clientKey)
        output.writeString(clientKeyPassword)
        output.writeString(localHostname)
        output.writeString(mcaCertificate)
        output.writeString(mcaKey)
        output.writeString(mcaKeyPassword)
        output.writeString(cookie)
        output.writeString(clientVersion)
        output.writeString(tokenMode)
        output.writeString(tokenSecret)
        output.writeString(tokenPin)
        output.writeString(tokenDeviceId)
        output.writeString(mobilePlatformVersion)
        output.writeString(mobileDeviceType)
        output.writeString(mobileDeviceUniqueId)
        output.writeString(csdWrapperPath)
        output.writeString(hipWrapperPath)
        output.writeString(tnccWrapperPath)
        output.writeString(fortinetHostCheck)
        output.writeBoolean(noUdp)
        output.writeInt(dtlsLocalPort)
        output.writeBoolean(compressionDisabled)
        output.writeString(compressionMode)
        output.writeBoolean(ipv6Disabled)
        output.writeBoolean(httpKeepAliveDisabled)
        output.writeBoolean(xmlPostDisabled)
        output.writeBoolean(externalAuthDisabled)
        output.writeBoolean(passwordAuthenticationDisabled)
        output.writeBoolean(tcpKeepAliveEnabled)
        output.writeBoolean(pfs)
        output.writeInt(mtu)
        output.writeInt(baseMtu)
        output.writeString(dpdInterval)
        output.writeString(reconnectTimeout)
        output.writeString(trojanInterval)
        output.writeInt(queueLength)
        output.writeString(udpTimeout)
        output.writeString(udpMapping)
        output.writeString(udpFiltering)
        output.writeInt(udpNatMax)
        output.writeBoolean(onDemand)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        server = input.readString() ?: ""
        flavor = input.readString() ?: ""
        username = input.readString() ?: ""
        password = input.readString() ?: ""
        authGroup = input.readString() ?: ""
        reportedOS = input.readString() ?: ""
        userAgent = input.readString() ?: ""
        allowInsecureCrypto = input.readBoolean()
        tlsInsecure = input.readBoolean()
        tlsServerName = input.readString() ?: ""
        tlsPeerFingerprint = input.readString() ?: ""
        certificateAuthority = input.readString() ?: ""
        clientCertificate = input.readString() ?: ""
        clientKey = input.readString() ?: ""
        clientKeyPassword = input.readString() ?: ""
        if (version >= 1) {
            localHostname = input.readString() ?: ""
            mcaCertificate = input.readString() ?: ""
            mcaKey = input.readString() ?: ""
            mcaKeyPassword = input.readString() ?: ""
        }
        if (version >= 2) {
            cookie = input.readString() ?: ""
            clientVersion = input.readString() ?: ""
            tokenMode = input.readString() ?: ""
            tokenSecret = input.readString() ?: ""
            tokenPin = input.readString() ?: ""
            tokenDeviceId = input.readString() ?: ""
            mobilePlatformVersion = input.readString() ?: ""
            mobileDeviceType = input.readString() ?: ""
            mobileDeviceUniqueId = input.readString() ?: ""
            csdWrapperPath = input.readString() ?: ""
            hipWrapperPath = input.readString() ?: ""
            tnccWrapperPath = input.readString() ?: ""
            fortinetHostCheck = input.readString() ?: ""
            noUdp = input.readBoolean()
            dtlsLocalPort = input.readInt()
            compressionDisabled = input.readBoolean()
            compressionMode = input.readString() ?: ""
            ipv6Disabled = input.readBoolean()
            httpKeepAliveDisabled = input.readBoolean()
            xmlPostDisabled = input.readBoolean()
            externalAuthDisabled = input.readBoolean()
            passwordAuthenticationDisabled = input.readBoolean()
            tcpKeepAliveEnabled = input.readBoolean()
            pfs = input.readBoolean()
            mtu = input.readInt()
            baseMtu = input.readInt()
            dpdInterval = input.readString() ?: ""
            reconnectTimeout = input.readString() ?: ""
            trojanInterval = input.readString() ?: ""
            queueLength = input.readInt()
            udpTimeout = input.readString() ?: ""
            udpMapping = input.readString() ?: ""
            udpFiltering = input.readString() ?: ""
            udpNatMax = input.readInt()
            onDemand = input.readBoolean()
        }
    }

    override fun displayAddress(): String {
        if (!server.isEmpty()) return server
        return super.displayAddress()
    }


    override fun clone(): OpenConnectBean {
        return KryoConverters.deserialize(OpenConnectBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<OpenConnectBean> = object : CREATOR<OpenConnectBean>() {
            override fun newInstance(): OpenConnectBean = OpenConnectBean()
            override fun newArray(size: Int): Array<OpenConnectBean?> = arrayOfNulls(size)
        }
    }
}
