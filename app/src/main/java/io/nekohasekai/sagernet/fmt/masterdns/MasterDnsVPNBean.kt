package io.nekohasekai.sagernet.fmt.masterdns

import android.os.Parcelable
import com.esotericsoftware.kryo.io.ByteBufferInput
import com.esotericsoftware.kryo.io.ByteBufferOutput
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters

class MasterDnsVPNBean : AbstractBean() {
    private static final val DEFAULT_RESOLVERS = Stream.of(
            "1.1.1.1", "1.0.0.1", "8.8.8.8", "8.8.4.4", "9.9.9.9",
            "77.88.8.8", "77.88.8.1", "77.88.8.2", "77.88.8.3", "77.88.8.7", "77.88.8.88"
    ).distinct().collect(Collectors.joining(System.lineSeparator()))

    @JvmField var domains: String = ""
    @JvmField var dataEncryptionMethod: Int = 0
    @JvmField var encryptionKey: String = ""
    @JvmField var resolvers: String = ""

    @JvmField var localDNSCacheMaxRecords: Int = 0
    @JvmField var localDNSCacheTTLSeconds: Double = 0.0
    @JvmField var localDNSPendingTimeoutSeconds: Double = 0.0
    @JvmField var dnsResponseFragmentTimeoutSeconds: Double = 0.0
    @JvmField var localDNSCachePersistToFile: Boolean = true
    @JvmField var localDNSCacheFlushIntervalSeconds: Double = 0.0
    @JvmField var resolverBalancingStrategy: Int = 0
    @JvmField var packetDuplicationCount: Int = 0
    @JvmField var setupPacketDuplicationCount: Int = 0
    @JvmField var streamResolverFailoverResendThreshold: Int = 0
    @JvmField var streamResolverFailoverCooldown: Double = 0.0
    @JvmField var recheckInactiveServersEnabled: Boolean = true
    @JvmField var autoDisableTimeoutServers: Boolean = true
    @JvmField var autoDisableTimeoutWindowSeconds: Double = 0.0
    @JvmField var baseEncodeData: Boolean = false
    @JvmField var uploadCompressionType: Int = 0
    @JvmField var downloadCompressionType: Int = 0
    @JvmField var compressionMinSize: Int = 0
    @JvmField var minUploadMTU: Int = 0
    @JvmField var minDownloadMTU: Int = 0
    @JvmField var maxUploadMTU: Int = 0
    @JvmField var maxDownloadMTU: Int = 0
    @JvmField var autoRemoveLowMTUServers: Boolean = true
    @JvmField var mtuTestRetries: Int = 0
    @JvmField var mtuTestTimeout: Double = 0.0
    @JvmField var mtuTestParallelism: Int = 0
    @JvmField var rxTxWorkers: Int = 0
    @JvmField var tunnelProcessWorkers: Int = 0
    @JvmField var tunnelPacketTimeoutSeconds: Double = 0.0
    @JvmField var dispatcherIdlePollIntervalSeconds: Double = 0.0
    @JvmField var rxChannelSize: Int = 0
    @JvmField var socksUDPAssociateReadTimeoutSeconds: Double = 0.0
    @JvmField var clientTerminalStreamRetentionSeconds: Double = 0.0
    @JvmField var clientCancelledSetupRetentionSeconds: Double = 0.0
    @JvmField var sessionInitRetryBaseSeconds: Double = 0.0
    @JvmField var sessionInitRetryStepSeconds: Double = 0.0
    @JvmField var sessionInitRetryLinearAfter: Int = 0
    @JvmField var sessionInitRetryMaxSeconds: Double = 0.0
    @JvmField var sessionInitBusyRetryIntervalSeconds: Double = 0.0
    @JvmField var sessionInitRacingCount: Int = 0
    @JvmField var pingAggressiveIntervalSeconds: Double = 0.0
    @JvmField var pingLazyIntervalSeconds: Double = 0.0
    @JvmField var pingCooldownIntervalSeconds: Double = 0.0
    @JvmField var pingColdIntervalSeconds: Double = 0.0
    @JvmField var pingWarmThresholdSeconds: Double = 0.0
    @JvmField var pingCoolThresholdSeconds: Double = 0.0
    @JvmField var pingColdThresholdSeconds: Double = 0.0
    @JvmField var maxPacketsPerBatch: Int = 0
    @JvmField var arqWindowSize: Int = 0
    @JvmField var arqInitialRTOSeconds: Double = 0.0
    @JvmField var arqMaxRTOSeconds: Double = 0.0
    @JvmField var arqControlInitialRTOSeconds: Double = 0.0
    @JvmField var arqControlMaxRTOSeconds: Double = 0.0
    @JvmField var arqMaxControlRetries: Int = 0
    @JvmField var arqInactivityTimeoutSeconds: Double = 0.0
    @JvmField var arqDataPacketTTLSeconds: Double = 0.0
    @JvmField var arqControlPacketTTLSeconds: Double = 0.0
    @JvmField var arqMaxDataRetries: Int = 0
    @JvmField var arqDataNackMaxGap: Int = 0
    @JvmField var arqDataNackInitialDelaySeconds: Double = 0.0
    @JvmField var arqDataNackRepeatSeconds: Double = 0.0
    @JvmField var arqTerminalDrainTimeoutSeconds: Double = 0.0
    @JvmField var arqTerminalAckWaitTimeoutSeconds: Double = 0.0

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()
        if (dataEncryptionMethod == 0) dataEncryptionMethod = 1
        if (resolvers.isBlank()) resolvers = DEFAULT_RESOLVERS

