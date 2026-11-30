@file:Suppress("DEPRECATION")

package io.nekohasekai.sagernet.ui.components

import android.content.Intent
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallSplit
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ui.profile.ConfigEditActivity
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.rounded.AvTimer
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CallMade
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.DeviceHub
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Domain
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Http
import androidx.compose.material.icons.rounded.Https
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.SettingsInputComponent
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShortText
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Stream
import androidx.compose.material.icons.rounded.Subject
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Traffic
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.Edit

sealed interface PrefText {
    data class Res(@StringRes val id: Int) : PrefText
    data class Literal(val value: String) : PrefText

    @Composable
    fun resolve(): String = when (this) {
        is Res -> stringResource(id)
        is Literal -> value
    }
}

enum class PrefFieldType {
    SWITCH, EDIT_TEXT, LIST, CONFIG, ACTION
}

data class PrefFieldSpec(
    val type: PrefFieldType,
    val key: String,
    val title: PrefText,
    val icon: ImageVector = Icons.Rounded.Tune,
    val summary: PrefText? = null,
    val defaultValue: String = "",
    @ArrayRes val entriesRes: Int? = null,
    @ArrayRes val entryValuesRes: Int? = null,
    val dependency: String? = null,
    val dialogMessage: PrefText? = null,
    val showPluginPlaceholders: Boolean = false,
)

data class PrefSectionSpec(
    val key: String? = null,
    val title: PrefText? = null,
    val items: List<PrefFieldSpec>,
)

