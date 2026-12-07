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
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.aidl.ILogCallback
import io.nekohasekai.sagernet.aidl.ISagerNetService
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.bg.SagerConnection
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ktx.runOnMainDispatcher
import io.nekohasekai.sagernet.ui.components.AppMotion
import io.nekohasekai.sagernet.ui.components.ExpressiveEmptyState
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.BlurContentBox
import io.nekohasekai.sagernet.ui.components.navigation.FloatingMorphTopBar
import io.nekohasekai.sagernet.ui.components.navigation.FloatingSearchBar
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import io.nekohasekai.sagernet.ui.components.navigation.contentTopPadding
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import libcore.Libcore
import moe.matsuri.nb4a.utils.LogFormatter
import moe.matsuri.nb4a.utils.SendLog
import androidx.compose.material3.IconButtonDefaults

private typealias ParsedLogLine = LogFormatter.ParsedLogLine

private fun parseFallbackLogLines(lines: List<String>): List<ParsedLogLine> {
    var currentLevel = 4
    return lines.mapNotNull { raw ->
        val clean = LogFormatter.sanitizeLogLine(raw)
        if (clean.isBlank()) return@mapNotNull null
        val detected = LogFormatter.detectLogLevel(clean)
        if (detected != null) {
            currentLevel = detected
        }
        LogFormatter.parseLogLine(clean, currentLevel)
    }
}

