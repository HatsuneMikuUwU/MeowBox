package io.nekohasekai.sagernet.ui.components

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.PluginEntry
import io.nekohasekai.sagernet.plugin.PluginManager.loadString
import io.nekohasekai.sagernet.utils.PackageCache
import moe.matsuri.nb4a.plugin.Plugins

data class InstalledPluginOption(
    val pluginId: String,
    val packageName: String,
    val provider: String,
    val version: String,
)

fun loadInstalledPluginOptions(): List<InstalledPluginOption> {
    PackageCache.awaitLoadSync()
    return PackageCache.installedPluginPackages.mapNotNull { (packageName, pkg) ->
        runCatching {
            val id = pkg.providers?.firstOrNull()?.loadString(Plugins.METADATA_KEY_ID)
            if (id.isNullOrBlank()) null
            else InstalledPluginOption(
                pluginId = id,
                packageName = packageName,
                provider = Plugins.displayExeProvider(packageName),
                version = pkg.versionName ?: "unknown",
            )
        }.getOrNull()
    }.sortedBy { it.pluginId }
}

fun parseApprovedPluginIds(raw: String): Set<String> {
    return raw.lines()
        .flatMap { it.split(",") }
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toCollection(LinkedHashSet())
}

@Composable
fun ApprovedCustomPluginsDialog(
    onDismiss: () -> Unit,
) {
    var approvedIds by remember { mutableStateOf(parseApprovedPluginIds(DataStore.approvedCustomPluginIds)) }
    val manualInputState = rememberTextFieldState()
    val installedPlugins = remember { loadInstalledPluginOptions() }
    val installedIds = remember(installedPlugins) { installedPlugins.mapTo(HashSet()) { it.pluginId } }
    val manualIds = remember(approvedIds, installedIds) { approvedIds.filter { it !in installedIds }.sorted() }

    fun saveIds(next: Set<String>) {
        approvedIds = next
        DataStore.approvedCustomPluginIds = next.sorted().joinToString("\n")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.custom_plugin_approved_ids)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        state = manualInputState,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(stringResource(R.string.custom_plugin_approved_ids_input_hint)) },
                        lineLimits = TextFieldLineLimits.SingleLine,
                    )
                    IconButton(
                        enabled = manualInputState.text.isNotBlank(),
                        onClick = {
                            val trimmed = manualInputState.text.toString().trim()
                            if (trimmed.isNotEmpty()) {
                                saveIds(approvedIds + trimmed)
                                manualInputState.clearText()
                            }
                        },
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add))
                    }
                }

                if (installedPlugins.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.custom_plugin_approved_ids_installed),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    for (plugin in installedPlugins) {
                        val checked = plugin.pluginId in approvedIds
                        val toggle = {
                            saveIds(if (checked) approvedIds - plugin.pluginId else approvedIds + plugin.pluginId)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { toggle() }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(checked = checked, onCheckedChange = { toggle() })
                            Column(modifier = Modifier.weight(1f)) {
                                Text(plugin.pluginId, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = "${plugin.packageName} (${plugin.provider}, v${plugin.version})",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }

                if (manualIds.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.custom_plugin_approved_ids_manual),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    for (id in manualIds) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(id, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                            IconButton(onClick = { saveIds(approvedIds - id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.delete))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.ok))
            }
        },
    )
}

@Composable
fun PluginManagerDialog(
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val installedPlugins = remember { loadInstalledPluginOptions() }
    val notInstalledPlugins = remember(installedPlugins) {
        val installedIds = installedPlugins.mapTo(HashSet()) { it.pluginId }
        PluginEntry.values().filter { it.pluginId !in installedIds }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.plugin)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.about_section_plugins),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium,
                )
                if (installedPlugins.isEmpty()) {
                    Text(
                        text = stringResource(R.string.no_plugin_found),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    for (plugin in installedPlugins) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    runCatching {
                                        context.startActivity(
                                            Intent(
                                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", plugin.packageName, null),
                                            )
                                        )
                                    }
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Rounded.Extension, contentDescription = null)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${plugin.pluginId} (${plugin.provider})", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = "v${plugin.version}",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }

                if (notInstalledPlugins.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = stringResource(R.string.plugin_not_installed),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    for (entry in notInstalledPlugins) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(entry.downloadSource.downloadLink)))
                                    }
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.displayName, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = stringResource(R.string.plugin_not_installed_summary),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.ok))
            }
        },
    )
}
