package io.nekohasekai.sagernet.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import io.nekohasekai.sagernet.fmt.PluginEntry
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.ExpressiveIconBadge
import io.nekohasekai.sagernet.ui.components.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.expressiveGroupShape
import io.nekohasekai.sagernet.ui.components.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.loadInstalledPluginOptions
import io.nekohasekai.sagernet.ui.components.rememberBlurBackdrop
import io.nekohasekai.sagernet.utils.PackageCache

class PluginManagerActivity : ThemedActivity() {

    private var refreshTrigger = mutableStateOf(0)

    override fun onResume() {
        super.onResume()
        PackageCache.reload()
        refreshTrigger.value++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setComposeContent {
            val context = LocalContext.current
            val backdrop = rememberBlurBackdrop()
            val topSpace = floatingTopBarSpace()
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val tick by refreshTrigger

            val installedPlugins = remember(tick) { loadInstalledPluginOptions() }
            val notInstalledPlugins = remember(installedPlugins) {
                val installedIds = installedPlugins.mapTo(HashSet()) { it.pluginId }
                PluginEntry.values().filter { it.pluginId !in installedIds }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(screenContainerColor()),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .blurBackdropSource(backdrop),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = topSpace + 8.dp,
                        bottom = navBottom + 24.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    item(key = "header_installed") {
                        PluginSectionHeader(stringResource(R.string.about_section_plugins))
                    }

                    if (installedPlugins.isEmpty()) {
                        item(key = "empty_installed") {
                            val shape = expressiveGroupShape(ExpressiveGroupPosition.SINGLE)
                            Surface(
                                shape = shape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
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
                        }
                    } else {
                        itemsIndexed(
                            items = installedPlugins,
                            key = { _, item -> "inst_${item.packageName}" },
                        ) { index, plugin ->
                            PluginListRow(
                                position = pluginRowPosition(index, installedPlugins.size),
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

                    if (notInstalledPlugins.isNotEmpty()) {
                        item(key = "spacer_avail") {
                            Spacer(Modifier.height(16.dp))
                        }
                        item(key = "header_avail") {
                            PluginSectionHeader(stringResource(R.string.plugin_not_installed))
                        }
                        itemsIndexed(
                            items = notInstalledPlugins,
                            key = { _, item -> "avail_${item.pluginId}" },
                        ) { index, entry ->
                            PluginListRow(
                                position = pluginRowPosition(index, notInstalledPlugins.size),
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

                FloatingTopBar(
                    title = stringResource(R.string.plugin),
                    onBack = { finish() },
                    backdrop = backdrop,
                    actions = {
                        IconButton(
                            onClick = hapticClick {
                                PackageCache.reload()
                                refreshTrigger.value++
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.update),
                            )
                        }
                    },
                )
            }
        }
    }
}

private fun pluginRowPosition(index: Int, total: Int): ExpressiveGroupPosition = when {
    total <= 1 -> ExpressiveGroupPosition.SINGLE
    index == 0 -> ExpressiveGroupPosition.TOP
    index == total - 1 -> ExpressiveGroupPosition.BOTTOM
    else -> ExpressiveGroupPosition.MIDDLE
}

@Composable
private fun PluginSectionHeader(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        modifier = Modifier.padding(start = 6.dp, top = 4.dp, bottom = 8.dp),
    )
}

@Composable
private fun PluginListRow(
    position: ExpressiveGroupPosition,
    icon: ImageVector,
    iconContainerColor: Color,
    iconContentColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val shape = expressiveGroupShape(position)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = hapticClick(onClick)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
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
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
