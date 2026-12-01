package io.nekohasekai.sagernet.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.components.AppMotion
import io.nekohasekai.sagernet.ui.components.BlurContentBox
import io.nekohasekai.sagernet.ui.components.ExpressiveEmptyState
import io.nekohasekai.sagernet.ui.components.FloatingSearchBar
import io.nekohasekai.sagernet.ui.components.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.LocalBottomInset
import io.nekohasekai.sagernet.ui.components.contentTopPadding
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.rememberBlurBackdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import libcore.Libcore
import moe.matsuri.nb4a.utils.SendLog

@Composable
fun LogcatScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var logLines by remember { mutableStateOf<List<String>>(emptyList()) }
    var searchActive by remember { mutableStateOf(false) }
    var filterQuery by remember { mutableStateOf("") }

    fun reloadLogs() {
        scope.launch {
            val maxLines = DataStore.logMaxLine.coerceIn(64, 50000)
            val maxBytes = (maxLines * 256).coerceIn(50 * 1024, 2 * 1024 * 1024)
            val raw = withContext(Dispatchers.IO) {
                runCatching { String(SendLog.getNekoLog(maxBytes.toLong())) }.getOrDefault("")
            }
            val parsed = raw.lines().filter { it.isNotBlank() }
            logLines = if (parsed.size > maxLines) parsed.takeLast(maxLines) else parsed
            if (logLines.isNotEmpty()) {
                listState.scrollToItem(logLines.lastIndex)
            }
        }
    }

    LaunchedEffect(Unit) { reloadLogs() }

    val visibleLines = remember(logLines, filterQuery) {
        if (filterQuery.isBlank()) logLines
        else logLines.filter { it.contains(filterQuery, ignoreCase = true) }
    }

    BackHandler(enabled = searchActive) {
        searchActive = false
        filterQuery = ""
    }

    val parentBottomInset = LocalBottomInset.current
    val topBackdrop = rememberBlurBackdrop()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            AnimatedContent(
                targetState = searchActive,
                transitionSpec = { AppMotion.fadeThrough() },
                label = "logcatTopBarMode",
            ) { searching ->
                if (searching) {
                    FloatingSearchBar(
                        backdrop = topBackdrop,
                        query = filterQuery,
                        onQueryChange = { filterQuery = it },
                        placeholder = stringResource(R.string.search),
                        autoFocus = true,
                        onBack = {
                            searchActive = false
                            filterQuery = ""
                        },
                    )
                } else {
                    FloatingTopBar(
                        backdrop = topBackdrop,
                        title = null,
                        onBack = onBack,
                        actions = {
                            IconButton(onClick = hapticClick { searchActive = true }) {
                                Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.search))
                            }
                            IconButton(onClick = hapticClick { reloadLogs() }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                            }
                            IconButton(onClick = hapticClick {
                                runOnDefaultDispatcher {
                                    SendLog.sendLog(context, "MeowBox")
                                }
                            }) {
                                Icon(Icons.Rounded.Share, contentDescription = "Send Log")
                            }
                            IconButton(onClick = hapticClick {
                                runOnDefaultDispatcher {
                                    try {
                                        Libcore.nekoLogClear()
                                        Runtime.getRuntime().exec("/system/bin/logcat -c")
                                        onMainDispatcher { logLines = emptyList() }
                                    } catch (e: Exception) {
                                        onMainDispatcher { onShowMessage(e.readableMessage) }
                                    }
                                }
                            }) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear")
                            }
                        },
                    )
                }
            }
        },
    ) { pad ->
        BlurContentBox(
            pad = pad,
            backdrop = topBackdrop,
            overrideBottomInset = parentBottomInset,
        ) {
            val bottomInset = LocalBottomInset.current
            AnimatedContent(
                targetState = visibleLines.isEmpty(),
                transitionSpec = { AppMotion.fadeThrough() },
                label = "logcatEmptyTransition",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = contentTopPadding(), bottom = bottomInset + 16.dp),
            ) { isEmpty ->
                if (isEmpty) {
                    ExpressiveEmptyState(
                        icon = Icons.Rounded.Terminal,
                        title = stringResource(R.string.menu_log),
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        tonalElevation = 1.dp,
                    ) {
                        SelectionContainer {
                            LazyColumn(
                                state = listState,
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                items(visibleLines) { line ->
                                    val lineColor = when {
                                        line.contains("ERROR[") || line.contains(" [Error]") -> Color(0xFFEF5350)
                                        line.contains("WARN[") || line.contains(" [Warning]") -> Color(0xFFFFA726)
                                        line.contains("INFO[") || line.contains(" [Info]") -> Color(0xFF66BB6A)
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    Text(
                                        text = line,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                        color = lineColor,
                                        modifier = Modifier.fillMaxWidth(),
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