        initializeDefaultAdditionalSettings()
    }

    override fun canTCPing(): Boolean {
        return false
    }

    fun initializeDefaultAdditionalSettings() {
        if (localDNSCacheMaxRecords == 0) localDNSCacheMaxRecords = 10000
        if (localDNSCacheTTLSeconds == 0.0) localDNSCacheTTLSeconds = 14400.0
        if (localDNSPendingTimeoutSeconds == 0.0) localDNSPendingTimeoutSeconds = 300.0
        if (dnsResponseFragmentTimeoutSeconds == 0.0) dnsResponseFragmentTimeoutSeconds = 60.0
        // default handled in property initializer: localDNSCachePersistToFile = true
        if (localDNSCacheFlushIntervalSeconds == 0.0) localDNSCacheFlushIntervalSeconds = 60.0
        if (resolverBalancingStrategy == 0) resolverBalancingStrategy = 2
        if (packetDuplicationCount == 0) packetDuplicationCount = 2
        if (setupPacketDuplicationCount == 0) setupPacketDuplicationCount = 2
        if (streamResolverFailoverResendThreshold == 0) streamResolverFailoverResendThreshold = 2
        if (streamResolverFailoverCooldown == 0.0) streamResolverFailoverCooldown = 2.5
        // default handled in property initializer: recheckInactiveServersEnabled = true
        // default handled in property initializer: autoDisableTimeoutServers = true
        if (autoDisableTimeoutWindowSeconds == 0.0) autoDisableTimeoutWindowSeconds = 30.0
        if (compressionMinSize == 0) compressionMinSize = 120
        if (minUploadMTU == 0) minUploadMTU = 38
        if (minDownloadMTU == 0) minDownloadMTU = 100
        if (maxUploadMTU == 0) maxUploadMTU = 150
        if (maxDownloadMTU == 0) maxDownloadMTU = 500
        // default handled in property initializer: autoRemoveLowMTUServers = true
        if (mtuTestRetries == 0) mtuTestRetries = 2
        if (mtuTestTimeout == 0.0) mtuTestTimeout = 2.0
        if (mtuTestParallelism == 0) mtuTestParallelism = 16
        if (rxTxWorkers == 0) rxTxWorkers = 4
        if (tunnelPacketTimeoutSeconds == 0.0) tunnelPacketTimeoutSeconds = 10.0
        if (dispatcherIdlePollIntervalSeconds == 0.0) dispatcherIdlePollIntervalSeconds = 0.020
        if (rxChannelSize == 0) rxChannelSize = 4096
        if (socksUDPAssociateReadTimeoutSeconds == 0.0) socksUDPAssociateReadTimeoutSeconds = 30.0
        if (clientTerminalStreamRetentionSeconds == 0.0) clientTerminalStreamRetentionSeconds = 45.0
        if (clientCancelledSetupRetentionSeconds == 0.0) clientCancelledSetupRetentionSeconds = 120.0
        if (sessionInitRetryBaseSeconds == 0.0) sessionInitRetryBaseSeconds = 1.0
        if (sessionInitRetryStepSeconds == 0.0) sessionInitRetryStepSeconds = 1.0
        if (sessionInitRetryLinearAfter == 0) sessionInitRetryLinearAfter = 5
        if (sessionInitRetryMaxSeconds == 0.0) sessionInitRetryMaxSeconds = 60.0
        if (sessionInitBusyRetryIntervalSeconds == 0.0) sessionInitBusyRetryIntervalSeconds = 60.0
        if (sessionInitRacingCount == 0) sessionInitRacingCount = 3
        if (pingAggressiveIntervalSeconds == 0.0) pingAggressiveIntervalSeconds = 0.100
        if (pingLazyIntervalSeconds == 0.0) pingLazyIntervalSeconds = 0.750
        if (pingCooldownIntervalSeconds == 0.0) pingCooldownIntervalSeconds = 2.0
        if (pingColdIntervalSeconds == 0.0) pingColdIntervalSeconds = 15.0
        if (pingWarmThresholdSeconds == 0.0) pingWarmThresholdSeconds = 8.0
        if (pingCoolThresholdSeconds == 0.0) pingCoolThresholdSeconds = 20.0
        if (pingColdThresholdSeconds == 0.0) pingColdThresholdSeconds = 30.0
        if (maxPacketsPerBatch == 0) maxPacketsPerBatch = 8
        if (arqWindowSize == 0) arqWindowSize = 600
        if (arqInitialRTOSeconds == 0.0) arqInitialRTOSeconds = 1.0
        if (arqMaxRTOSeconds == 0.0) arqMaxRTOSeconds = 5.0
        if (arqControlInitialRTOSeconds == 0.0) arqControlInitialRTOSeconds = 0.5
        if (arqControlMaxRTOSeconds == 0.0) arqControlMaxRTOSeconds = 3.0
        if (arqMaxControlRetries == 0) arqMaxControlRetries = 400
        if (arqInactivityTimeoutSeconds == 0.0) arqInactivityTimeoutSeconds = 1800.0
        if (arqDataPacketTTLSeconds == 0.0) arqDataPacketTTLSeconds = 2400.0
        if (arqControlPacketTTLSeconds == 0.0) arqControlPacketTTLSeconds = 1200.0
        if (arqMaxDataRetries == 0) arqMaxDataRetries = 1200
        if (arqDataNackMaxGap == 0) arqDataNackMaxGap = 16
        if (arqDataNackInitialDelaySeconds == 0.0) arqDataNackInitialDelaySeconds = 0.1
        if (arqDataNackRepeatSeconds == 0.0) arqDataNackRepeatSeconds = 1.0
        if (arqTerminalDrainTimeoutSeconds == 0.0) arqTerminalDrainTimeoutSeconds = 120.0
        if (arqTerminalAckWaitTimeoutSeconds == 0.0) arqTerminalAckWaitTimeoutSeconds = 90.0
    }

    fun resetAdditionalSettingsToDefaults() {
        localDNSCacheMaxRecords = 10000
        localDNSCacheTTLSeconds = 14400.0
        localDNSPendingTimeoutSeconds = 300.0
        dnsResponseFragmentTimeoutSeconds = 60.0
        localDNSCachePersistToFile = true
        localDNSCacheFlushIntervalSeconds = 60.0
        resolverBalancingStrategy = 2
        packetDuplicationCount = 2
        setupPacketDuplicationCount = 2
        streamResolverFailoverResendThreshold = 2
        streamResolverFailoverCooldown = 2.5
        recheckInactiveServersEnabled = true
        autoDisableTimeoutServers = true
        autoDisableTimeoutWindowSeconds = 30.0
        baseEncodeData = false
        uploadCompressionType = 0
        downloadCompressionType = 0
        compressionMinSize = 120
        minUploadMTU = 38
        minDownloadMTU = 100
        maxUploadMTU = 150
        maxDownloadMTU = 500
        autoRemoveLowMTUServers = true
        mtuTestRetries = 2
        mtuTestTimeout = 2.0
        mtuTestParallelism = 16
        rxTxWorkers = 4
        tunnelProcessWorkers = 0
        tunnelPacketTimeoutSeconds = 10.0
        dispatcherIdlePollIntervalSeconds = 0.020
        rxChannelSize = 4096
        socksUDPAssociateReadTimeoutSeconds = 30.0
        clientTerminalStreamRetentionSeconds = 45.0
        clientCancelledSetupRetentionSeconds = 120.0
        sessionInitRetryBaseSeconds = 1.0
        sessionInitRetryStepSeconds = 1.0
        sessionInitRetryLinearAfter = 5
        sessionInitRetryMaxSeconds = 60.0
        sessionInitBusyRetryIntervalSeconds = 60.0
        sessionInitRacingCount = 3
        pingAggressiveIntervalSeconds = 0.100
        pingLazyIntervalSeconds = 0.750
        pingCooldownIntervalSeconds = 2.0
        pingColdIntervalSeconds = 15.0
        pingWarmThresholdSeconds = 8.0
        pingCoolThresholdSeconds = 20.0
        pingColdThresholdSeconds = 30.0
        maxPacketsPerBatch = 8
        arqWindowSize = 600
        arqInitialRTOSeconds = 1.0
        arqMaxRTOSeconds = 5.0
        arqControlInitialRTOSeconds = 0.5
        arqControlMaxRTOSeconds = 3.0
        arqMaxControlRetries = 400
        arqInactivityTimeoutSeconds = 1800.0
        arqDataPacketTTLSeconds = 2400.0
        arqControlPacketTTLSeconds = 1200.0
        arqMaxDataRetries = 1200
        arqDataNackMaxGap = 16
        arqDataNackInitialDelaySeconds = 0.1
        arqDataNackRepeatSeconds = 1.0
        arqTerminalDrainTimeoutSeconds = 120.0
        arqTerminalAckWaitTimeoutSeconds = 90.0
    }

    fun applyPreset(preset: String) {
        resetAdditionalSettingsToDefaults()
        if (preset == "mobile") {
            pingCooldownIntervalSeconds = 4.0
            pingColdIntervalSeconds = 30.0
            pingWarmThresholdSeconds = 16.0
            pingCoolThresholdSeconds = 40.0
            pingColdThresholdSeconds = 60.0
            packetDuplicationCount = 1
            setupPacketDuplicationCount = 2
            arqDataNackInitialDelaySeconds = 0.6
            localDNSCacheMaxRecords = 5000
        } else if (preset == "censored") {
            packetDuplicationCount = 4
            setupPacketDuplicationCount = 4
            pingAggressiveIntervalSeconds = 0.050
            pingLazyIntervalSeconds = 0.500
            minUploadMTU = 28
            minDownloadMTU = 60
            maxUploadMTU = 200
            maxDownloadMTU = 900
            arqInitialRTOSeconds = 2.0
            arqMaxDataRetries = 2400
            baseEncodeData = true
        } else if (preset == "throughput") {
            packetDuplicationCount = 1
            setupPacketDuplicationCount = 2
            resolverBalancingStrategy = 4
            uploadCompressionType = 1
            downloadCompressionType = 1
            minUploadMTU = 120
            maxUploadMTU = 150
            minDownloadMTU = 400
            maxDownloadMTU = 500
        }
    }

    override fun displayAddress(): String {
        return if (domains == null || domains.isBlank()) "MasterDnsVPN" else domains
    }

    override fun network(): String {
        return "tcp,udp"
    }

    override fun serialize(output: ByteBufferOutput) {
        output.writeInt(1)
        super.serialize(output)
        output.writeString(domains)
        output.writeInt(dataEncryptionMethod)
        output.writeString(encryptionKey)
        output.writeString(resolvers)
        output.writeInt(resolverBalancingStrategy)
        output.writeInt(packetDuplicationCount)
        output.writeInt(setupPacketDuplicationCount)
        output.writeInt(minUploadMTU)
        output.writeInt(minDownloadMTU)
        output.writeInt(maxUploadMTU)
        output.writeInt(maxDownloadMTU)
        output.writeInt(rxTxWorkers)
        output.writeInt(tunnelProcessWorkers)
        output.writeInt(maxPacketsPerBatch)
        output.writeInt(localDNSCacheMaxRecords)
        output.writeDouble(localDNSCacheTTLSeconds)
        output.writeDouble(localDNSPendingTimeoutSeconds)
        output.writeDouble(dnsResponseFragmentTimeoutSeconds)
        output.writeBoolean(localDNSCachePersistToFile)
        output.writeDouble(localDNSCacheFlushIntervalSeconds)
        output.writeInt(streamResolverFailoverResendThreshold)
        output.writeDouble(streamResolverFailoverCooldown)
        output.writeBoolean(recheckInactiveServersEnabled)
        output.writeBoolean(autoDisableTimeoutServers)
        output.writeDouble(autoDisableTimeoutWindowSeconds)
        output.writeBoolean(baseEncodeData)
        output.writeInt(uploadCompressionType)
        output.writeInt(downloadCompressionType)
        output.writeInt(compressionMinSize)
        output.writeBoolean(autoRemoveLowMTUServers)
        output.writeInt(mtuTestRetries)
        output.writeDouble(mtuTestTimeout)
        output.writeInt(mtuTestParallelism)
        output.writeDouble(tunnelPacketTimeoutSeconds)
        output.writeDouble(dispatcherIdlePollIntervalSeconds)
        output.writeInt(rxChannelSize)
        output.writeDouble(socksUDPAssociateReadTimeoutSeconds)
        output.writeDouble(clientTerminalStreamRetentionSeconds)
        output.writeDouble(clientCancelledSetupRetentionSeconds)
        output.writeDouble(sessionInitRetryBaseSeconds)
        output.writeDouble(sessionInitRetryStepSeconds)
        output.writeInt(sessionInitRetryLinearAfter)
        output.writeDouble(sessionInitRetryMaxSeconds)
        output.writeDouble(sessionInitBusyRetryIntervalSeconds)
        output.writeInt(sessionInitRacingCount)
        output.writeDouble(pingAggressiveIntervalSeconds)
        output.writeDouble(pingLazyIntervalSeconds)
        output.writeDouble(pingCooldownIntervalSeconds)
        output.writeDouble(pingColdIntervalSeconds)
        output.writeDouble(pingWarmThresholdSeconds)
        output.writeDouble(pingCoolThresholdSeconds)
        output.writeDouble(pingColdThresholdSeconds)
        output.writeInt(arqWindowSize)
        output.writeDouble(arqInitialRTOSeconds)
        output.writeDouble(arqMaxRTOSeconds)
        output.writeDouble(arqControlInitialRTOSeconds)
        output.writeDouble(arqControlMaxRTOSeconds)
        output.writeInt(arqMaxControlRetries)
        output.writeDouble(arqInactivityTimeoutSeconds)
        output.writeDouble(arqDataPacketTTLSeconds)
        output.writeDouble(arqControlPacketTTLSeconds)
        output.writeInt(arqMaxDataRetries)
        output.writeInt(arqDataNackMaxGap)
        output.writeDouble(arqDataNackInitialDelaySeconds)
        output.writeDouble(arqDataNackRepeatSeconds)
        output.writeDouble(arqTerminalDrainTimeoutSeconds)
        output.writeDouble(arqTerminalAckWaitTimeoutSeconds)
    }

    override fun deserialize(input: ByteBufferInput) {
        val version = input.readInt()
        super.deserialize(input)
        domains = input.readString() ?: ""
        dataEncryptionMethod = input.readInt()
        encryptionKey = input.readString() ?: ""
        resolvers = input.readString() ?: ""
        resolverBalancingStrategy = input.readInt()
        packetDuplicationCount = input.readInt()
        setupPacketDuplicationCount = input.readInt()
        minUploadMTU = input.readInt()
        minDownloadMTU = input.readInt()
        maxUploadMTU = input.readInt()
        maxDownloadMTU = input.readInt()
        rxTxWorkers = input.readInt()
        tunnelProcessWorkers = input.readInt()
        maxPacketsPerBatch = input.readInt()
        if (version >= 1) {
            localDNSCacheMaxRecords = input.readInt()
            localDNSCacheTTLSeconds = input.readDouble()
            localDNSPendingTimeoutSeconds = input.readDouble()
            dnsResponseFragmentTimeoutSeconds = input.readDouble()
            localDNSCachePersistToFile = input.readBoolean()
            localDNSCacheFlushIntervalSeconds = input.readDouble()
            streamResolverFailoverResendThreshold = input.readInt()
            streamResolverFailoverCooldown = input.readDouble()
            recheckInactiveServersEnabled = input.readBoolean()
            autoDisableTimeoutServers = input.readBoolean()
            autoDisableTimeoutWindowSeconds = input.readDouble()
            baseEncodeData = input.readBoolean()
            uploadCompressionType = input.readInt()
            downloadCompressionType = input.readInt()
            compressionMinSize = input.readInt()
            autoRemoveLowMTUServers = input.readBoolean()
            mtuTestRetries = input.readInt()
            mtuTestTimeout = input.readDouble()
            mtuTestParallelism = input.readInt()
            tunnelPacketTimeoutSeconds = input.readDouble()
            dispatcherIdlePollIntervalSeconds = input.readDouble()
            rxChannelSize = input.readInt()
            socksUDPAssociateReadTimeoutSeconds = input.readDouble()
            clientTerminalStreamRetentionSeconds = input.readDouble()
            clientCancelledSetupRetentionSeconds = input.readDouble()
            sessionInitRetryBaseSeconds = input.readDouble()
            sessionInitRetryStepSeconds = input.readDouble()
            sessionInitRetryLinearAfter = input.readInt()
            sessionInitRetryMaxSeconds = input.readDouble()
            sessionInitBusyRetryIntervalSeconds = input.readDouble()
            sessionInitRacingCount = input.readInt()
            pingAggressiveIntervalSeconds = input.readDouble()
            pingLazyIntervalSeconds = input.readDouble()
            pingCooldownIntervalSeconds = input.readDouble()
            pingColdIntervalSeconds = input.readDouble()
            pingWarmThresholdSeconds = input.readDouble()
            pingCoolThresholdSeconds = input.readDouble()
            pingColdThresholdSeconds = input.readDouble()
            arqWindowSize = input.readInt()
            arqInitialRTOSeconds = input.readDouble()
            arqMaxRTOSeconds = input.readDouble()
            arqControlInitialRTOSeconds = input.readDouble()
            arqControlMaxRTOSeconds = input.readDouble()
            arqMaxControlRetries = input.readInt()
            arqInactivityTimeoutSeconds = input.readDouble()
            arqDataPacketTTLSeconds = input.readDouble()
            arqControlPacketTTLSeconds = input.readDouble()
            arqMaxDataRetries = input.readInt()
            arqDataNackMaxGap = input.readInt()
            arqDataNackInitialDelaySeconds = input.readDouble()
            arqDataNackRepeatSeconds = input.readDouble()
            arqTerminalDrainTimeoutSeconds = input.readDouble()
            arqTerminalAckWaitTimeoutSeconds = input.readDouble()
        }
        initializeDefaultValues()
    }

    override fun clone(): MasterDnsVPNBean {
        return KryoConverters.deserialize(MasterDnsVPNBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<MasterDnsVPNBean> = object : CREATOR<MasterDnsVPNBean>() {
            override fun newInstance(): MasterDnsVPNBean = MasterDnsVPNBean()
            override fun newArray(size: Int): Array<MasterDnsVPNBean?> = arrayOfNulls(size)
        }
    }
}
