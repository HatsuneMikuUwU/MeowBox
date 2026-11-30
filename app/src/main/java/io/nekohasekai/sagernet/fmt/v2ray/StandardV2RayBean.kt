package io.nekohasekai.sagernet.fmt.v2ray

import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.trojan.TrojanBean

abstract class StandardV2RayBean : AbstractBean() {
    @JvmField var uuid: String = ""
    @JvmField var encryption: String = "" // or VLESS flow
    @JvmField var vlessEncryption: String = "" // VLESS ncryption

    //////// End of VMess & VLESS ////////

    // "V2Ray Transport" tcp/http/ws/quic/grpc/httpupgrade
    @JvmField var type: String = ""

    @JvmField var host: String = ""

    @JvmField var path: String = ""

    // --------------------------------------- tls?

    @JvmField var security: String = ""

    @JvmField var sni: String = ""

    @JvmField var alpn: String = ""

    @JvmField var utlsFingerprint: String = ""

    @JvmField var allowInsecure: Boolean = false

    // --------------------------------------- reality


    @JvmField var realityPubKey: String = ""

    @JvmField var realityShortId: String = ""


    // --------------------------------------- //

    @JvmField var wsMaxEarlyData: Int = 0
    @JvmField var earlyDataHeaderName: String = ""

    @JvmField var certificates: String = ""

    // --------------------------------------- xhttp

    @JvmField var xhttpMode: String = ""
    @JvmField var xhttpExtra: String = ""

    // --------------------------------------- kcp

    @JvmField var mKcpSeed: String = ""
    @JvmField var headerType: String = ""
    @JvmField var kcpMtu: Int = 0
    @JvmField var kcpTti: Int = 0
    @JvmField var kcpCwndMultiplier: Int = 0

    // --------------------------------------- ech

    @JvmField var enableECH: Boolean = false

    @JvmField var echConfig: String = ""
    @JvmField var echQueryServerName: String = ""
    @JvmField var disableSNI: Boolean = false
    @JvmField var clientCert: String = ""
    @JvmField var clientKey: String = ""
    @JvmField var certPublicKeySha256: String = ""
    @JvmField var certificateSha256: String = ""
    @JvmField var tlsFragment: Boolean = false
    @JvmField var tlsFragmentFallbackDelay: String = ""
    @JvmField var tlsRecordFragment: Boolean = false
    @JvmField var tlsSpoof: String = ""
    @JvmField var tlsSpoofMethod: String = ""
    @JvmField var authenticatedLength: Boolean = false

    // --------------------------------------- Mux

    @JvmField var enableMux: Boolean = false
    @JvmField var muxPadding: Boolean = false
    @JvmField var muxType: Int = 0
    @JvmField var muxConcurrency: Int = 0  // max_streams
    @JvmField var muxMode: Int = 0         // 0: max_streams, 1: connections
    @JvmField var muxMaxConnections: Int = 0
    @JvmField var muxMinStreams: Int = 0
    @JvmField var muxBrutal: Boolean = false
    @JvmField var muxBrutalUpMbps: Int = 0
    @JvmField var muxBrutalDownMbps: Int = 0


    // --------------------------------------- //

    @JvmField var packetEncoding: Int = 0 // 1:packet 2:xudp

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()

        if (uuid.isBlank()) uuid = ""

        if (encryption.isBlank()) encryption = ""
        if (vlessEncryption.isBlank()) vlessEncryption = ""

        if (type.isBlank()) type = "tcp"
        else if (type == "h2") type = "http"

        type = type.toLowerCase()

        if (host.isBlank()) host = ""
        if (path.isBlank()) path = ""

        if (security.isBlank()) {
            if (this is TrojanBean) {
                security = "tls"
            } else {
                security = "none"
            }
        }
        if (sni.isBlank()) sni = ""
        if (alpn.isBlank()) alpn = ""

        if (certificates.isBlank()) certificates = ""
        if (earlyDataHeaderName.isBlank()) earlyDataHeaderName = ""
        if (utlsFingerprint.isBlank()) utlsFingerprint = ""



