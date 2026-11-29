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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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

private fun positionForIndex(index: Int, total: Int): ExpressiveGroupPosition = when {
    total <= 1 -> ExpressiveGroupPosition.SINGLE
    index == 0 -> ExpressiveGroupPosition.TOP
    index == total - 1 -> ExpressiveGroupPosition.BOTTOM
    else -> ExpressiveGroupPosition.MIDDLE
}

@Composable
private fun DialogSectionTitle(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 4.dp),
    )
}

@Composable
private fun DialogSegmentedCard(
    position: ExpressiveGroupPosition,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = expressiveGroupShape(position)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        content()
    }
}

@Composable
private fun DialogPluginRow(
    position: ExpressiveGroupPosition,
    icon: ImageVector,
    iconContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    iconContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit = {
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    },
) {
    DialogSegmentedCard(position = position, onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ExpressiveIconBadge(
                icon = icon,
                containerColor = iconContainerColor,
                contentColor = iconContentColor,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            trailing()
        }
    }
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
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        title = {
            Text(
                text = stringResource(R.string.custom_plugin_approved_ids),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        state = manualInputState,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        placeholder = { Text(stringResource(R.string.custom_plugin_approved_ids_input_hint)) },
                        lineLimits = TextFieldLineLimits.SingleLine,
                    )
                    FilledTonalIconButton(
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
                    DialogSectionTitle(stringResource(R.string.custom_plugin_approved_ids_installed))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        installedPlugins.forEachIndexed { index, plugin ->
                            val checked = plugin.pluginId in approvedIds
                            val toggle = {
                                saveIds(if (checked) approvedIds - plugin.pluginId else approvedIds + plugin.pluginId)
                            }
                            DialogSegmentedCard(
                                position = positionForIndex(index, installedPlugins.size),
                                onClick = toggle,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Checkbox(checked = checked, onCheckedChange = { toggle() })
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = plugin.pluginId,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${plugin.packageName} (${plugin.provider}, v${plugin.version})",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (manualIds.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    DialogSectionTitle(stringResource(R.string.custom_plugin_approved_ids_manual))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        manualIds.forEachIndexed { index, id ->
                            DialogSegmentedCard(position = positionForIndex(index, manualIds.size)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    ExpressiveIconBadge(
                                        icon = Icons.Rounded.Security,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                    Text(
                                        text = id,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    IconButton(onClick = { saveIds(approvedIds - id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.delete))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            FilledTonalButton(onClick = onDismiss) {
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
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        title = {
            Text(
                text = stringResource(R.string.plugin),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DialogSectionTitle(stringResource(R.string.about_section_plugins))
                if (installedPlugins.isEmpty()) {
                    DialogSegmentedCard(position = ExpressiveGroupPosition.SINGLE) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ExpressiveIconBadge(
                                icon = Icons.Rounded.Extension,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = stringResource(R.string.no_plugin_found),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        installedPlugins.forEachIndexed { index, plugin ->
                            DialogPluginRow(
                                position = positionForIndex(index, installedPlugins.size),
                                icon = Icons.Rounded.Extension,
                                iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                iconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                title = "${plugin.pluginId} (${plugin.provider})",
                                subtitle = "v${plugin.version}",
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(
                                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", plugin.packageName, null),
                                            )
                                        )
                                    }
                                },
                            )
                        }
                    }
                }

                if (notInstalledPlugins.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    DialogSectionTitle(stringResource(R.string.plugin_not_installed))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        notInstalledPlugins.forEachIndexed { index, entry ->
                            DialogPluginRow(
                                position = positionForIndex(index, notInstalledPlugins.size),
                                icon = Icons.Rounded.Download,
                                iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                iconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                title = entry.displayName,
                                subtitle = stringResource(R.string.plugin_not_installed_summary),
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(entry.downloadSource.downloadLink))
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            FilledTonalButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.ok))
            }
        },
    )
}
