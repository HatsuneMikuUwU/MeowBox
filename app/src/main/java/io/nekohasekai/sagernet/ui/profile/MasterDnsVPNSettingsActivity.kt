package io.nekohasekai.sagernet.ui.profile

import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.masterdns.MasterDnsVPNBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.AppDialog
import io.nekohasekai.sagernet.ui.components.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.DialogOptionRow
import io.nekohasekai.sagernet.ui.components.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class MasterDnsVPNSettingsActivity : ProfileSettingsActivity<MasterDnsVPNBean>() {

    private var showPresetDialog by mutableStateOf(false)
    private var selectedPreset by mutableStateOf("stable")

    private val pbm = PreferenceBindingManager()
    private val additionalBindings = mutableListOf<PreferenceBinding>()

    private fun bind(type: Int, fieldName: String, additional: Boolean = false): PreferenceBinding {
        return pbm.add(PreferenceBinding(type, fieldName)).also {
            if (additional) additionalBindings.add(it)
        }
    }

    private val name = bind(Type.Text, "name")
    private val domains = bind(Type.Text, "domains")
    private val dataEncryptionMethod = bind(Type.TextToInt, "dataEncryptionMethod")
    private val encryptionKey = bind(Type.Text, "encryptionKey")
    private val resolvers = bind(Type.Text, "resolvers")

    private val localDNSCacheMaxRecords = bind(Type.TextToInt, "localDNSCacheMaxRecords", true)
    private val localDNSCacheTTLSeconds = bind(Type.TextToDouble, "localDNSCacheTTLSeconds", true)
    private val localDNSPendingTimeoutSeconds = bind(Type.TextToDouble, "localDNSPendingTimeoutSeconds", true)
    private val dnsResponseFragmentTimeoutSeconds = bind(Type.TextToDouble, "dnsResponseFragmentTimeoutSeconds", true)
    private val localDNSCachePersistToFile = bind(Type.Bool, "localDNSCachePersistToFile", true)
    private val localDNSCacheFlushIntervalSeconds = bind(Type.TextToDouble, "localDNSCacheFlushIntervalSeconds", true)
    private val resolverBalancingStrategy = bind(Type.TextToInt, "resolverBalancingStrategy", true)
    private val packetDuplicationCount = bind(Type.TextToInt, "packetDuplicationCount", true)
    private val setupPacketDuplicationCount = bind(Type.TextToInt, "setupPacketDuplicationCount", true)
    private val streamResolverFailoverResendThreshold = bind(Type.TextToInt, "streamResolverFailoverResendThreshold", true)
    private val streamResolverFailoverCooldown = bind(Type.TextToDouble, "streamResolverFailoverCooldown", true)
    private val recheckInactiveServersEnabled = bind(Type.Bool, "recheckInactiveServersEnabled", true)
    private val autoDisableTimeoutServers = bind(Type.Bool, "autoDisableTimeoutServers", true)
    private val autoDisableTimeoutWindowSeconds = bind(Type.TextToDouble, "autoDisableTimeoutWindowSeconds", true)
    private val baseEncodeData = bind(Type.Bool, "baseEncodeData", true)
    private val uploadCompressionType = bind(Type.TextToInt, "uploadCompressionType", true)
    private val downloadCompressionType = bind(Type.TextToInt, "downloadCompressionType", true)
    private val compressionMinSize = bind(Type.TextToInt, "compressionMinSize", true)
    private val minUploadMTU = bind(Type.TextToInt, "minUploadMTU", true)
    private val minDownloadMTU = bind(Type.TextToInt, "minDownloadMTU", true)
    private val maxUploadMTU = bind(Type.TextToInt, "maxUploadMTU", true)
    private val maxDownloadMTU = bind(Type.TextToInt, "maxDownloadMTU", true)
    private val autoRemoveLowMTUServers = bind(Type.Bool, "autoRemoveLowMTUServers", true)
    private val mtuTestRetries = bind(Type.TextToInt, "mtuTestRetries", true)
    private val mtuTestTimeout = bind(Type.TextToDouble, "mtuTestTimeout", true)
    private val mtuTestParallelism = bind(Type.TextToInt, "mtuTestParallelism", true)
    private val rxTxWorkers = bind(Type.TextToInt, "rxTxWorkers", true)
    private val tunnelProcessWorkers = bind(Type.TextToInt, "tunnelProcessWorkers", true)
    private val tunnelPacketTimeoutSeconds = bind(Type.TextToDouble, "tunnelPacketTimeoutSeconds", true)
    private val dispatcherIdlePollIntervalSeconds = bind(Type.TextToDouble, "dispatcherIdlePollIntervalSeconds", true)
    private val rxChannelSize = bind(Type.TextToInt, "rxChannelSize", true)
    private val socksUDPAssociateReadTimeoutSeconds = bind(Type.TextToDouble, "socksUDPAssociateReadTimeoutSeconds", true)
    private val clientTerminalStreamRetentionSeconds = bind(Type.TextToDouble, "clientTerminalStreamRetentionSeconds", true)
    private val clientCancelledSetupRetentionSeconds = bind(Type.TextToDouble, "clientCancelledSetupRetentionSeconds", true)
    private val sessionInitRetryBaseSeconds = bind(Type.TextToDouble, "sessionInitRetryBaseSeconds", true)
    private val sessionInitRetryStepSeconds = bind(Type.TextToDouble, "sessionInitRetryStepSeconds", true)
    private val sessionInitRetryLinearAfter = bind(Type.TextToInt, "sessionInitRetryLinearAfter", true)
    private val sessionInitRetryMaxSeconds = bind(Type.TextToDouble, "sessionInitRetryMaxSeconds", true)
    private val sessionInitBusyRetryIntervalSeconds = bind(Type.TextToDouble, "sessionInitBusyRetryIntervalSeconds", true)
    private val sessionInitRacingCount = bind(Type.TextToInt, "sessionInitRacingCount", true)
    private val pingAggressiveIntervalSeconds = bind(Type.TextToDouble, "pingAggressiveIntervalSeconds", true)
    private val pingLazyIntervalSeconds = bind(Type.TextToDouble, "pingLazyIntervalSeconds", true)
    private val pingCooldownIntervalSeconds = bind(Type.TextToDouble, "pingCooldownIntervalSeconds", true)
    private val pingColdIntervalSeconds = bind(Type.TextToDouble, "pingColdIntervalSeconds", true)
    private val pingWarmThresholdSeconds = bind(Type.TextToDouble, "pingWarmThresholdSeconds", true)
    private val pingCoolThresholdSeconds = bind(Type.TextToDouble, "pingCoolThresholdSeconds", true)
    private val pingColdThresholdSeconds = bind(Type.TextToDouble, "pingColdThresholdSeconds", true)
    private val maxPacketsPerBatch = bind(Type.TextToInt, "maxPacketsPerBatch", true)
    private val arqWindowSize = bind(Type.TextToInt, "arqWindowSize", true)
    private val arqInitialRTOSeconds = bind(Type.TextToDouble, "arqInitialRTOSeconds", true)
    private val arqMaxRTOSeconds = bind(Type.TextToDouble, "arqMaxRTOSeconds", true)
    private val arqControlInitialRTOSeconds = bind(Type.TextToDouble, "arqControlInitialRTOSeconds", true)
    private val arqControlMaxRTOSeconds = bind(Type.TextToDouble, "arqControlMaxRTOSeconds", true)
    private val arqMaxControlRetries = bind(Type.TextToInt, "arqMaxControlRetries", true)
    private val arqInactivityTimeoutSeconds = bind(Type.TextToDouble, "arqInactivityTimeoutSeconds", true)
    private val arqDataPacketTTLSeconds = bind(Type.TextToDouble, "arqDataPacketTTLSeconds", true)
    private val arqControlPacketTTLSeconds = bind(Type.TextToDouble, "arqControlPacketTTLSeconds", true)
    private val arqMaxDataRetries = bind(Type.TextToInt, "arqMaxDataRetries", true)
    private val arqDataNackMaxGap = bind(Type.TextToInt, "arqDataNackMaxGap", true)
    private val arqDataNackInitialDelaySeconds = bind(Type.TextToDouble, "arqDataNackInitialDelaySeconds", true)
    private val arqDataNackRepeatSeconds = bind(Type.TextToDouble, "arqDataNackRepeatSeconds", true)
    private val arqTerminalDrainTimeoutSeconds = bind(Type.TextToDouble, "arqTerminalDrainTimeoutSeconds", true)
    private val arqTerminalAckWaitTimeoutSeconds = bind(Type.TextToDouble, "arqTerminalAckWaitTimeoutSeconds", true)

    private val importResolvers = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val text = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: return@registerForActivityResult
            DataStore.profileCacheStore.putString("resolvers", text)
        }
    }

    override fun createEntity() = MasterDnsVPNBean().applyDefaultValues()

    override fun MasterDnsVPNBean.init() {
        initializeDefaultValues()
        pbm.writeToCacheAll(this)
    }

    override fun MasterDnsVPNBean.serialize() {
        pbm.fromCacheAll(this)
        initializeDefaultValues()
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.MasterDnsVPN
    override val passwordKeys: Set<String> = setOf("encryptionKey")

    override fun onPreferenceAction(key: String, store: ComposePreferenceStore) {
        when (key) {
            "preset" -> showPresetDialog = true
            "importResolvers" -> importResolvers.launch(arrayOf("text/*", "application/octet-stream", "*/*"))
        }
    }

    @Composable
    override fun ProfileSettingsContent(store: ComposePreferenceStore) {
        super.ProfileSettingsContent(store)
        if (showPresetDialog) {
            val presets = listOf(
                "stable" to stringResource(R.string.masterdnsvpn_preset_default),
                "mobile" to stringResource(R.string.masterdnsvpn_preset_mobile),
                "censored" to stringResource(R.string.masterdnsvpn_preset_censored),
                "throughput" to stringResource(R.string.masterdnsvpn_preset_speed),
            )
            AppDialog(
                icon = Icons.Rounded.Tune,
                title = stringResource(R.string.masterdnsvpn_preset),
                onDismiss = { showPresetDialog = false },
                confirmButton = {
                    TextButton(onClick = { showPresetDialog = false }) {
                        Text(stringResource(android.R.string.cancel))
                    }
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        presets.forEach { (presetKey, label) ->
                            DialogOptionRow(
                                label = label,
                                selected = selectedPreset == presetKey,
                                onClick = {
                                    selectedPreset = presetKey
                                    val bean = MasterDnsVPNBean().applyDefaultValues()
                                    bean.applyPreset(presetKey)
                                    additionalBindings.forEach {
                                        it.bean = bean
                                        it.writeToCache()
                                    }
                                    showPresetDialog = false
                                },
                            )
                        }
                    }
                },
            )
        }
    }
}