        if (echConfig.isBlank()) echConfig = ""

        if (muxConcurrency == 0) muxConcurrency = 8
        if (muxMaxConnections == 0) muxMaxConnections = 4
        if (muxMinStreams == 0) muxMinStreams = 4
        if (muxBrutalUpMbps == 0) muxBrutalUpMbps = 100
        if (muxBrutalDownMbps == 0) muxBrutalDownMbps = 100

        if (xhttpMode.isBlank()) xhttpMode = "auto"
        if (xhttpExtra.isBlank()) xhttpExtra = ""

        if (mKcpSeed.isBlank()) mKcpSeed = ""
        if (headerType.isBlank()) headerType = "none"
        // kcpMtu、kcpTti 和 kcpCwndMultiplier 保持 null，不设置默认值
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(11)
        super.serialize(output)
        output.writeString(uuid)
        output.writeString(encryption)
        output.writeString(vlessEncryption)
        if (this is VMessBean) {
            output.writeInt((this as VMessBean).alterId)
        }

        output.writeString(type)
        when (type) {
            "tcp", "quic" -> {}
            "ws" -> {
                output.writeString(host)
                output.writeString(path)
                output.writeInt(wsMaxEarlyData)
                output.writeString(earlyDataHeaderName)
            }
            "http" -> {
                output.writeString(host)
                output.writeString(path)
            }
            "grpc" -> output.writeString(path)
            "httpupgrade" -> {
                output.writeString(host)
                output.writeString(path)
            }
            "xhttp" -> {
                output.writeString(host)
                output.writeString(path)
                output.writeString(xhttpMode)
                output.writeString(xhttpExtra)
            }
            "kcp" -> {
                output.writeString(mKcpSeed)
                output.writeString(headerType)
                output.writeInt(kcpMtu == null ? 0 : kcpMtu)
                output.writeInt(kcpTti == null ? 0 : kcpTti)
                output.writeInt(kcpCwndMultiplier == null ? 0 : kcpCwndMultiplier)
            }
        }

        output.writeString(security)
        if (security == "tls") {
            output.writeString(sni)
            output.writeString(alpn)
            output.writeString(certificates)
            output.writeBoolean(allowInsecure)
            output.writeString(utlsFingerprint)
            output.writeString(realityPubKey)
            output.writeString(realityShortId)
        }

        output.writeBoolean(enableECH)
        output.writeString(echConfig)

        output.writeInt(packetEncoding)

        output.writeBoolean(enableMux)
        output.writeBoolean(muxPadding)
        output.writeInt(muxType)
        output.writeInt(muxConcurrency)
        // v7
        output.writeInt(muxMode)
        output.writeInt(muxMaxConnections)
        output.writeInt(muxMinStreams)
        // v8
        output.writeBoolean(muxBrutal)
        output.writeInt(muxBrutalUpMbps)
        output.writeInt(muxBrutalDownMbps)
        // v11 (husi-dev parity)
        output.writeString(echQueryServerName)
        output.writeBoolean(disableSNI)
        output.writeString(clientCert)
        output.writeString(clientKey)
        output.writeString(certPublicKeySha256)
        output.writeString(certificateSha256)
        output.writeBoolean(tlsFragment)
        output.writeString(tlsFragmentFallbackDelay)
        output.writeBoolean(tlsRecordFragment)
        output.writeString(tlsSpoof)
        output.writeString(tlsSpoofMethod)
        output.writeBoolean(authenticatedLength)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        uuid = input.readString() ?: ""
        encryption = input.readString() ?: ""
        if (version >= 5) {
            vlessEncryption = input.readString() ?: ""
        }
        if (this is VMessBean) {
            (this as VMessBean).alterId = input.readInt()
        }

