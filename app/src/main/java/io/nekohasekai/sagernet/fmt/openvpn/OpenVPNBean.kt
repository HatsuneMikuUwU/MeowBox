package io.nekohasekai.sagernet.fmt.openvpn

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class OpenVPNBean : AbstractBean() {
    @JvmField var network: String = ""
    @JvmField var username: String = ""
    @JvmField var password: String = ""
    @JvmField var cipher: String = ""
    @JvmField var dataCiphers: String = ""
    @JvmField var auth: String = ""
    @JvmField var compression: String = ""
    @JvmField var redirectGateway: Boolean = false
    @JvmField var mtu: Int = 0
    @JvmField var serverName: String = ""
    @JvmField var certificate: String = ""
    @JvmField var clientCertificate: String = ""
    @JvmField var clientKey: String = ""
    @JvmField var peerFingerprint: String = ""
    @JvmField var controlWrapType: String = ""
    @JvmField var controlWrapKey: String = ""
    @JvmField var controlWrapDirection: String = ""
    @JvmField var serverNameType: String = ""
    @JvmField var remoteCertificateKU: String = ""
    @JvmField var remoteCertificateEKU: String = ""
    @JvmField var udpMapping: String = ""
    @JvmField var udpFiltering: String = ""
    @JvmField var udpNatMax: Int = 0
    @JvmField var onDemand: Boolean = false

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (serverPort == null || serverPort == 0) serverPort = 1194
        if (network == null || network.isEmpty()) network = "udp"
        if (mtu == null || mtu == 0) mtu = 1500
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(2)
        super.serialize(output)
        output.writeString(network)
        output.writeString(username)
        output.writeString(password)
        output.writeString(cipher)
        output.writeString(dataCiphers)
        output.writeString(auth)
        output.writeString(compression)
        output.writeBoolean(redirectGateway)
        output.writeInt(mtu)
        output.writeString(serverName)
        output.writeString(certificate)
        output.writeString(clientCertificate)
        output.writeString(clientKey)
        output.writeString(peerFingerprint)
        output.writeString(controlWrapType)
        output.writeString(controlWrapKey)
        output.writeString(controlWrapDirection)
        output.writeString(serverNameType)
        output.writeString(remoteCertificateKU)
        output.writeString(remoteCertificateEKU)
        output.writeString(udpMapping)
        output.writeString(udpFiltering)
        output.writeInt(udpNatMax)
        output.writeBoolean(onDemand)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        network = input.readString() ?: ""
        username = input.readString() ?: ""
        password = input.readString() ?: ""
        cipher = input.readString() ?: ""
        dataCiphers = input.readString() ?: ""
        auth = input.readString() ?: ""
        compression = input.readString() ?: ""
        redirectGateway = input.readBoolean()
        mtu = input.readInt()
        serverName = input.readString() ?: ""
        certificate = input.readString() ?: ""
        clientCertificate = input.readString() ?: ""
        clientKey = input.readString() ?: ""
        peerFingerprint = input.readString() ?: ""
        controlWrapType = input.readString() ?: ""
        controlWrapKey = input.readString() ?: ""
        controlWrapDirection = input.readString() ?: ""
        if (version >= 1) {
            serverNameType = input.readString() ?: ""
            remoteCertificateKU = input.readString() ?: ""
            remoteCertificateEKU = input.readString() ?: ""
        }
        if (version >= 2) {
            udpMapping = input.readString() ?: ""
            udpFiltering = input.readString() ?: ""
            udpNatMax = input.readInt()
            onDemand = input.readBoolean()
        }
    }


    override fun clone(): OpenVPNBean {
        return KryoConverters.deserialize(OpenVPNBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<OpenVPNBean> = object : CREATOR<OpenVPNBean>() {
            override fun newInstance(): OpenVPNBean = OpenVPNBean()
            override fun newArray(size: Int): Array<OpenVPNBean?> = arrayOfNulls(size)
        }
    }
}
