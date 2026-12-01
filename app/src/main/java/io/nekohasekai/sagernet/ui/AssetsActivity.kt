package io.nekohasekai.sagernet.ui

import android.os.Bundle
import android.provider.OpenableColumns
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import io.nekohasekai.sagernet.ui.components.AppLoadingIndicator
import io.nekohasekai.sagernet.ui.components.AppMotion
import io.nekohasekai.sagernet.ui.components.animateItemExpressive
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.AssetEntity
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.AppDialog
import io.nekohasekai.sagernet.ui.components.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.ExpressiveEmptyState
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.ExpressiveIconBadge
import io.nekohasekai.sagernet.ui.components.ExpressiveSurfaceItem
import io.nekohasekai.sagernet.ui.components.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.rememberBlurBackdrop
import libcore.Libcore
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AssetsActivity : ThemedActivity() {

    private val builtInAssets = setOf("geoip.db", "geosite.db")

    private fun resolveProviderUrls(): Pair<String, String> = when (DataStore.rulesProvider) {
        1 -> "https://github.com/soffchen/sing-geoip/releases/latest/download/geoip.db" to
            "https://github.com/soffchen/sing-geosite/releases/latest/download/geosite.db"
        2 -> "https://github.com/Chocolate4U/Iran-sing-box-rules/releases/latest/download/geoip.db" to
            "https://github.com/Chocolate4U/Iran-sing-box-rules/releases/latest/download/geosite.db"
        3 -> "https://github.com/L11R/Antizapret-sing-box-geo/releases/latest/download/geoip.db" to
            "https://github.com/L11R/Antizapret-sing-box-geo/releases/latest/download/geosite.db"
        4 -> DataStore.rulesGeoipUrl.trim().ifEmpty {
            "https://github.com/SagerNet/sing-geoip/releases/latest/download/geoip.db"
        } to DataStore.rulesGeositeUrl.trim().ifEmpty {
            "https://github.com/SagerNet/sing-geosite/releases/latest/download/geosite.db"
        }
        else -> "https://github.com/SagerNet/sing-geoip/releases/latest/download/geoip.db" to
            "https://github.com/SagerNet/sing-geosite/releases/latest/download/geosite.db"
    }

    private fun downloadToFile(url: String, dest: File) {
        val client = Libcore.newHttpClient().apply {
            if (DataStore.serviceState.started) {
                trySocks5(DataStore.mixedPort)
            }
        }
        try {
            val req = client.newRequest().apply {
                setURL(url)
                setUserAgent("MeowBox")
            }
            val resp = req.execute()
            val tmp = File(dest.parentFile, "${dest.name}.tmp")
            resp.writeTo(tmp.absolutePath)
            if (tmp.exists() && tmp.length() > 0L) {
                if (dest.exists()) dest.delete()
                tmp.renameTo(dest)
                val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                File(dest.parentFile, "${dest.nameWithoutExtension}.version.txt").writeText(stamp)
            } else {
                tmp.delete()
                error("Empty download response")
            }
        } finally {
            client.close()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setComposeContent {
            val context = LocalContext.current
            val assetsDir = remember { getExternalFilesDir(null) ?: filesDir }

            fun loadAssets(): List<File> {
                val custom = assetsDir.listFiles()
                    ?.filter {
                        it.isFile &&
                            it.name !in builtInAssets &&
                            (it.name.endsWith(".db") || it.name.endsWith(".srs") || it.name.endsWith(".dat") || it.name.endsWith(".json"))
                    }
                    ?.sortedBy { it.name }
                    ?: emptyList()
                return listOf(File(assetsDir, "geoip.db"), File(assetsDir, "geosite.db")) + custom
            }

            var files by remember { mutableStateOf(loadAssets()) }
            var updating by remember { mutableStateOf(false) }
            var showUrlDialog by remember { mutableStateOf(false) }

            fun reload() {
                files = loadAssets()
            }

            fun updateBuiltIn(targetName: String? = null) {
                if (updating) return
                updating = true
                showComposeSnackbar(context.getString(R.string.assets_updating))
                runOnDefaultDispatcher {
                    try {
                        val (geoipUrl, geositeUrl) = resolveProviderUrls()
                        if (targetName == null || targetName == "geoip.db") {
                            downloadToFile(geoipUrl, File(assetsDir, "geoip.db"))
                        }
                        if (targetName == null || targetName == "geosite.db") {
                            downloadToFile(geositeUrl, File(assetsDir, "geosite.db"))
                        }
                        onMainDispatcher {
                            updating = false
                            reload()
                            showComposeSnackbar(context.getString(R.string.assets_updated))
                        }
                    } catch (e: Exception) {
                        onMainDispatcher {
                            updating = false
                            showComposeSnackbar(e.readableMessage)
                        }
                    }
                }
            }

            val importLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    runOnDefaultDispatcher {
                        try {
                            val displayName = contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
                            }?.takeIf { it.isNotBlank() }
                                ?: uri.lastPathSegment?.substringAfterLast('/')?.substringAfter(':')
                                ?: "custom_rule.srs"
                            val outFile = File(assetsDir, displayName)
                            contentResolver.openInputStream(uri)?.use { input ->
                                outFile.outputStream().use { output -> input.copyTo(output) }
                            }
                            onMainDispatcher {
                                reload()
                                showComposeSnackbar("Imported $displayName")
                            }
                        } catch (e: Exception) {
                            onMainDispatcher { showComposeSnackbar(e.readableMessage) }
                        }
                    }
                }
            }

            val backdrop = rememberBlurBackdrop()
            val topInset = floatingTopBarSpace()
            val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(screenContainerColor()),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .blurBackdropSource(backdrop),
                ) {
                    if (files.isEmpty()) {
                        ExpressiveEmptyState(
                            icon = Icons.Rounded.FolderZip,
                            title = stringResource(R.string.route_manage_assets),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = topInset, bottom = navBarInset),
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = topInset + 16.dp,
                                bottom = navBarInset + 16.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            itemsIndexed(files, key = { _, f -> f.absolutePath }) { idx, file ->
                                val pos = when {
                                    files.size == 1 -> ExpressiveGroupPosition.SINGLE
                                    idx == 0 -> ExpressiveGroupPosition.TOP
                                    idx == files.lastIndex -> ExpressiveGroupPosition.BOTTOM
                                    else -> ExpressiveGroupPosition.MIDDLE
                                }
                                val isBuiltIn = file.name in builtInAssets
                                val versionFile = File(assetsDir, "${file.nameWithoutExtension}.version.txt")
                                val versionText = remember(file.lastModified(), versionFile.lastModified()) {
                                    if (versionFile.isFile) versionFile.readText().trim().takeIf { it.isNotBlank() } else null
                                }
                                val subtitle = when {
                                    !file.exists() -> stringResource(R.string.not_set)
                                    versionText != null -> "$versionText • ${Formatter.formatFileSize(context, file.length())}"
                                    else -> Formatter.formatFileSize(context, file.length())
                                }
                                ExpressiveSurfaceItem(position = pos, modifier = animateItemExpressive()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        ExpressiveIconBadge(icon = Icons.Rounded.FolderZip)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = file.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        if (isBuiltIn) {
                                            IconButton(
                                                enabled = !updating,
                                                onClick = hapticClick { updateBuiltIn(file.name) },
                                            ) {
                                                Icon(Icons.Rounded.Download, contentDescription = stringResource(R.string.assets_update_all))
                                            }
                                        } else {
                                            val savedAsset = remember(file.name, files) {
                                                SagerDatabase.assetDao.get(file.name)
                                            }
                                            if (savedAsset != null && savedAsset.url.isNotBlank()) {
                                                IconButton(
                                                    enabled = !updating,
                                                    onClick = hapticClick {
                                                        updating = true
                                                        runOnDefaultDispatcher {
                                                            try {
                                                                downloadToFile(savedAsset.url, file)
                                                                val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                                                SagerDatabase.assetDao.update(
                                                                    savedAsset.copy(
                                                                        version = stamp,
                                                                        lastUpdated = System.currentTimeMillis(),
                                                                    )
                                                                )
                                                                onMainDispatcher {
                                                                    updating = false
                                                                    reload()
                                                                    showComposeSnackbar("Updated ${file.name}")
                                                                }
                                                            } catch (e: Exception) {
                                                                onMainDispatcher {
                                                                    updating = false
                                                                    showComposeSnackbar(e.readableMessage)
                                                                }
                                                            }
                                                        }
                                                    },
                                                ) {
                                                    Icon(Icons.Rounded.Download, contentDescription = stringResource(R.string.assets_update_all))
                                                }
                                            }
                                            if (file.exists()) {
                                                IconButton(onClick = hapticClick {
                                                    file.delete()
                                                    File(assetsDir, "${file.nameWithoutExtension}.version.txt").delete()
                                                    runOnDefaultDispatcher {
                                                        SagerDatabase.assetDao.delete(file.name)
                                                        onMainDispatcher { reload() }
                                                    }
                                                }) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.delete))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                FloatingTopBar(
                    backdrop = backdrop,
                    title = stringResource(R.string.route_manage_assets),
                    onBack = { finish() },
                    actions = {
                        val motionScheme = MaterialTheme.motionScheme
                        AnimatedContent(
                            targetState = updating,
                            transitionSpec = { AppMotion.pop(motionScheme) },
                            label = "assetsUpdatingIcon",
                        ) { isUpdating ->
                            if (isUpdating) {
                                AppLoadingIndicator(
                                    modifier = Modifier.padding(horizontal = 12.dp).size(24.dp),
                                )
                            } else {
                                IconButton(onClick = hapticClick { updateBuiltIn(null) }) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.assets_update_all))
                                }
                            }
                        }
                        IconButton(onClick = hapticClick { showUrlDialog = true }) {
                            Icon(Icons.Rounded.CloudDownload, contentDescription = stringResource(R.string.assets_download_url))
                        }
                        IconButton(onClick = hapticClick { importLauncher.launch(arrayOf("*/*")) }) {
                            Icon(Icons.Rounded.FileOpen, contentDescription = stringResource(R.string.action_import_file))
                        }
                    },
                    modifier = Modifier.align(Alignment.TopCenter),
                )

                SnackbarHost(
                    hostState = composeSnackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding(),
                )
            }

            if (showUrlDialog) {
                val nameState = rememberTextFieldState()
                val urlState = rememberTextFieldState()
                AppDialog(
                    icon = Icons.Rounded.CloudDownload,
                    title = stringResource(R.string.assets_download_url),
                    onDismiss = { showUrlDialog = false },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.pref_help_assets_download_url),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedTextField(
                                state = nameState,
                                label = { Text(stringResource(R.string.assets_filename)) },
                                lineLimits = TextFieldLineLimits.SingleLine,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                state = urlState,
                                label = { Text(stringResource(R.string.assets_url)) },
                                lineLimits = TextFieldLineLimits.SingleLine,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    },
                    confirmButton = {
                        DialogConfirmButton(stringResource(android.R.string.ok)) {
                            val rawUrl = urlState.text.toString().trim()
                            val rawName = nameState.text.toString().trim().ifEmpty {
                                rawUrl.substringAfterLast('/').substringBefore('?').ifBlank { "custom.srs" }
                            }
                            showUrlDialog = false
                            if (rawUrl.isNotBlank()) {
                                updating = true
                                runOnDefaultDispatcher {
                                    try {
                                        downloadToFile(rawUrl, File(assetsDir, rawName))
                                        val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                        SagerDatabase.assetDao.create(
                                            AssetEntity(
                                                url = rawUrl,
                                                name = rawName,
                                                version = stamp,
                                                lastUpdated = System.currentTimeMillis(),
                                            )
                                        )
                                        onMainDispatcher {
                                            updating = false
                                            reload()
                                            showComposeSnackbar("Downloaded $rawName")
                                        }
                                    } catch (e: Exception) {
                                        onMainDispatcher {
                                            updating = false
                                            showComposeSnackbar(e.readableMessage)
                                        }
                                    }
                                }
                            }
                        }
                    },
                    dismissButton = {
                        DialogCancelButton(stringResource(android.R.string.cancel)) {
                            showUrlDialog = false
                        }
                    },
                )
            }
        }
    }
}