@Composable
fun LogcatScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var logLines by remember { mutableStateOf<List<ParsedLogLine>>(emptyList()) }
    var logRevision by remember { mutableLongStateOf(0L) }
    var pendingClear by remember { mutableStateOf(false) }
    var activeLogLevel by remember { mutableIntStateOf(DataStore.logLevel.coerceIn(0, 6)) }
    var searchActive by remember { mutableStateOf(false) }
    var filterQuery by remember { mutableStateOf("") }
    var boundService by remember { mutableStateOf<ISagerNetService?>(null) }

    val logCallback = remember {
        object : ILogCallback.Stub() {
            override fun onLogs(reset: Boolean, levels: IntArray?, messages: Array<out String>?) {
                val lvls = levels ?: IntArray(0)
                val msgs = messages ?: emptyArray()
                val incoming = ArrayList<ParsedLogLine>(minOf(lvls.size, msgs.size))
                for (i in 0 until minOf(lvls.size, msgs.size)) {
                    val msg = LogFormatter.sanitizeLogLine(msgs[i])
                    if (msg.isNotBlank()) {
                        incoming.add(LogFormatter.parseLogLine(msg, lvls[i]))
                    }
                }
                val maxLines = DataStore.logMaxLine.coerceIn(64, 50000)
                runOnMainDispatcher {
                    if (reset) {
                        if (pendingClear) {
                            pendingClear = false
                            logLines = if (incoming.size > maxLines) incoming.takeLast(maxLines) else incoming
                            logRevision++
                        } else if (incoming.isNotEmpty()) {
                            logLines = if (incoming.size > maxLines) incoming.takeLast(maxLines) else incoming
                            logRevision++
                        }
                        // If reset arrives with empty incoming (e.g. fresh service start before first log),
                        // keep existing fallback neko.log entries instead of wiping the screen.
                    } else if (incoming.isNotEmpty()) {
                        val merged = ArrayList<ParsedLogLine>(logLines.size + incoming.size)
                        merged.addAll(logLines)
                        merged.addAll(incoming)
                        logLines = if (merged.size > maxLines) merged.takeLast(maxLines) else merged
                        logRevision++
                    }
                }
            }
        }
    }

    fun loadFallbackFileLogs() {
        scope.launch {
            val maxLines = DataStore.logMaxLine.coerceIn(64, 50000)
            val maxBytes = (maxLines * 256).coerceIn(50 * 1024, 2 * 1024 * 1024)
            val raw = withContext(Dispatchers.IO) {
                runCatching { String(SendLog.getNekoLog(maxBytes.toLong())) }.getOrDefault("")
            }
            val nonBlank = raw.lines().filter { it.isNotBlank() }
            val trimmed = if (nonBlank.size > maxLines) nonBlank.takeLast(maxLines) else nonBlank
            val parsed = parseFallbackLogLines(trimmed)
            if (parsed.isNotEmpty()) {
                logLines = parsed
                logRevision++
            }
        }
    }

    fun reloadLogs() {
        activeLogLevel = DataStore.logLevel.coerceIn(0, 6)
        val svc = boundService
        if (svc != null) {
            runCatching {
                svc.unregisterLogCallback(logCallback)
                svc.registerLogCallback(logCallback)
            }.onFailure {
                loadFallbackFileLogs()
            }
        } else {
            loadFallbackFileLogs()
        }
    }

    // Immediately load existing neko.log history so logs are never blank on open or when VPN is stopped
    LaunchedEffect(Unit) {
        loadFallbackFileLogs()
    }

    // Subscribe to live sing-box logRing stream via SagerConnection (falls back to neko.log when stopped)
    DisposableEffect(context) {
        val connection = SagerConnection(SagerConnection.CONNECTION_ID_LOGCAT, listenForDeath = false)
        connection.connect(
            context,
            object : SagerConnection.Callback {
                override fun stateChanged(state: BaseService.State, profileName: String?, msg: String?) {}

                override fun onServiceConnected(service: ISagerNetService) {
                    boundService = service
                    runCatching { service.registerLogCallback(logCallback) }
                        .onFailure { loadFallbackFileLogs() }
                }

                override fun onServiceDisconnected() {
                    boundService = null
                }
            },
        )
        onDispose {
            runCatching { boundService?.unregisterLogCallback(logCallback) }
            boundService = null
            connection.disconnect(context)
        }
    }

    val visibleLines = remember(logLines, activeLogLevel, filterQuery) {
        logLines.filter { entry ->
            entry.level <= activeLogLevel &&
                (filterQuery.isBlank() || entry.text.contains(filterQuery, ignoreCase = true))
        }
    }

    val isNearBottom by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf true
            lastVisible >= info.totalItemsCount - 2
        }
    }

    LaunchedEffect(logRevision, visibleLines.size) {
        if (visibleLines.isNotEmpty() && isNearBottom) {
            listState.scrollToItem(visibleLines.lastIndex)
        }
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
            FloatingMorphTopBar(
                searchActive = searchActive,
                searchQuery = filterQuery,
                onSearchQueryChange = { filterQuery = it },
                searchPlaceholder = stringResource(R.string.search),
                onSearchClose = {
                    searchActive = false
                    filterQuery = ""
                },
                backdrop = topBackdrop,
                title = null,
                onBack = onBack,
                actions = {
                    IconButton(onClick = hapticClick { searchActive = true }, shapes = IconButtonDefaults.shapes()) {
                        Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.search))
                    }
                    IconButton(onClick = hapticClick { reloadLogs() }, shapes = IconButtonDefaults.shapes()) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(
                        onClick = hapticClick {
                            runOnDefaultDispatcher {
                                SendLog.sendLog(context, "MeowBox")
                            }
                        },
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "Send Log")
                    }
                    IconButton(
                        onClick = hapticClick {
                            runOnDefaultDispatcher {
                                try {
                                    onMainDispatcher { pendingClear = true }
                                    boundService?.clearLogs()
                                    Libcore.nekoLogClear()
                                    runCatching { Runtime.getRuntime().exec("/system/bin/logcat -c") }
                                    onMainDispatcher {
                                        logLines = emptyList()
                                        logRevision++
                                        pendingClear = false
                                    }
                                } catch (e: Exception) {
                                    onMainDispatcher { onShowMessage(e.readableMessage) }
                                }
                            }
                        },
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear")
                    }
                },
            )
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
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                items(visibleLines) { entry ->
                                    val levelColor = when (entry.level) {
                                        0, 1, 2 -> Color(0xFFEF5350)
                                        3 -> Color(0xFFFFA726)
                                        4 -> Color(0xFF66BB6A)
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                    }
                                    val bodyColor = when (entry.level) {
                                        0, 1, 2 -> Color(0xFFEF9A9A)
                                        3 -> Color(0xFFFFCC80)
                                        4 -> MaterialTheme.colorScheme.onSurface
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                    val formatted = buildAnnotatedString {
                                        withStyle(SpanStyle(color = levelColor, fontWeight = FontWeight.SemiBold)) {
                                            append(LogFormatter.levelShortLabel(entry.level))
                                        }
                                        if (!entry.timeTag.isNullOrBlank()) {
                                            withStyle(SpanStyle(color = mutedColor)) {
                                                append(" ")
                                                append(entry.timeTag)
                                            }
                                        }
                                        withStyle(SpanStyle(color = mutedColor)) {
                                            append(" │ ")
                                        }
                                        withStyle(SpanStyle(color = bodyColor)) {
                                            append(entry.body)
                                        }
                                    }
                                    Text(
                                        text = formatted,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.5.sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 4.dp),
                                    )
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f),
                                        thickness = 0.5.dp,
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