@Composable
fun ProtocolPreferenceComposeScreen(
    sections: List<PrefSectionSpec>,
    store: ComposePreferenceStore,
    passwordKeys: Set<String> = emptySet(),
    isKeyVisible: (String, ComposePreferenceStore) -> Boolean = { _, _ -> true },
    isKeyEnabled: (String, ComposePreferenceStore) -> Boolean = { _, _ -> true },
    resolveTitleRes: (String, ComposePreferenceStore) -> Int? = { _, _ -> null },
    resolveListOptions: (String, ComposePreferenceStore) -> Pair<List<String>, List<String>>? = { _, _ -> null },
    onAction: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    @Suppress("UNUSED_VARIABLE")
    val revision = store.revision

    val listState = LocalEditorListState.current ?: rememberLazyListState()
    val contentPadding = LocalEditorContentPadding.current ?: PaddingValues(vertical = 8.dp)

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        sections.forEachIndexed { secIdx, section ->
            val sectionVisible = section.key == null || isKeyVisible(section.key, store)
            val visibleItems = if (sectionVisible) {
                section.items.filter { item ->
                    (item.key.isBlank() || isKeyVisible(item.key, store)) &&
                        (item.dependency.isNullOrBlank() || store.getBoolean(item.dependency, false)) &&
                        (item.key.isBlank() || isKeyEnabled(item.key, store))
                }
            } else emptyList()

            if (visibleItems.isNotEmpty()) {
                item(key = "${secIdx}_${section.key ?: visibleItems.first().key}") {
                    val headerTitle = section.title?.resolve() ?: stringResource(R.string.profile_config)
                    PrefCategory(title = headerTitle) {
                        visibleItems.forEachIndexed { idx, item ->
                            val pos = when {
                                visibleItems.size == 1 -> ExpressiveGroupPosition.SINGLE
                                idx == 0 -> ExpressiveGroupPosition.TOP
                                idx == visibleItems.lastIndex -> ExpressiveGroupPosition.BOTTOM
                                else -> ExpressiveGroupPosition.MIDDLE
                            }
                            val enabled = (item.dependency.isNullOrBlank() || store.getBoolean(item.dependency, false)) &&
                                (item.key.isBlank() || isKeyEnabled(item.key, store))
                            val overrideTitleRes = if (item.key.isBlank()) null else resolveTitleRes(item.key, store)
                            val titleStr = overrideTitleRes?.let { stringResource(it) } ?: item.title.resolve()
                            val summaryStr = item.summary?.resolve()

                            when (item.type) {
                                PrefFieldType.SWITCH -> {
                                    val def = item.defaultValue.equals("true", ignoreCase = true)
                                    PrefSwitchRow(
                                        title = titleStr,
                                        summary = summaryStr,
                                        icon = item.icon,
                                        checked = store.getBoolean(item.key, def),
                                        onCheckedChange = { store.putBoolean(item.key, it) },
                                        enabled = enabled,
                                        position = pos,
                                    )
                                }
                                PrefFieldType.ACTION -> {
                                    PrefActionRow(
                                        title = titleStr,
                                        summary = summaryStr,
                                        icon = item.icon,
                                        enabled = enabled,
                                        position = pos,
                                        onClick = { onAction(item.key) },
                                    )
                                }
                                PrefFieldType.CONFIG -> {
                                    val value = store.getString(item.key, item.defaultValue)
                                    PrefActionRow(
                                        title = titleStr,
                                        summary = if (value.isBlank()) stringResource(R.string.not_set) else if (value.trimStart().let { it.startsWith("{") || it.startsWith("[") }) "JSON (${value.lines().size} lines)" else "${value.lines().size} lines",
                                        icon = item.icon,
                                        enabled = enabled,
                                        position = pos,
                                        onClick = {
                                            context.startActivity(
                                                Intent(context, ConfigEditActivity::class.java).apply {
                                                    putExtra("key", item.key)
                                                    if (item.showPluginPlaceholders) {
                                                        putExtra("showPluginPlaceholders", true)
                                                        putExtra("title", titleStr)
                                                    }
                                                }
                                            )
                                        },
                                    )
                                }
                                PrefFieldType.LIST -> {
                                    val dynamicOptions = if (item.key.isBlank()) null else resolveListOptions(item.key, store)
                                    val entries = dynamicOptions?.first ?: item.entriesRes?.let { stringArrayResource(it).toList() } ?: emptyList()
                                    val values = dynamicOptions?.second ?: item.entryValuesRes?.let { stringArrayResource(it).toList() } ?: entries
                                    StoreListPrefRaw(
                                        store = store,
                                        key = item.key,
                                        title = titleStr,
                                        entries = entries,
                                        entryValues = values,
                                        defaultValue = item.defaultValue,
                                        icon = item.icon,
                                        enabled = enabled,
                                        position = pos,
                                        emptyMessage = item.dialogMessage?.resolve(),
                                    )
                                }
                                PrefFieldType.EDIT_TEXT -> {
                                    val isPassword = item.key in passwordKeys ||
                                        item.key.contains("Password", ignoreCase = true) ||
                                        item.key.contains("PrivateKey", ignoreCase = true)
                                    val isNumber = item.key.endsWith("Port", ignoreCase = true) ||
                                        item.key.endsWith("MTU", ignoreCase = true) ||
                                        item.key.contains("Mbps", ignoreCase = true) ||
                                        item.key.contains("Concurrency", ignoreCase = true)
                                    val isMultiline = item.key.contains("Certificate", ignoreCase = true) ||
                                        item.key.contains("Headers", ignoreCase = true) ||
                                        item.key.contains("PrivateKey", ignoreCase = true) ||
                                        item.key.contains("Config", ignoreCase = true) ||
                                        item.key.equals("commandArgs", ignoreCase = true) ||
                                        item.key.equals("environment", ignoreCase = true) ||
                                        item.key.equals("extraPaths", ignoreCase = true) ||
                                        item.key.equals("resolvers", ignoreCase = true) ||
                                        item.key.equals("domains", ignoreCase = true) ||
                                        item.key.equals("cliStrategy", ignoreCase = true)
                                    val dialogMsgStr = item.dialogMessage?.resolve()

                                    PureComposeEditTextRow(
                                        store = store,
                                        key = item.key,
                                        title = titleStr,
                                        dialogMessage = dialogMsgStr,
                                        defaultValue = item.defaultValue,
                                        icon = item.icon,
                                        isPassword = isPassword,
                                        isNumber = isNumber,
                                        multiline = isMultiline,
                                        enabled = enabled,
                                        position = pos,
                                        showPluginPlaceholders = item.showPluginPlaceholders,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PureComposeEditTextRow(
    store: ComposePreferenceStore,
    key: String,
    title: String,
    dialogMessage: String? = null,
    defaultValue: String,
    icon: ImageVector?,
    isPassword: Boolean,
    isNumber: Boolean,
    multiline: Boolean,
    enabled: Boolean,
    position: ExpressiveGroupPosition,
    showPluginPlaceholders: Boolean = false,
) {
    val currentValue = store.getString(key, defaultValue)
    var showDialog by remember { mutableStateOf(false) }

    val displaySummary = when {
        currentValue.isBlank() -> stringResource(R.string.not_set)
        isPassword -> "•".repeat(currentValue.length.coerceAtMost(16))
        else -> currentValue.lineSequence().firstOrNull { it.isNotBlank() } ?: currentValue
    }

    PrefActionRow(
        title = title,
        summary = displaySummary,
        icon = icon,
        enabled = enabled,
        position = position,
        onClick = { showDialog = true },
    )

    if (showDialog) {
        var draft by remember(currentValue) { mutableStateOf(currentValue) }
        var showPlaceholdersDialog by remember { mutableStateOf(false) }
        AppDialog(
            icon = icon ?: Icons.Rounded.Edit,
            title = title,
            onDismiss = { showDialog = false },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val resolvedDialogMessage = dialogMessage?.takeIf { it.isNotBlank() } ?: resolvePreferenceHelpText(key)
                    if (!resolvedDialogMessage.isNullOrBlank()) {
                        Text(
                            text = resolvedDialogMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = !multiline,
                        minLines = if (multiline) 4 else 1,
                        maxLines = if (multiline) 8 else 1,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = when {
                                isNumber -> KeyboardType.Number
                                isPassword -> KeyboardType.Password
                                else -> KeyboardType.Text
                            }
                        ),
                    )
                    if (showPluginPlaceholders) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(onClick = hapticClick { showPlaceholdersDialog = true }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                    contentDescription = null,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.custom_plugin_placeholder_reference))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                DialogConfirmButton(label = stringResource(android.R.string.ok)) {
                    store.putString(key, draft)
                    showDialog = false
                }
            },
            dismissButton = {
                DialogCancelButton(label = stringResource(android.R.string.cancel)) {
                    showDialog = false
                }
            },
        )
        if (showPlaceholdersDialog) {
            CustomPluginPlaceholderReferenceDialog(
                includeConfigPlaceholder = true,
                onDismiss = { showPlaceholdersDialog = false },
                onInsert = { token ->
                    draft += token
                    showPlaceholdersDialog = false
                },
            )
        }
    }
}

object ProtocolPreferenceSchemas {
    val AnyTLS: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "password", title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "idleSessionCheckInterval", title = PrefText.Literal("Idle Session Check Interval"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "idleSessionTimeout", title = PrefText.Literal("Idle Session Timeout"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "minIdleSession", title = PrefText.Literal("Min Idle Session"), icon = Icons.Rounded.Stream, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientMetadata", title = PrefText.Literal("Client Metadata"), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.security_settings),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "sni", title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "disableSNI", title = PrefText.Res(R.string.tuic_disable_sni), icon = Icons.Rounded.VisibilityOff, summary = PrefText.Res(R.string.pref_sum_disable_sni), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "alpn", title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certificates", title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientCert", title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientKey", title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certPublicKeySha256", title = PrefText.Literal("Public Key SHA-256 Pin"), icon = Icons.Rounded.PushPin, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certificateSha256", title = PrefText.Literal("Certificate SHA-256 Pin"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "allowInsecure", title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_allow_insecure), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.tls_camouflage_settings),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.LIST, key = "utlsFingerprint", title = PrefText.Res(R.string.utls_fingerprint), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = R.array.utls_fingerprint_entry, entryValuesRes = R.array.utls_fingerprint_entry, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "realityPubKey", title = PrefText.Literal("Reality Public Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "realityShortId", title = PrefText.Literal("Reality ShortId"), icon = Icons.Rounded.ShortText, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "echConfig", title = PrefText.Res(R.string.ech_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "echQueryServerName", title = PrefText.Literal("ECH Query Server Name"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "tlsFragment", title = PrefText.Literal("TLS Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tlsFragmentFallbackDelay", title = PrefText.Literal("TLS Fragment Fallback Delay"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = "tlsFragment"),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "tlsRecordFragment", title = PrefText.Literal("TLS Record Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_record_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tlsSpoof", title = PrefText.Literal("TLS Spoof"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_tls_spoof)),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tlsSpoofMethod", title = PrefText.Literal("TLS Spoof Method"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Config: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "profileName", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "isOutboundOnly", title = PrefText.Res(R.string.is_outbound_only), icon = Icons.Rounded.CallMade, summary = PrefText.Res(R.string.pref_sum_is_outbound_only), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.CONFIG, key = "serverConfig", title = PrefText.Res(R.string.custom_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Hysteria: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "profileName", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "protocolVersion", title = PrefText.Res(R.string.protocol_version), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "2", entriesRes = R.array.hysteria_version, entryValuesRes = R.array.hysteria_version, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPorts", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.Dialpad, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverObfs", title = PrefText.Res(R.string.hysteria_obfs), icon = Icons.Rounded.BlurOn, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "serverAuthType", title = PrefText.Res(R.string.hysteria_auth_type), icon = Icons.Rounded.AdminPanelSettings, summary = null, defaultValue = "", entriesRes = R.array.hysteria_auth_type, entryValuesRes = R.array.int_array_3, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPassword", title = PrefText.Res(R.string.hysteria_auth_payload), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "serverProtocol", title = PrefText.Res(R.string.protocol), icon = Icons.Rounded.Http, summary = null, defaultValue = "https", entriesRes = R.array.hysteria_protocol, entryValuesRes = R.array.int_array_3, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverSNI", title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverALPN", title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverCertificates", title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "serverAllowInsecure", title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.allow_insecure_sum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverUploadSpeed", title = PrefText.Res(R.string.hysteria_upload_mbps), icon = Icons.Rounded.Upload, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverDownloadSpeed", title = PrefText.Res(R.string.hysteria_download_mbps), icon = Icons.Rounded.Download, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverStreamReceiveWindow", title = PrefText.Res(R.string.hysteria_stream_receive_window), icon = Icons.Rounded.ViewStream, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverConnectionReceiveWindow", title = PrefText.Res(R.string.hysteria_connection_receive_window), icon = Icons.Rounded.SettingsEthernet, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "serverDisableMtuDiscovery", title = PrefText.Res(R.string.hysteria_disable_mtu_discovery), icon = Icons.Rounded.DoNotDisturbOn, summary = PrefText.Res(R.string.pref_sum_disable_mtu_discovery), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "hopInterval", title = PrefText.Res(R.string.hop_interval), icon = Icons.Rounded.AvTimer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "disableSNI", title = PrefText.Res(R.string.tuic_disable_sni), icon = Icons.Rounded.VisibilityOff, summary = PrefText.Res(R.string.pref_sum_disable_sni), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "bbrProfile", title = PrefText.Literal("BBR Profile"), icon = Icons.Rounded.Speed, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_bbr_profile)),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientCert", title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_pem_cert)),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientKey", title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_pem_key)),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certPublicKeySha256", title = PrefText.Literal("Public Key SHA-256"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certificateSha256", title = PrefText.Literal("Certificate SHA-256"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "enableECH", title = PrefText.Literal("Enable ECH"), icon = Icons.Rounded.EnhancedEncryption, summary = PrefText.Res(R.string.pref_sum_enable_ech), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "echConfig", title = PrefText.Res(R.string.ech_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = "enableECH"),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "echQueryServerName", title = PrefText.Literal("ECH Query Server Name"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = "enableECH"),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "idleTimeout", title = PrefText.Literal("QUIC Idle Timeout"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_quic_idle_timeout)),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "keepAlivePeriod", title = PrefText.Literal("QUIC Keep-Alive Period"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "initialPacketSize", title = PrefText.Literal("QUIC Initial Packet Size"), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "maxConcurrentStreams", title = PrefText.Literal("QUIC Max Concurrent Streams"), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "hopIntervalMax", title = PrefText.Literal("Port Hopping Max Interval"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_quic_idle_timeout)),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "disableChromeParrot", title = PrefText.Literal("Disable Chrome Parrot"), icon = Icons.Rounded.Shield, summary = PrefText.Res(R.string.pref_sum_hysteria_disable_chrome_parrot), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Juicity: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "profileName", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverUserId", title = PrefText.Res(R.string.uuid), icon = Icons.Rounded.Fingerprint, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPassword", title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverSNI", title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPinnedCertChainSha256", title = PrefText.Res(R.string.pinned_certchain_sha256), icon = Icons.Rounded.PushPin, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "serverAllowInsecure", title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_allow_insecure), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Mieru: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "profileName", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "serverProtocol", title = PrefText.Res(R.string.protocol), icon = Icons.Rounded.Http, summary = null, defaultValue = "TCP", entriesRes = R.array.mieru_protocol, entryValuesRes = R.array.mieru_protocol, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverUsername", title = PrefText.Res(R.string.username), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPassword", title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverMTU", title = PrefText.Res(R.string.mtu), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "trafficPattern", title = PrefText.Literal("Traffic Pattern"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Naive: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "profileName", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverUsername", title = PrefText.Res(R.string.username_opt), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPassword", title = PrefText.Res(R.string.password_opt), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "serverProtocol", title = PrefText.Res(R.string.protocol), icon = Icons.Rounded.Http, summary = null, defaultValue = "https", entriesRes = R.array.naive_proto_entry, entryValuesRes = R.array.naive_proto_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverHeaders", title = PrefText.Res(R.string.extra_headers), icon = Icons.Rounded.ListAlt, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverSNI", title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverCertificates", title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverInsecureConcurrency", title = PrefText.Res(R.string.naive_insecure_concurrency), icon = Icons.Rounded.Speed, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "noPostQuantum", title = PrefText.Literal("Disable Post-Quantum"), icon = Icons.Rounded.Shield, summary = PrefText.Res(R.string.pref_sum_no_post_quantum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "idleTimeout", title = PrefText.Literal("Idle Timeout (s)"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tunnelTimeout", title = PrefText.Literal("Tunnel Timeout (s)"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("sing-box server"),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "sUoT", title = PrefText.Literal("UDP over TCP"), icon = Icons.Rounded.SwapVert, summary = PrefText.Res(R.string.pref_sum_uot), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Shadowsocks: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "method", title = PrefText.Res(R.string.enc_method), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = R.array.ss_enc_method_value, entryValuesRes = R.array.ss_enc_method_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "password", title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.plugin),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.LIST, key = "pluginName", title = PrefText.Res(R.string.plugin), icon = Icons.Rounded.Extension, summary = null, defaultValue = "", entriesRes = R.array.box_shadowsocks_plugins, entryValuesRes = R.array.box_shadowsocks_plugins, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "pluginConfig", title = PrefText.Res(R.string.plugin_configure), icon = Icons.Rounded.Build, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("sing-box server"),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "sUoT", title = PrefText.Literal("UDP over TCP"), icon = Icons.Rounded.SwapVert, summary = PrefText.Res(R.string.pref_sum_uot), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = "serverMuxCategory",
            title = PrefText.Res(R.string.mux_preference),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "enableMux", title = PrefText.Res(R.string.enable_mux), icon = Icons.Rounded.CallSplit, summary = PrefText.Res(R.string.mux_sum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "muxType", title = PrefText.Res(R.string.mux_type), icon = Icons.Rounded.Category, summary = null, defaultValue = "0", entriesRes = R.array.mux_type, entryValuesRes = R.array.int_array_3, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "muxMode", title = PrefText.Res(R.string.mux_mode), icon = Icons.AutoMirrored.Rounded.AltRoute, summary = null, defaultValue = "0", entriesRes = R.array.mux_mode, entryValuesRes = R.array.int_array_2, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "muxConcurrency", title = PrefText.Res(R.string.mux_concurrency), icon = Icons.Rounded.GridView, summary = null, defaultValue = "8", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "muxMaxConnections", title = PrefText.Res(R.string.mux_max_connections), icon = Icons.Rounded.DeviceHub, summary = null, defaultValue = "4", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "muxMinStreams", title = PrefText.Res(R.string.mux_min_streams), icon = Icons.Rounded.Stream, summary = null, defaultValue = "4", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "muxPadding", title = PrefText.Res(R.string.padding), icon = Icons.Rounded.SpaceBar, summary = PrefText.Res(R.string.pref_sum_mux_padding), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "muxBrutal", title = PrefText.Res(R.string.mux_brutal), icon = Icons.Rounded.FlashOn, summary = PrefText.Res(R.string.pref_sum_mux_brutal), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "muxBrutalUpMbps", title = PrefText.Res(R.string.mux_brutal_up_mbps), icon = Icons.Rounded.Upload, summary = null, defaultValue = "100", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "muxBrutalDownMbps", title = PrefText.Res(R.string.mux_brutal_down_mbps), icon = Icons.Rounded.Download, summary = null, defaultValue = "100", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val ShadowsocksR: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "profileName", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "serverMethod", title = PrefText.Res(R.string.enc_method), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = R.array.ssr_enc_method_value, entryValuesRes = R.array.ssr_enc_method_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPassword", title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "serverProtocol", title = PrefText.Res(R.string.protocol), icon = Icons.Rounded.Http, summary = null, defaultValue = "", entriesRes = R.array.ssr_protocol_value, entryValuesRes = R.array.ssr_protocol_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverProtocolParam", title = PrefText.Res(R.string.protocol_param), icon = Icons.Rounded.Subject, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "serverObfs", title = PrefText.Res(R.string.obfs), icon = Icons.Rounded.BlurOn, summary = null, defaultValue = "", entriesRes = R.array.ssr_obfs_value, entryValuesRes = R.array.ssr_obfs_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverObfsParam", title = PrefText.Res(R.string.obfs_param), icon = Icons.Rounded.Notes, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val ShadowTLS: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "version", title = PrefText.Res(R.string.protocol_version), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "", entriesRes = R.array.shadowtls_version_value, entryValuesRes = R.array.shadowtls_version_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "password", title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = "serverSecurityCategory",
            title = PrefText.Res(R.string.security_settings),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "sni", title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "alpn", title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certificates", title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "allowInsecure", title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.allow_insecure_sum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "utlsFingerprint", title = PrefText.Res(R.string.utls_fingerprint), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = R.array.utls_fingerprint_entry, entryValuesRes = R.array.utls_fingerprint_entry, dependency = null),
            ),
        ),
    )

    val Snell: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "psk", title = PrefText.Res(R.string.snell_psk), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "userKey", title = PrefText.Res(R.string.snell_userkey), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "version", title = PrefText.Res(R.string.snell_version), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "4", entriesRes = R.array.snell_versions_entry, entryValuesRes = R.array.snell_versions_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "network", title = PrefText.Res(R.string.snell_network), icon = Icons.Rounded.Lan, summary = null, defaultValue = "", entriesRes = R.array.snell_network_entry, entryValuesRes = R.array.snell_network_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "obfsMode", title = PrefText.Res(R.string.snell_obfs_mode), icon = Icons.Rounded.BlurOn, summary = null, defaultValue = "", entriesRes = R.array.snell_obfs_modes_entry, entryValuesRes = R.array.snell_obfs_modes_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "obfsHost", title = PrefText.Res(R.string.snell_obfs_host), icon = Icons.Rounded.Domain, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "mode", title = PrefText.Res(R.string.snell_mode), icon = Icons.Rounded.Tune, summary = null, defaultValue = "default", entriesRes = R.array.snell_v6_modes_entry, entryValuesRes = R.array.snell_v6_modes_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "reuse", title = PrefText.Res(R.string.snell_reuse), icon = Icons.Rounded.Repeat, summary = PrefText.Res(R.string.snell_reuse_summary), defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Socks: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "profileName", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.LIST, key = "serverProtocol", title = PrefText.Res(R.string.app_version), icon = Icons.Rounded.Http, summary = null, defaultValue = "2", entriesRes = R.array.socks_versions, entryValuesRes = R.array.int_array_3, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverUsername", title = PrefText.Res(R.string.username_opt), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPassword", title = PrefText.Res(R.string.password_opt), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("sing-box server"),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "sUoT", title = PrefText.Literal("UDP over TCP"), icon = Icons.Rounded.SwapVert, summary = PrefText.Res(R.string.pref_sum_uot), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val SSH: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "profileName", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverUsername", title = PrefText.Res(R.string.username), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "serverAuthType", title = PrefText.Res(R.string.hysteria_auth_type), icon = Icons.Rounded.AdminPanelSettings, summary = null, defaultValue = "", entriesRes = R.array.ssh_auth_type, entryValuesRes = R.array.int_array_3, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPassword", title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPrivateKey", title = PrefText.Res(R.string.ssh_private_key), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPassword1", title = PrefText.Res(R.string.ssh_private_key_passphrase), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverCertificates", title = PrefText.Res(R.string.ssh_public_key), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val StandardV2Ray: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "username", title = PrefText.Res(R.string.username_opt), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "password", title = PrefText.Res(R.string.password_opt), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "httpVersion", title = PrefText.Literal("HTTP Version"), icon = Icons.Rounded.Traffic, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_http_version)),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "disableVersionFallback", title = PrefText.Literal("Disable Version Fallback"), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_disable_version_fallback), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "uuid", title = PrefText.Res(R.string.uuid), icon = Icons.Rounded.Fingerprint, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "alterId", title = PrefText.Res(R.string.alter_id), icon = Icons.Rounded.Tag, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "authenticatedLength", title = PrefText.Literal("Authenticated Length"), icon = Icons.Rounded.Shield, summary = PrefText.Res(R.string.pref_sum_authenticated_length), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "encryption", title = PrefText.Res(R.string.encryption), icon = Icons.Rounded.EnhancedEncryption, summary = null, defaultValue = "", entriesRes = R.array.vmess_encryption_value, entryValuesRes = R.array.vmess_encryption_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "vlessEncryption", title = PrefText.Res(R.string.vless_encryption), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "packetEncoding", title = PrefText.Res(R.string.packet_encoding), icon = Icons.Rounded.Inventory2, summary = null, defaultValue = "", entriesRes = R.array.packet_encoding_entry, entryValuesRes = R.array.int_array_3, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "type", title = PrefText.Res(R.string.network), icon = Icons.Rounded.Hub, summary = null, defaultValue = "", entriesRes = R.array.networks_value, entryValuesRes = R.array.networks_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "host", title = PrefText.Res(R.string.http_host), icon = Icons.Rounded.Language, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "path", title = PrefText.Res(R.string.http_path), icon = Icons.Rounded.Route, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "headerType", title = PrefText.Res(R.string.kcp_header_type), icon = Icons.Rounded.ViewAgenda, summary = null, defaultValue = "none", entriesRes = R.array.kcp_headers_value, entryValuesRes = R.array.kcp_headers_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "kcpCwndMultiplier", title = PrefText.Res(R.string.kcp_cwnd_multiplier), icon = Icons.Rounded.Speed, summary = null, defaultValue = "20", entriesRes = R.array.kcp_cwnd_multiplier_entry, entryValuesRes = R.array.kcp_cwnd_multiplier_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "mKcpSeed", title = PrefText.Res(R.string.kcp_seed), icon = Icons.Rounded.Grain, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "kcpMtu", title = PrefText.Res(R.string.kcp_mtu), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "kcpTti", title = PrefText.Res(R.string.kcp_tti), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "security", title = PrefText.Res(R.string.security), icon = Icons.Rounded.Security, summary = null, defaultValue = "", entriesRes = R.array.transport_layer_encryption_value, entryValuesRes = R.array.transport_layer_encryption_value, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = "serverWsCategory",
            title = PrefText.Res(R.string.cag_ws),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "wsMaxEarlyData", title = PrefText.Res(R.string.ws_max_early_data), icon = Icons.Rounded.Bolt, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "earlyDataHeaderName", title = PrefText.Res(R.string.early_data_header_name), icon = Icons.Rounded.Title, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = "serverXhttpCategory",
            title = PrefText.Res(R.string.xhttp_settings),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.LIST, key = "xhttpMode", title = PrefText.Res(R.string.xhttp_mode), icon = Icons.Rounded.Tune, summary = null, defaultValue = "auto", entriesRes = R.array.xhttp_mode_entry, entryValuesRes = R.array.xhttp_mode_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "xhttpExtra", title = PrefText.Res(R.string.xhttp_extra), icon = Icons.Rounded.DataObject, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = "serverSecurityCategory",
            title = PrefText.Res(R.string.security_settings),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "sni", title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "alpn", title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certificates", title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "disableSNI", title = PrefText.Res(R.string.tuic_disable_sni), icon = Icons.Rounded.VisibilityOff, summary = PrefText.Res(R.string.pref_sum_disable_sni), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientCert", title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientKey", title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certPublicKeySha256", title = PrefText.Literal("Public Key SHA-256 Pin"), icon = Icons.Rounded.PushPin, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certificateSha256", title = PrefText.Literal("Certificate SHA-256 Pin"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "allowInsecure", title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.allow_insecure_sum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = "serverTlsCamouflageCategory",
            title = PrefText.Res(R.string.tls_camouflage_settings),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.LIST, key = "utlsFingerprint", title = PrefText.Res(R.string.utls_fingerprint), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = R.array.utls_fingerprint_entry, entryValuesRes = R.array.utls_fingerprint_entry, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "realityPubKey", title = PrefText.Literal("Reality Public Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "realityShortId", title = PrefText.Literal("Reality ShortId"), icon = Icons.Rounded.ShortText, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "tlsFragment", title = PrefText.Literal("TLS Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tlsFragmentFallbackDelay", title = PrefText.Literal("TLS Fragment Fallback Delay"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "tlsRecordFragment", title = PrefText.Literal("TLS Record Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_record_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tlsSpoof", title = PrefText.Literal("TLS Spoof"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_tls_spoof)),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tlsSpoofMethod", title = PrefText.Literal("TLS Spoof Method"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = "serverMuxCategory",
            title = PrefText.Res(R.string.mux_preference),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "enableMux", title = PrefText.Res(R.string.enable_mux), icon = Icons.Rounded.CallSplit, summary = PrefText.Res(R.string.mux_sum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "muxType", title = PrefText.Res(R.string.mux_type), icon = Icons.Rounded.Category, summary = null, defaultValue = "0", entriesRes = R.array.mux_type, entryValuesRes = R.array.int_array_3, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "muxMode", title = PrefText.Res(R.string.mux_mode), icon = Icons.AutoMirrored.Rounded.AltRoute, summary = null, defaultValue = "0", entriesRes = R.array.mux_mode, entryValuesRes = R.array.int_array_2, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "muxConcurrency", title = PrefText.Res(R.string.mux_concurrency), icon = Icons.Rounded.GridView, summary = null, defaultValue = "8", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "muxMaxConnections", title = PrefText.Res(R.string.mux_max_connections), icon = Icons.Rounded.DeviceHub, summary = null, defaultValue = "4", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "muxMinStreams", title = PrefText.Res(R.string.mux_min_streams), icon = Icons.Rounded.Stream, summary = null, defaultValue = "4", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "muxPadding", title = PrefText.Res(R.string.padding), icon = Icons.Rounded.SpaceBar, summary = PrefText.Res(R.string.pref_sum_mux_padding), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "muxBrutal", title = PrefText.Res(R.string.mux_brutal), icon = Icons.Rounded.FlashOn, summary = PrefText.Res(R.string.pref_sum_mux_brutal), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "muxBrutalUpMbps", title = PrefText.Res(R.string.mux_brutal_up_mbps), icon = Icons.Rounded.Upload, summary = null, defaultValue = "100", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "muxBrutalDownMbps", title = PrefText.Res(R.string.mux_brutal_down_mbps), icon = Icons.Rounded.Download, summary = null, defaultValue = "100", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = "serverECHCategory",
            title = PrefText.Literal("ECH"),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "enableECH", title = PrefText.Res(R.string.enable), icon = Icons.Rounded.Https, summary = PrefText.Res(R.string.pref_sum_enable_ech), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "echConfig", title = PrefText.Res(R.string.ech_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "echQueryServerName", title = PrefText.Literal("ECH Query Server Name"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val TrojanGo: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "profileName", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPassword", title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverSNI", title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "serverAllowInsecure", title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.allow_insecure_sum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "serverNetwork", title = PrefText.Res(R.string.network), icon = Icons.Rounded.Lan, summary = null, defaultValue = "none", entriesRes = R.array.trojan_go_networks_entry, entryValuesRes = R.array.trojan_go_networks_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "serverEncryption", title = PrefText.Res(R.string.encryption), icon = Icons.Rounded.EnhancedEncryption, summary = null, defaultValue = "", entriesRes = R.array.trojan_go_security_entry, entryValuesRes = R.array.trojan_go_security_value, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = "serverWsCategory",
            title = PrefText.Res(R.string.cag_ws),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverHost", title = PrefText.Res(R.string.ws_host), icon = Icons.Rounded.Language, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPath", title = PrefText.Res(R.string.ws_path), icon = Icons.Rounded.Route, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = "serverSsCategory",
            title = PrefText.Res(R.string.ss_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.LIST, key = "serverMethod", title = PrefText.Res(R.string.enc_method), icon = Icons.Rounded.Key, summary = null, defaultValue = "AES-128-GCM", entriesRes = R.array.trojan_go_methods, entryValuesRes = R.array.trojan_go_methods, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPassword1", title = PrefText.Res(R.string.password), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Tuic: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "profileName", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverUsername", title = PrefText.Res(R.string.uuid), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPassword", title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverALPN", title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverCertificates", title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "serverUDPRelayMode", title = PrefText.Res(R.string.tuic_udp_relay_mode), icon = Icons.Rounded.SyncAlt, summary = null, defaultValue = "https", entriesRes = R.array.tuic_udp_relay_mode_value, entryValuesRes = R.array.tuic_udp_relay_mode_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.LIST, key = "serverCongestionController", title = PrefText.Res(R.string.tuic_congestion_controller), icon = Icons.Rounded.Traffic, summary = null, defaultValue = "https", entriesRes = R.array.tuic_congestion_controller_value, entryValuesRes = R.array.tuic_congestion_controller_value, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "serverDisableSNI", title = PrefText.Res(R.string.tuic_disable_sni), icon = Icons.Rounded.VisibilityOff, summary = PrefText.Res(R.string.pref_sum_disable_sni), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverSNI", title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "serverReduceRTT", title = PrefText.Res(R.string.tuic_reduce_rtt), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_reduce_rtt), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "serverAllowInsecure", title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_allow_insecure), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientCert", title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientKey", title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certPublicKeySha256", title = PrefText.Literal("Public Key SHA-256 Pin"), icon = Icons.Rounded.PushPin, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certificateSha256", title = PrefText.Literal("Certificate SHA-256 Pin"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "enableECH", title = PrefText.Literal("Enable ECH"), icon = Icons.Rounded.Https, summary = PrefText.Res(R.string.pref_sum_enable_ech), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "echConfig", title = PrefText.Res(R.string.ech_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "echQueryServerName", title = PrefText.Literal("ECH Query Server Name"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = "disablePathMtuDiscovery", title = PrefText.Literal("Disable Path MTU Discovery"), icon = Icons.Rounded.Straighten, summary = PrefText.Res(R.string.pref_sum_disable_mtu_discovery), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "idleTimeout", title = PrefText.Literal("QUIC Idle Timeout"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "keepAlivePeriod", title = PrefText.Literal("QUIC Keep-Alive Period"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "initialPacketSize", title = PrefText.Literal("QUIC Initial Packet Size"), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "maxConcurrentStreams", title = PrefText.Literal("QUIC Max Concurrent Streams"), icon = Icons.Rounded.Stream, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "streamReceiveWindow", title = PrefText.Literal("Stream Receive Window"), icon = Icons.Rounded.Speed, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "connectionReceiveWindow", title = PrefText.Literal("Connection Receive Window"), icon = Icons.Rounded.Speed, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val WireGuard: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "localAddress", title = PrefText.Res(R.string.wireguard_local_address), icon = Icons.Rounded.MyLocation, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "privateKey", title = PrefText.Res(R.string.ssh_private_key), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "peerPublicKey", title = PrefText.Res(R.string.wireguard_public_key), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "peerPreSharedKey", title = PrefText.Res(R.string.wireguard_psk), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "mtu", title = PrefText.Res(R.string.mtu), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "1420", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "reserved", title = PrefText.Literal("Reserved"), icon = Icons.Rounded.BookmarkBorder, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "listenPort", title = PrefText.Literal("Listen Port"), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "persistentKeepaliveInterval", title = PrefText.Literal("Persistent Keepalive Interval (s)"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )


    val AmneziaWG: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "localAddress", title = PrefText.Res(R.string.wireguard_local_address), icon = Icons.Rounded.MyLocation, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "privateKey", title = PrefText.Res(R.string.ssh_private_key), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "peerPublicKey", title = PrefText.Res(R.string.wireguard_public_key), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "peerPreSharedKey", title = PrefText.Res(R.string.wireguard_psk), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "peerPersistentKeepalive", title = PrefText.Res(R.string.wireguard_persistent_keepalive), icon = Icons.Rounded.Timer, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "mtu", title = PrefText.Res(R.string.mtu), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "1280", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "reserved", title = PrefText.Res(R.string.wireguard_reserved), icon = Icons.Rounded.BookmarkBorder, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.amneziawg_obfuscation_awg10),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "jc", title = PrefText.Res(R.string.amneziawg_jc), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "3", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "jmin", title = PrefText.Res(R.string.amneziawg_jmin), icon = Icons.Rounded.Tune, summary = null, defaultValue = "50", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "jmax", title = PrefText.Res(R.string.amneziawg_jmax), icon = Icons.Rounded.Speed, summary = null, defaultValue = "1000", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "s1", title = PrefText.Res(R.string.amneziawg_s1), icon = Icons.Rounded.Layers, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "s2", title = PrefText.Res(R.string.amneziawg_s2), icon = Icons.Rounded.SwapVert, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "h1", title = PrefText.Res(R.string.amneziawg_h1), icon = Icons.Rounded.Title, summary = null, defaultValue = "1", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "h2", title = PrefText.Res(R.string.amneziawg_h2), icon = Icons.Rounded.Code, summary = null, defaultValue = "2", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "h3", title = PrefText.Res(R.string.amneziawg_h3), icon = Icons.Rounded.Hub, summary = null, defaultValue = "3", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "h4", title = PrefText.Res(R.string.amneziawg_h4), icon = Icons.Rounded.CallSplit, summary = null, defaultValue = "4", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.amneziawg_obfuscation_awg15),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "i1", title = PrefText.Res(R.string.amneziawg_i1), icon = Icons.Rounded.BlurOn, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "i2", title = PrefText.Res(R.string.amneziawg_i2), icon = Icons.Rounded.Extension, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "i3", title = PrefText.Res(R.string.amneziawg_i3), icon = Icons.Rounded.Build, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "i4", title = PrefText.Res(R.string.amneziawg_i4), icon = Icons.Rounded.Bolt, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "i5", title = PrefText.Res(R.string.amneziawg_i5), icon = Icons.Rounded.Traffic, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.amneziawg_obfuscation_awg20),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "s3", title = PrefText.Res(R.string.amneziawg_s3), icon = Icons.Rounded.Security, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "s4", title = PrefText.Res(R.string.amneziawg_s4), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.amneziawg_obfuscation_awg30),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "headerProtectionKey", title = PrefText.Res(R.string.amneziawg_header_protection_key), icon = Icons.Rounded.AdminPanelSettings, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "contentPaddingAddition", title = PrefText.Res(R.string.amneziawg_content_padding_addition), icon = Icons.Rounded.SyncAlt, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "rekeyAfterTime", title = PrefText.Res(R.string.amneziawg_rekey_after_time), icon = Icons.Rounded.AvTimer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "rekeyTimeout", title = PrefText.Res(R.string.amneziawg_rekey_timeout), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "rejectAfterTime", title = PrefText.Res(R.string.amneziawg_reject_after_time), icon = Icons.Rounded.Lock, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "keepaliveTimeout", title = PrefText.Res(R.string.amneziawg_keepalive_timeout), icon = Icons.Rounded.LockOpen, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "maxHandshakeAttempts", title = PrefText.Res(R.string.amneziawg_max_handshake_attempts), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.amneziawg_obfuscation_awg31),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "randomTrailers", title = PrefText.Res(R.string.amneziawg_random_trailers), icon = Icons.Rounded.BlurOn, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "disableCookies", title = PrefText.Res(R.string.amneziawg_disable_cookies), icon = Icons.Rounded.Security, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )


    val MasterDnsVPN: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.ACTION, key = "preset", title = PrefText.Res(R.string.masterdnsvpn_preset), icon = Icons.Rounded.Tune),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "domains", title = PrefText.Res(R.string.masterdnsvpn_domains), icon = Icons.Rounded.Public),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "encryptionKey", title = PrefText.Res(R.string.masterdnsvpn_encryption_key), icon = Icons.Rounded.Key),
                PrefFieldSpec(type = PrefFieldType.LIST, key = "dataEncryptionMethod", title = PrefText.Res(R.string.masterdnsvpn_encryption_method), icon = Icons.Rounded.Security, defaultValue = "1", entriesRes = R.array.masterdnsvpn_encryption_method_entry, entryValuesRes = R.array.masterdnsvpn_encryption_method_value),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "resolvers", title = PrefText.Res(R.string.masterdnsvpn_dns_resolvers), icon = Icons.Rounded.Dns, summary = PrefText.Res(R.string.masterdnsvpn_dns_resolvers_summary)),
                PrefFieldSpec(type = PrefFieldType.ACTION, key = "importResolvers", title = PrefText.Res(R.string.masterdnsvpn_import_dns_resolvers), icon = Icons.Rounded.SyncAlt),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn_dns_cache),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "localDNSCacheMaxRecords", title = PrefText.Res(R.string.masterdnsvpn_local_dns_cache_max_records), icon = Icons.Rounded.Numbers, defaultValue = "10000"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "localDNSCacheTTLSeconds", title = PrefText.Res(R.string.masterdnsvpn_local_dns_cache_ttl_seconds), icon = Icons.Rounded.Timer, defaultValue = "14400.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "localDNSPendingTimeoutSeconds", title = PrefText.Res(R.string.masterdnsvpn_local_dns_pending_timeout_seconds), icon = Icons.Rounded.AvTimer, defaultValue = "300.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "dnsResponseFragmentTimeoutSeconds", title = PrefText.Res(R.string.masterdnsvpn_dns_response_fragment_timeout_seconds), icon = Icons.Rounded.CallSplit, defaultValue = "60.0"),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "localDNSCachePersistToFile", title = PrefText.Res(R.string.masterdnsvpn_local_dns_cache_persist_to_file), icon = Icons.Rounded.Layers, defaultValue = "true"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "localDNSCacheFlushIntervalSeconds", title = PrefText.Res(R.string.masterdnsvpn_local_dns_cache_flush_interval_seconds), icon = Icons.Rounded.Bolt, defaultValue = "60.0"),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn_resolver_health),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.LIST, key = "resolverBalancingStrategy", title = PrefText.Res(R.string.masterdnsvpn_resolver_balancing_strategy), icon = Icons.Rounded.Hub, defaultValue = "2", entriesRes = R.array.masterdnsvpn_resolver_balancing_entry, entryValuesRes = R.array.masterdnsvpn_resolver_balancing_value),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "packetDuplicationCount", title = PrefText.Res(R.string.masterdnsvpn_packet_duplication_count), icon = Icons.Rounded.Numbers, defaultValue = "2"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "setupPacketDuplicationCount", title = PrefText.Res(R.string.masterdnsvpn_setup_packet_duplication_count), icon = Icons.Rounded.SettingsInputComponent, defaultValue = "2"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "streamResolverFailoverResendThreshold", title = PrefText.Res(R.string.masterdnsvpn_stream_resolver_failover_resend_threshold), icon = Icons.Rounded.SwapVert, defaultValue = "2"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "streamResolverFailoverCooldown", title = PrefText.Res(R.string.masterdnsvpn_stream_resolver_failover_cooldown), icon = Icons.Rounded.Timer, defaultValue = "2.5"),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "recheckInactiveServersEnabled", title = PrefText.Res(R.string.masterdnsvpn_recheck_inactive_servers_enabled), icon = Icons.Rounded.VerifiedUser, defaultValue = "true"),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "autoDisableTimeoutServers", title = PrefText.Res(R.string.masterdnsvpn_auto_disable_timeout_servers), icon = Icons.Rounded.Lock, defaultValue = "true"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "autoDisableTimeoutWindowSeconds", title = PrefText.Res(R.string.masterdnsvpn_auto_disable_timeout_window_seconds), icon = Icons.Rounded.AvTimer, defaultValue = "30.0"),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "baseEncodeData", title = PrefText.Res(R.string.masterdnsvpn_base_encode_data), icon = Icons.Rounded.Code, defaultValue = "false"),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn_compression),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.LIST, key = "uploadCompressionType", title = PrefText.Res(R.string.masterdnsvpn_upload_compression_type), icon = Icons.Rounded.SwapVert, defaultValue = "0", entriesRes = R.array.masterdnsvpn_compression_entry, entryValuesRes = R.array.masterdnsvpn_compression_value),
                PrefFieldSpec(type = PrefFieldType.LIST, key = "downloadCompressionType", title = PrefText.Res(R.string.masterdnsvpn_download_compression_type), icon = Icons.Rounded.Layers, defaultValue = "0", entriesRes = R.array.masterdnsvpn_compression_entry, entryValuesRes = R.array.masterdnsvpn_compression_value),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "compressionMinSize", title = PrefText.Res(R.string.masterdnsvpn_compression_min_size), icon = Icons.Rounded.Straighten, defaultValue = "120"),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn_mtu_discovery),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "minUploadMTU", title = PrefText.Res(R.string.masterdnsvpn_min_upload_mtu), icon = Icons.Rounded.Straighten, defaultValue = "38"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "minDownloadMTU", title = PrefText.Res(R.string.masterdnsvpn_min_download_mtu), icon = Icons.Rounded.Speed, defaultValue = "100"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "maxUploadMTU", title = PrefText.Res(R.string.masterdnsvpn_max_upload_mtu), icon = Icons.Rounded.Traffic, defaultValue = "150"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "maxDownloadMTU", title = PrefText.Res(R.string.masterdnsvpn_max_download_mtu), icon = Icons.Rounded.Bolt, defaultValue = "500"),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "autoRemoveLowMTUServers", title = PrefText.Res(R.string.masterdnsvpn_auto_remove_low_mtu_servers), icon = Icons.Rounded.AdminPanelSettings, defaultValue = "true"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "mtuTestRetries", title = PrefText.Res(R.string.masterdnsvpn_mtu_test_retries), icon = Icons.Rounded.Numbers, defaultValue = "2"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "mtuTestTimeout", title = PrefText.Res(R.string.masterdnsvpn_mtu_test_timeout), icon = Icons.Rounded.Timer, defaultValue = "2.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "mtuTestParallelism", title = PrefText.Res(R.string.masterdnsvpn_mtu_test_parallelism), icon = Icons.Rounded.Hub, defaultValue = "16"),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn_runtime),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "rxTxWorkers", title = PrefText.Res(R.string.masterdnsvpn_rx_tx_workers), icon = Icons.Rounded.Build, defaultValue = "4"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tunnelProcessWorkers", title = PrefText.Res(R.string.masterdnsvpn_tunnel_process_workers), icon = Icons.Rounded.Extension, defaultValue = "0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tunnelPacketTimeoutSeconds", title = PrefText.Res(R.string.masterdnsvpn_tunnel_packet_timeout_seconds), icon = Icons.Rounded.Timer, defaultValue = "10.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "dispatcherIdlePollIntervalSeconds", title = PrefText.Res(R.string.masterdnsvpn_dispatcher_idle_poll_interval_seconds), icon = Icons.Rounded.AvTimer, defaultValue = "0.02"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "rxChannelSize", title = PrefText.Res(R.string.masterdnsvpn_rx_channel_size), icon = Icons.Rounded.Numbers, defaultValue = "4096"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "socksUDPAssociateReadTimeoutSeconds", title = PrefText.Res(R.string.masterdnsvpn_socks_udp_associate_read_timeout_seconds), icon = Icons.Rounded.LockOpen, defaultValue = "30.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientTerminalStreamRetentionSeconds", title = PrefText.Res(R.string.masterdnsvpn_client_terminal_stream_retention_seconds), icon = Icons.Rounded.BookmarkBorder, defaultValue = "45.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientCancelledSetupRetentionSeconds", title = PrefText.Res(R.string.masterdnsvpn_client_cancelled_setup_retention_seconds), icon = Icons.Rounded.Title, defaultValue = "120.0"),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn_session_ping),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "sessionInitRetryBaseSeconds", title = PrefText.Res(R.string.masterdnsvpn_session_init_retry_base_seconds), icon = Icons.Rounded.Timer, defaultValue = "1.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "sessionInitRetryStepSeconds", title = PrefText.Res(R.string.masterdnsvpn_session_init_retry_step_seconds), icon = Icons.Rounded.AvTimer, defaultValue = "1.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "sessionInitRetryLinearAfter", title = PrefText.Res(R.string.masterdnsvpn_session_init_retry_linear_after), icon = Icons.Rounded.Numbers, defaultValue = "5"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "sessionInitRetryMaxSeconds", title = PrefText.Res(R.string.masterdnsvpn_session_init_retry_max_seconds), icon = Icons.Rounded.Speed, defaultValue = "60.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "sessionInitBusyRetryIntervalSeconds", title = PrefText.Res(R.string.masterdnsvpn_session_init_busy_retry_interval_seconds), icon = Icons.Rounded.Tune, defaultValue = "60.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "sessionInitRacingCount", title = PrefText.Res(R.string.masterdnsvpn_session_init_racing_count), icon = Icons.Rounded.Bolt, defaultValue = "3"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "pingAggressiveIntervalSeconds", title = PrefText.Res(R.string.masterdnsvpn_ping_aggressive_interval_seconds), icon = Icons.Rounded.Traffic, defaultValue = "0.1"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "pingLazyIntervalSeconds", title = PrefText.Res(R.string.masterdnsvpn_ping_lazy_interval_seconds), icon = Icons.Rounded.BlurOn, defaultValue = "0.75"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "pingCooldownIntervalSeconds", title = PrefText.Res(R.string.masterdnsvpn_ping_cooldown_interval_seconds), icon = Icons.Rounded.SwapVert, defaultValue = "2.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "pingColdIntervalSeconds", title = PrefText.Res(R.string.masterdnsvpn_ping_cold_interval_seconds), icon = Icons.Rounded.SyncAlt, defaultValue = "15.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "pingWarmThresholdSeconds", title = PrefText.Res(R.string.masterdnsvpn_ping_warm_threshold_seconds), icon = Icons.Rounded.CallSplit, defaultValue = "8.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "pingCoolThresholdSeconds", title = PrefText.Res(R.string.masterdnsvpn_ping_cool_threshold_seconds), icon = Icons.Rounded.Hub, defaultValue = "20.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "pingColdThresholdSeconds", title = PrefText.Res(R.string.masterdnsvpn_ping_cold_threshold_seconds), icon = Icons.Rounded.MyLocation, defaultValue = "30.0"),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn_arq),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "maxPacketsPerBatch", title = PrefText.Res(R.string.masterdnsvpn_max_packets_per_batch), icon = Icons.Rounded.Layers, defaultValue = "8"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqWindowSize", title = PrefText.Res(R.string.masterdnsvpn_arq_window_size), icon = Icons.Rounded.Straighten, defaultValue = "600"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqInitialRTOSeconds", title = PrefText.Res(R.string.masterdnsvpn_arq_initial_rto_seconds), icon = Icons.Rounded.Timer, defaultValue = "1.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqMaxRTOSeconds", title = PrefText.Res(R.string.masterdnsvpn_arq_max_rto_seconds), icon = Icons.Rounded.AvTimer, defaultValue = "5.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqControlInitialRTOSeconds", title = PrefText.Res(R.string.masterdnsvpn_arq_control_initial_rto_seconds), icon = Icons.Rounded.Tune, defaultValue = "0.5"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqControlMaxRTOSeconds", title = PrefText.Res(R.string.masterdnsvpn_arq_control_max_rto_seconds), icon = Icons.Rounded.Speed, defaultValue = "3.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqMaxControlRetries", title = PrefText.Res(R.string.masterdnsvpn_arq_max_control_retries), icon = Icons.Rounded.Numbers, defaultValue = "400"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqInactivityTimeoutSeconds", title = PrefText.Res(R.string.masterdnsvpn_arq_inactivity_timeout_seconds), icon = Icons.Rounded.Lock, defaultValue = "1800.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqDataPacketTTLSeconds", title = PrefText.Res(R.string.masterdnsvpn_arq_data_packet_ttl_seconds), icon = Icons.Rounded.Bolt, defaultValue = "2400.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqControlPacketTTLSeconds", title = PrefText.Res(R.string.masterdnsvpn_arq_control_packet_ttl_seconds), icon = Icons.Rounded.Security, defaultValue = "1200.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqMaxDataRetries", title = PrefText.Res(R.string.masterdnsvpn_arq_max_data_retries), icon = Icons.Rounded.VerifiedUser, defaultValue = "1200"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqDataNackMaxGap", title = PrefText.Res(R.string.masterdnsvpn_arq_data_nack_max_gap), icon = Icons.Rounded.CallSplit, defaultValue = "16"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqDataNackInitialDelaySeconds", title = PrefText.Res(R.string.masterdnsvpn_arq_data_nack_initial_delay_seconds), icon = Icons.Rounded.BlurOn, defaultValue = "0.1"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqDataNackRepeatSeconds", title = PrefText.Res(R.string.masterdnsvpn_arq_data_nack_repeat_seconds), icon = Icons.Rounded.SyncAlt, defaultValue = "1.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqTerminalDrainTimeoutSeconds", title = PrefText.Res(R.string.masterdnsvpn_arq_terminal_drain_timeout_seconds), icon = Icons.Rounded.LockOpen, defaultValue = "120.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "arqTerminalAckWaitTimeoutSeconds", title = PrefText.Res(R.string.masterdnsvpn_arq_terminal_ack_wait_timeout_seconds), icon = Icons.Rounded.Person, defaultValue = "90.0"),
            ),
        ),
    )


    val ByeDPI: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.action_byedpi),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "cliStrategy", title = PrefText.Res(R.string.byedpi_cli_strategy), icon = Icons.Rounded.Code),
            ),
        ),
    )

    val Direct: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Tailscale: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "authKey", title = PrefText.Literal("Auth Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "controlURL", title = PrefText.Literal("Control URL"), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "hostname", title = PrefText.Literal("Hostname"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "stateDirectory", title = PrefText.Literal("State Directory"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "ephemeral", title = PrefText.Literal("Ephemeral Node"), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_ephemeral), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "acceptRoutes", title = PrefText.Literal("Accept Routes"), icon = Icons.Rounded.SyncAlt, summary = PrefText.Res(R.string.pref_sum_accept_routes), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "exitNode", title = PrefText.Literal("Exit Node"), icon = Icons.Rounded.MyLocation, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "exitNodeAllowLANAccess", title = PrefText.Literal("Exit Node Allow LAN"), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_exit_node_lan), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "advertiseRoutes", title = PrefText.Literal("Advertise Routes"), icon = Icons.Rounded.Traffic, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "advertiseExitNode", title = PrefText.Literal("Advertise Exit Node"), icon = Icons.Rounded.Public, summary = PrefText.Res(R.string.pref_sum_advertise_exit_node), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "advertiseTags", title = PrefText.Literal("Advertise Tags"), icon = Icons.Rounded.BookmarkBorder, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "listenPort", title = PrefText.Literal("Listen Port"), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "taildropDirectory", title = PrefText.Literal("Taildrop Directory"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "sshServer", title = PrefText.Literal("SSH Server"), icon = Icons.Rounded.Code, summary = PrefText.Res(R.string.pref_sum_ssh_server), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Tailcat: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "privateKey", title = PrefText.Res(R.string.ssh_private_key), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPublicKey", title = PrefText.Literal("Server Public Key"), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverDiscoKey", title = PrefText.Literal("Server Disco Key"), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "preSharedKey", title = PrefText.Res(R.string.wireguard_psk), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "derpMapURL", title = PrefText.Literal("DERP Map URL"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "derpRegion", title = PrefText.Literal("DERP Region"), icon = Icons.Rounded.MyLocation, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "derpServers", title = PrefText.Literal("DERP Servers"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val MASQUE: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "443", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "username", title = PrefText.Res(R.string.username_opt), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "password", title = PrefText.Res(R.string.password_opt), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "path", title = PrefText.Literal("Path"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "httpVersion", title = PrefText.Literal("HTTP Version"), icon = Icons.Rounded.Traffic, summary = null, defaultValue = "3", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_http_version)),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "disableVersionFallback", title = PrefText.Literal("Disable Version Fallback"), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_disable_version_fallback), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "mtu", title = PrefText.Res(R.string.mtu), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "1280", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "headers", title = PrefText.Res(R.string.extra_headers), icon = Icons.Rounded.ListAlt, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.security_settings),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "enableTLS", title = PrefText.Literal("TLS"), icon = Icons.Rounded.WorkspacePremium, summary = PrefText.Res(R.string.pref_sum_enable_tls), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "sni", title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "disableSNI", title = PrefText.Res(R.string.tuic_disable_sni), icon = Icons.Rounded.VisibilityOff, summary = PrefText.Res(R.string.pref_sum_disable_sni), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "alpn", title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certificates", title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientCert", title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientKey", title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certPublicKeySha256", title = PrefText.Literal("Public Key SHA-256 Pin"), icon = Icons.Rounded.PushPin, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "allowInsecure", title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_allow_insecure), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = "utlsFingerprint", title = PrefText.Res(R.string.utls_fingerprint), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = R.array.utls_fingerprint_entry, entryValuesRes = R.array.utls_fingerprint_entry, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "enableECH", title = PrefText.Literal("Enable ECH"), icon = Icons.Rounded.Shield, summary = PrefText.Res(R.string.pref_sum_enable_ech), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "echConfig", title = PrefText.Res(R.string.ech_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "echQueryServerName", title = PrefText.Literal("ECH Query Server Name"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "tlsFragment", title = PrefText.Literal("TLS Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tlsFragmentFallbackDelay", title = PrefText.Literal("TLS Fragment Fallback Delay"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "tlsRecordFragment", title = PrefText.Literal("TLS Record Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_record_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tlsSpoof", title = PrefText.Literal("TLS Spoof"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_tls_spoof)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tlsSpoofMethod", title = PrefText.Literal("TLS Spoof Method"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val OpenVPN: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "1194", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "network", title = PrefText.Literal("Network"), icon = Icons.Rounded.SyncAlt, summary = null, defaultValue = "udp", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_openvpn_network)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "username", title = PrefText.Res(R.string.username_opt), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "password", title = PrefText.Res(R.string.password_opt), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "cipher", title = PrefText.Literal("Cipher"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "dataCiphers", title = PrefText.Literal("Data Ciphers"), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "auth", title = PrefText.Literal("Auth Digest"), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "compression", title = PrefText.Literal("Compression"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "redirectGateway", title = PrefText.Literal("Redirect Gateway"), icon = Icons.Rounded.Public, summary = PrefText.Res(R.string.pref_sum_redirect_gateway), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "mtu", title = PrefText.Res(R.string.mtu), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "1500", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverName", title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverNameType", title = PrefText.Literal("Server Name Type"), icon = Icons.Rounded.ShortText, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_openvpn_server_name_type)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "remoteCertificateKU", title = PrefText.Literal("Remote Certificate Key Usage"), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "remoteCertificateEKU", title = PrefText.Literal("Remote Certificate Extended Key Usage"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certificate", title = PrefText.Literal("CA Certificate"), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientCertificate", title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientKey", title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "peerFingerprint", title = PrefText.Literal("Peer Fingerprint"), icon = Icons.Rounded.BookmarkBorder, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "controlWrapType", title = PrefText.Literal("Control Wrap"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_openvpn_control_wrap)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "controlWrapKey", title = PrefText.Literal("Control Wrap Key"), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "controlWrapDirection", title = PrefText.Literal("Control Wrap Direction"), icon = Icons.Rounded.SyncAlt, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_openvpn_control_wrap_direction)),
            ),
        ),
    )

    val OpenConnect: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "server", title = PrefText.Literal("Server URL / Host"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "flavor", title = PrefText.Literal("Protocol Flavor"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_openconnect_flavor)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "username", title = PrefText.Res(R.string.username_opt), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "password", title = PrefText.Res(R.string.password_opt), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "authGroup", title = PrefText.Literal("Auth Group"), icon = Icons.Rounded.BookmarkBorder, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "reportedOS", title = PrefText.Literal("Reported OS"), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "userAgent", title = PrefText.Literal("User Agent"), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "localHostname", title = PrefText.Literal("Local Hostname"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "allowInsecureCrypto", title = PrefText.Literal("Allow Insecure Crypto"), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_allow_insecure_crypto), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "tlsInsecure", title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_allow_insecure), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tlsServerName", title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tlsPeerFingerprint", title = PrefText.Literal("TLS Peer Fingerprint"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certificateAuthority", title = PrefText.Literal("CA Certificate"), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientCertificate", title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientKey", title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientKeyPassword", title = PrefText.Literal("Client Key Password"), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "mcaCertificate", title = PrefText.Literal("MCA Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "mcaKey", title = PrefText.Literal("MCA Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "mcaKeyPassword", title = PrefText.Literal("MCA Key Password"), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )


    val TrustTunnel: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "443", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "username", title = PrefText.Res(R.string.username), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "password", title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "healthCheck", title = PrefText.Literal("Health Check"), icon = Icons.Rounded.Speed, summary = PrefText.Res(R.string.pref_sum_health_check), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "quic", title = PrefText.Literal("QUIC (HTTP/3)"), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_quic), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "quicCongestionControl", title = PrefText.Literal("QUIC Congestion Control"), icon = Icons.Rounded.Traffic, summary = null, defaultValue = "bbr", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_trusttunnel_quic_cc)),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.security_settings),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverName", title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "allowInsecure", title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_allow_insecure), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "alpn", title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certificates", title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certificateSha256", title = PrefText.Literal("Certificate SHA-256 Pin"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certPublicKeySha256", title = PrefText.Literal("Public Key SHA-256 Pin"), icon = Icons.Rounded.PushPin, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = "utlsFingerprint", title = PrefText.Res(R.string.utls_fingerprint), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = R.array.utls_fingerprint_entry, entryValuesRes = R.array.utls_fingerprint_entry, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tlsSpoof", title = PrefText.Literal("TLS Spoof"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_tls_spoof)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tlsSpoofMethod", title = PrefText.Literal("TLS Spoof Method"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "tlsFragment", title = PrefText.Literal("TLS Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "tlsFragmentFallbackDelay", title = PrefText.Literal("TLS Fragment Fallback Delay"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "tlsRecordFragment", title = PrefText.Literal("TLS Record Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_record_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("ECH"),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "ech", title = PrefText.Literal("Enable ECH"), icon = Icons.Rounded.Shield, summary = PrefText.Res(R.string.pref_sum_enable_ech), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "echConfig", title = PrefText.Res(R.string.ech_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "echQueryServerName", title = PrefText.Literal("ECH Query Server Name"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("Mutual TLS"),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientCert", title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "clientKey", title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val ShadowQUIC: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.LIST, key = "subProtocol", title = PrefText.Res(R.string.protocol), icon = Icons.Rounded.Layers, summary = null, defaultValue = "0", entriesRes = R.array.shadowquic_sub_protocol_entry, entryValuesRes = R.array.shadowquic_sub_protocol_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "443", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "username", title = PrefText.Res(R.string.username), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "password", title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "sni", title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "alpn", title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "h3", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "initialMTU", title = PrefText.Literal("Initial MTU"), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "1300", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "minimumMTU", title = PrefText.Literal("Minimum MTU"), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "1290", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "congestionControl", title = PrefText.Literal("Congestion Control"), icon = Icons.Rounded.Traffic, summary = null, defaultValue = "bbr", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_shadowquic_cc)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "keepAliveInterval", title = PrefText.Literal("Keep-Alive Interval (ms)"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "zeroRTT", title = PrefText.Res(R.string.tuic_reduce_rtt), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_reduce_rtt), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "udpOverStream", title = PrefText.Literal("UDP over Stream"), icon = Icons.Rounded.SwapVert, summary = PrefText.Res(R.string.pref_sum_udp_over_stream), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "gso", title = PrefText.Literal("UDP GSO"), icon = Icons.Rounded.Speed, summary = PrefText.Res(R.string.pref_sum_gso), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "mtuDiscovery", title = PrefText.Literal("MTU Discovery"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_mtu_discovery), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "blackholeDetection", title = PrefText.Literal("Blackhole Detection"), icon = Icons.Rounded.Shield, summary = PrefText.Res(R.string.pref_sum_blackhole_detection), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "hopInterval", title = PrefText.Literal("Port Hopping Interval"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "hopIntervalJitter", title = PrefText.Literal("Port Hopping Jitter"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "extraPaths", title = PrefText.Literal("Extra Paths"), icon = Icons.Rounded.ListAlt, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_sunnyquic_extra_paths)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "maxPaths", title = PrefText.Literal("Max Paths"), icon = Icons.Rounded.Stream, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_sunnyquic_max_paths)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "certificates", title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val CustomPlugin: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "name", title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = "pluginId", title = PrefText.Literal("Plugin ID"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.custom_plugin_approved_ids_empty)),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = "supportProtect", title = PrefText.Literal("Support Protect Socket"), icon = Icons.Rounded.Shield, summary = PrefText.Res(R.string.pref_sum_custom_plugin_protect), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.custom_plugin_launch_config),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "commandArgs", title = PrefText.Literal("Command Arguments"), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_custom_plugin_args), showPluginPlaceholders = true),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "configFileName", title = PrefText.Literal("Config File Name"), icon = Icons.Rounded.ListAlt, summary = null, defaultValue = "config.json", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.CONFIG, key = "config", title = PrefText.Literal("Config Content"), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, showPluginPlaceholders = true),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "environment", title = PrefText.Literal("Environment Variables"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_custom_plugin_env), showPluginPlaceholders = true),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.custom_plugin_server_mapping),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverAddress", title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = "serverPort", title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )
}