        type = input.readString() ?: ""
        when (type) {
            "tcp", "quic" -> {}
            "ws" -> {
                host = input.readString() ?: ""
                path = input.readString() ?: ""
                wsMaxEarlyData = input.readInt()
                earlyDataHeaderName = input.readString() ?: ""
            }
            "http" -> {
                host = input.readString() ?: ""
                path = input.readString() ?: ""
            }
            "grpc" -> {
                path = input.readString() ?: ""
                if (version < 4) {
                // 解决老版本数据的读取问题
                input.readString()
                input.readString()
                }
            }
            "httpupgrade" -> {
                host = input.readString() ?: ""
                path = input.readString() ?: ""
            }
            "xhttp" -> {
                if (version >= 4) {
                host = input.readString() ?: ""
                path = input.readString() ?: ""
                xhttpMode = input.readString() ?: ""
                xhttpExtra = input.readString() ?: ""
                }
            }
            "kcp" -> {
                if (version >= 6) {
                mKcpSeed = input.readString() ?: ""
                headerType = input.readString() ?: ""
                if (version >= 9) {
                val mtu = input.readInt()
                val tti = input.readInt()
                kcpMtu = mtu == 0 ? null : mtu
                kcpTti = tti == 0 ? null : tti
                if (version >= 10) {
                val cwnd = input.readInt()
                kcpCwndMultiplier = cwnd == 0 ? null : cwnd
                }
                }
                }
            }
        }

        security = input.readString() ?: ""
        if (security == "tls") {
            sni = input.readString() ?: ""
            alpn = input.readString() ?: ""
            certificates = input.readString() ?: ""
            allowInsecure = input.readBoolean()
            utlsFingerprint = input.readString() ?: ""
            realityPubKey = input.readString() ?: ""
            realityShortId = input.readString() ?: ""
        }

        if (version >= 1) {
            enableECH = input.readBoolean()
            if (version >= 3) {
                echConfig = input.readString() ?: ""
            } else {
                if (enableECH) {
                    input.readBoolean()
                    input.readBoolean()
                    echConfig = input.readString() ?: ""
                }
            }
        } else if (version == 0) {
            // 从老版本升级上来但是 version == 0, 可能有 enableECH 也可能没有，需要做判断
            val position = input.getByteBuffer().position() // 当前位置

            val tmpEnableECH = input.readBoolean()
            val tmpPacketEncoding = input.readInt()

            input.setPosition(position) // 读后归位

            if (tmpPacketEncoding != 1 && tmpPacketEncoding != 2) {
                enableECH = tmpEnableECH
                if (enableECH) {
                    input.readBoolean()
                    input.readBoolean()
                    echConfig = input.readString() ?: ""
                }
            } // 否则后一位就是 packetEncoding
        }

        packetEncoding = input.readInt()

        if (version >= 2) {
            enableMux = input.readBoolean()
            muxPadding = input.readBoolean()
            muxType = input.readInt()
            muxConcurrency = input.readInt()
        }

        // v7
        if (version >= 7) {
            muxMode = input.readInt()
            muxMaxConnections = input.readInt()
            muxMinStreams = input.readInt()
        }

        // v8
        if (version >= 8) {
            muxBrutal = input.readBoolean()
            muxBrutalUpMbps = input.readInt()
            muxBrutalDownMbps = input.readInt()
        }

        // v11
        if (version >= 11) {
            echQueryServerName = input.readString() ?: ""
            disableSNI = input.readBoolean()
            clientCert = input.readString() ?: ""
            clientKey = input.readString() ?: ""
            certPublicKeySha256 = input.readString() ?: ""
            certificateSha256 = input.readString() ?: ""
            tlsFragment = input.readBoolean()
            tlsFragmentFallbackDelay = input.readString() ?: ""
            tlsRecordFragment = input.readBoolean()
            tlsSpoof = input.readString() ?: ""
            tlsSpoofMethod = input.readString() ?: ""
            authenticatedLength = input.readBoolean()
        }

        // Note: xhttp fields are read in the switch case above when version >= 4
        // Note: kcp fields are read in the switch case above when version >= 6
    }

    fun isVLESS(): Boolean {
        if (this is VMessBean) {
            Integer aid = (this as VMessBean).alterId
            return aid == -1
        }
        return false
    }
}
