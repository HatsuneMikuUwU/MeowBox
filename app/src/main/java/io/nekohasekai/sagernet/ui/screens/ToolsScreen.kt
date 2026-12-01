package io.nekohasekai.sagernet.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NetworkPing
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.BackupManager
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.StunActivity
import io.nekohasekai.sagernet.ui.WebDAVSettingsActivity
import io.nekohasekai.sagernet.ui.components.AppDialog
import io.nekohasekai.sagernet.ui.components.AppMotion
import io.nekohasekai.sagernet.ui.components.BlurContentBox
import io.nekohasekai.sagernet.ui.components.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.LocalBottomInset
import io.nekohasekai.sagernet.ui.components.PrefActionRow
import io.nekohasekai.sagernet.ui.components.PrefCategory
import io.nekohasekai.sagernet.ui.components.PrefSwitchRow
import io.nekohasekai.sagernet.ui.components.contentTopPadding
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.rememberBlurBackdrop
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun ToolsScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var backupGroups by remember { mutableStateOf(true) }
    var backupRules by remember { mutableStateOf(true) }
    var backupSettings by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }

    var pendingRestore by remember { mutableStateOf<BackupManager.BackupPayload?>(null) }
    var restoreGroups by remember { mutableStateOf(true) }
    var restoreRules by remember { mutableStateOf(true) }
    var restoreSettings by remember { mutableStateOf(true) }

    fun openRestorePrompt(payload: BackupManager.BackupPayload) {
        restoreGroups = payload.hasGroups
        restoreRules = payload.hasRules
        restoreSettings = payload.hasSettings
        pendingRestore = payload
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            busy = true
            runOnDefaultDispatcher {
                try {
                    val json = BackupManager.exportBackup(
                        backupGroups = backupGroups,
                        backupRules = backupRules,
                        backupSettings = backupSettings,
                    )
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                        it.write(json)
                    } ?: error("Failed to open output stream")
                    onMainDispatcher {
                        busy = false
                        onShowMessage(context.getString(R.string.action_export_msg))
                    }
                } catch (e: Exception) {
                    onMainDispatcher {
                        busy = false
                        onShowMessage(e.readableMessage)
                    }
                }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            busy = true
            runOnDefaultDispatcher {
                try {
                    val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                        it.readText()
                    } ?: error("Failed to read backup file")
                    val payload = BackupManager.parseBackup(content)
                    onMainDispatcher {
                        busy = false
                        openRestorePrompt(payload)
                    }
                } catch (e: Exception) {
                    onMainDispatcher {
                        busy = false
                        onShowMessage(e.readableMessage)
                    }
                }
            }
        }
    }

    fun buildWebDavUrl(): Triple<String, String, String>? {
        val server = DataStore.configurationStore.getString(Key.WEBDAV_SERVER, "").orEmpty().trim().trimEnd('/')
        if (server.isBlank()) {
            onShowMessage("WebDAV server URL is empty")
            return null
        }
        val path = DataStore.configurationStore.getString(Key.WEBDAV_PATH, "MeowBox")
            .orEmpty()
            .trim()
            .trim('/')
            .ifBlank { "MeowBox" }
        val user = DataStore.configurationStore.getString(Key.WEBDAV_USERNAME, "").orEmpty()
        val pass = DataStore.configurationStore.getString(Key.WEBDAV_PASSWORD, "").orEmpty()
        return Triple("$server/$path", user, pass)
    }

    fun uploadToWebDav() {
        val cfg = buildWebDavUrl() ?: return
        val (dirUrl, user, pass) = cfg
        busy = true
        runOnDefaultDispatcher {
            try {
                val json = BackupManager.exportBackup(backupGroups, backupRules, backupSettings)
                val client = OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build()
                val authHeader = if (user.isNotBlank()) Credentials.basic(user, pass) else null

                // Ensure remote directory exists (ignore 405/301 if already present)
                val mkcol = Request.Builder()
                    .url("$dirUrl/")
                    .method("MKCOL", null)
                    .apply { if (authHeader != null) header("Authorization", authHeader) }
                    .build()
                runCatching { client.newCall(mkcol).execute().close() }

                val putReq = Request.Builder()
                    .url("$dirUrl/meowbox_backup.json")
                    .put(json.toRequestBody("application/json; charset=utf-8".toMediaType()))
                    .apply { if (authHeader != null) header("Authorization", authHeader) }
                    .build()
                client.newCall(putReq).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        error("HTTP ${resp.code} ${resp.message}")
                    }
                }
                onMainDispatcher {
                    busy = false
                    onShowMessage(context.getString(R.string.action_export_msg))
                }
            } catch (e: Exception) {
                onMainDispatcher {
                    busy = false
                    onShowMessage(e.readableMessage)
                }
            }
        }
    }

    fun restoreFromWebDav() {
        val cfg = buildWebDavUrl() ?: return
        val (dirUrl, user, pass) = cfg
        busy = true
        runOnDefaultDispatcher {
            try {
                val client = OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build()
                val authHeader = if (user.isNotBlank()) Credentials.basic(user, pass) else null
                val getReq = Request.Builder()
                    .url("$dirUrl/meowbox_backup.json")
                    .get()
                    .apply { if (authHeader != null) header("Authorization", authHeader) }
                    .build()
                val body = client.newCall(getReq).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code} ${resp.message}")
                    resp.body?.string().orEmpty()
                }
                val payload = BackupManager.parseBackup(body)
                onMainDispatcher {
                    busy = false
                    openRestorePrompt(payload)
                }
            } catch (e: Exception) {
                onMainDispatcher {
                    busy = false
                    onShowMessage(e.readableMessage)
                }
            }
        }
    }

    val parentBottomInset = LocalBottomInset.current
    val topBackdrop = rememberBlurBackdrop()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            FloatingTopBar(
                backdrop = topBackdrop,
                title = stringResource(R.string.menu_tools),
                onBack = onBack,
            )
        },
    ) { pad ->
        BlurContentBox(
            pad = pad,
            backdrop = topBackdrop,
            overrideBottomInset = parentBottomInset,
        ) {
            val bottomInset = LocalBottomInset.current
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = contentTopPadding()),
            ) {
                val tabs = listOf(
                    stringResource(R.string.tools_network),
                    stringResource(R.string.backup),
                )
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                ) {
                    tabs.forEachIndexed { index, label ->
                        SegmentedButton(
                            selected = selectedTab == index,
                            onClick = hapticClick { selectedTab = index },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                            colors = SegmentedButtonDefaults.colors(
                                inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            ),
                        ) {
                            Text(label, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { AppMotion.fadeThrough() },
                    label = "toolsTabTransition",
                    modifier = Modifier.weight(1f),
                ) { currentTab ->
                    if (currentTab == 0) {
                        LazyColumn(
                            contentPadding = PaddingValues(top = 8.dp, bottom = bottomInset + 16.dp),
                        ) {
                            item {
                                PrefCategory(titleRes = R.string.tools_network) {
                                    PrefActionRow(
                                        title = stringResource(R.string.stun_test),
                                        summary = stringResource(R.string.nat_type_test_summary),
                                        icon = Icons.Rounded.NetworkPing,
                                        position = ExpressiveGroupPosition.SINGLE,
                                        onClick = {
                                            context.startActivity(Intent(context, StunActivity::class.java))
                                        },
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(top = 8.dp, bottom = bottomInset + 16.dp),
                        ) {
                            item {
                                PrefCategory(titleRes = R.string.backup_local) {
                                    PrefSwitchRow(
                                        title = stringResource(R.string.backup_groups_and_configurations),
                                        checked = backupGroups,
                                        onCheckedChange = { backupGroups = it },
                                        position = ExpressiveGroupPosition.TOP,
                                    )
                                    PrefSwitchRow(
                                        title = stringResource(R.string.backup_rules),
                                        checked = backupRules,
                                        onCheckedChange = { backupRules = it },
                                    )
                                    PrefSwitchRow(
                                        title = stringResource(R.string.backup_settings),
                                        checked = backupSettings,
                                        onCheckedChange = { backupSettings = it },
                                        position = ExpressiveGroupPosition.BOTTOM,
                                    )
                                }
                            }

                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Button(
                                        onClick = hapticClick {
                                            if (!backupGroups && !backupRules && !backupSettings) {
                                                onShowMessage(context.getString(R.string.backup_summary))
                                            } else {
                                                val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                                exportBackupLauncher.launch("meowbox_backup_$stamp.json")
                                            }
                                        },
                                        enabled = !busy,
                                        modifier = Modifier.weight(1f),
                                        shapes = ButtonDefaults.shapes(),
                                    ) {
                                        Icon(Icons.Rounded.Upload, null)
                                        Spacer(Modifier.width(6.dp))
                                        Text(stringResource(R.string.action_export_file))
                                    }
                                    FilledTonalButton(
                                        onClick = hapticClick {
                                            importBackupLauncher.launch(arrayOf("application/json", "*/*"))
                                        },
                                        enabled = !busy,
                                        modifier = Modifier.weight(1f),
                                        shapes = ButtonDefaults.shapes(),
                                    ) {
                                        Icon(Icons.Rounded.Download, null)
                                        Spacer(Modifier.width(6.dp))
                                        Text(stringResource(R.string.action_import_file))
                                    }
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                PrefCategory(titleRes = R.string.backup_webdav) {
                                    PrefActionRow(
                                        title = stringResource(R.string.webdav_settings),
                                        summary = DataStore.configurationStore.getString(Key.WEBDAV_SERVER, "")
                                            ?.ifBlank { stringResource(R.string.not_set) },
                                        icon = Icons.Rounded.CloudSync,
                                        position = ExpressiveGroupPosition.TOP,
                                        onClick = {
                                            context.startActivity(Intent(context, WebDAVSettingsActivity::class.java))
                                        },
                                    )
                                    PrefActionRow(
                                        title = stringResource(R.string.backup_to_webdav),
                                        icon = Icons.Rounded.CloudUpload,
                                        enabled = !busy,
                                        onClick = { uploadToWebDav() },
                                    )
                                    PrefActionRow(
                                        title = stringResource(R.string.restore_from_webdav),
                                        icon = Icons.Rounded.CloudDownload,
                                        enabled = !busy,
                                        position = ExpressiveGroupPosition.BOTTOM,
                                        onClick = { restoreFromWebDav() },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingRestore?.let { payload ->
        AppDialog(
            icon = Icons.Rounded.Restore,
            title = stringResource(R.string.backup_import),
            onDismiss = { pendingRestore = null },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.backup_import_summary),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (payload.hasGroups) {
                        val gCount = payload.groups?.size ?: 0
                        val pCount = payload.profiles?.size ?: 0
                        RestoreOptionRow(
                            label = "${stringResource(R.string.backup_groups_and_configurations)} ($gCount / $pCount)",
                            checked = restoreGroups,
                            onCheckedChange = { restoreGroups = it },
                        )
                    }
                    if (payload.hasRules) {
                        RestoreOptionRow(
                            label = "${stringResource(R.string.backup_rules)} (${payload.rules?.size ?: 0})",
                            checked = restoreRules,
                            onCheckedChange = { restoreRules = it },
                        )
                    }
                    if (payload.hasSettings) {
                        RestoreOptionRow(
                            label = "${stringResource(R.string.backup_settings)} (${payload.settings?.size ?: 0})",
                            checked = restoreSettings,
                            onCheckedChange = { restoreSettings = it },
                        )
                    }
                }
            },
            confirmButton = {
                DialogConfirmButton(
                    label = stringResource(R.string.backup_import),
                    enabled = !busy && (restoreGroups || restoreRules || restoreSettings),
                    onClick = {
                        val target = payload
                        val doGroups = restoreGroups
                        val doRules = restoreRules
                        val doSettings = restoreSettings
                        pendingRestore = null
                        busy = true
                        runOnDefaultDispatcher {
                            try {
                                BackupManager.restoreBackup(
                                    payload = target,
                                    restoreGroups = doGroups,
                                    restoreRules = doRules,
                                    restoreSettings = doSettings,
                                )
                                onMainDispatcher {
                                    busy = false
                                    onShowMessage(context.getString(R.string.action_import_msg))
                                }
                            } catch (e: Exception) {
                                onMainDispatcher {
                                    busy = false
                                    onShowMessage(e.readableMessage)
                                }
                            }
                        }
                    },
                )
            },
            dismissButton = {
                DialogCancelButton(
                    label = stringResource(android.R.string.cancel),
                    onClick = { pendingRestore = null },
                )
            },
        )
    }
}

@Composable
private fun RestoreOptionRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = hapticClick { onCheckedChange(!checked) })
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
