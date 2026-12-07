package io.nekohasekai.sagernet.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import io.nekohasekai.sagernet.ui.components.navigation.contentTopPadding
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.theme.Icon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import libcore.Libcore
import moe.matsuri.nb4a.utils.LogFormatter
import moe.matsuri.nb4a.utils.SendLog

private typealias ParsedLogLine = LogFormatter.ParsedLogLine

private fun parseFallbackLogLines(lines: List<String>): List<ParsedLogLine> {
    var currentLevel = 4
    return lines.mapNotNull { raw ->
        if (raw.isBlank()) return@mapNotNull null
        val detected = LogFormatter.detectLogLevel(raw)
        if (detected != null) {
            currentLevel = detected
        }
        ParsedLogLine(text = raw, level = currentLevel)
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
    var paused by remember { mutableStateOf(false) }
    var autoScroll by remember { mutableStateOf(true) }
    var fabExpanded by remember { mutableStateOf(true) }
    var activeLogLevel by remember { mutableIntStateOf(DataStore.logLevel.coerceIn(0, 6)) }
    var searchActive by remember { mutableStateOf(false) }
    var filterQuery by remember { mutableStateOf("") }
    var boundService by remember { mutableStateOf<ISagerNetService?>(null) }

    val isAtBottom by remember {
        derivedStateOf {
            !listState.canScrollForward
        }
    }

    val queryLowerCase by remember(filterQuery) {
        derivedStateOf { filterQuery.takeIf { it.isNotBlank() }?.lowercase() }
    }

    val logCallback = remember {
        object : ILogCallback.Stub() {
            override fun onLogs(reset: Boolean, levels: IntArray?, messages: Array<out String>?) {
                val lvls = levels ?: IntArray(0)
                val msgs = messages ?: emptyArray()
                val incoming = ArrayList<ParsedLogLine>(minOf(lvls.size, msgs.size))
                for (i in 0 until minOf(lvls.size, msgs.size)) {
                    val msg = msgs[i]
                    if (msg.isNotBlank()) {
                        incoming.add(ParsedLogLine(text = msg, level = lvls[i]))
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
                    } else if (incoming.isNotEmpty() && !paused) {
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

    LaunchedEffect(Unit) {
        loadFallbackFileLogs()
    }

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

    val visibleLines = remember(logLines, activeLogLevel, queryLowerCase) {
        val q = queryLowerCase
        logLines.filter { entry ->
            entry.level <= activeLogLevel &&
                (q == null || LogFormatter.stripAnsi(entry.text).contains(q, ignoreCase = true))
        }
    }

    LaunchedEffect(listState) {
        var wasScrolling = false
        var prevIndex = 0
        var prevOffset = 0
        snapshotFlow {
            Triple(listState.isScrollInProgress, listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset)
        }.collect { (isScrolling, idx, offset) ->
            if (isScrolling) {
                if (wasScrolling) {
                    val scrollingDown = idx > prevIndex || (idx == prevIndex && offset > prevOffset)
                    val scrollingUp = idx < prevIndex || (idx == prevIndex && offset < prevOffset)
                    if (scrollingDown) fabExpanded = false
                    else if (scrollingUp) fabExpanded = true
                }
                wasScrolling = true
                prevIndex = idx
                prevOffset = offset
            } else if (wasScrolling) {
                autoScroll = isAtBottom
                if (isAtBottom) fabExpanded = true
                wasScrolling = false
            }
        }
    }

    LaunchedEffect(logRevision, visibleLines.size) {
        if (visibleLines.isEmpty()) {
            autoScroll = true
            return@LaunchedEffect
        }
        if (!paused && autoScroll) {
            listState.scrollToItem(visibleLines.lastIndex)
        }
    }

    BackHandler(enabled = searchActive) {
        searchActive = false
        filterQuery = ""
    }

    val parentBottomInset = LocalBottomInset.current
    val topBackdrop = rememberBlurBackdrop()

    Box(modifier = Modifier.fillMaxSize()) {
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
                modifier = Modifier.fillMaxSize(),
            ) { isEmpty ->
                if (isEmpty) {
                    ExpressiveEmptyState(
                        icon = Icons.Rounded.Terminal,
                        title = stringResource(R.string.menu_log),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = contentTopPadding(), bottom = bottomInset + 16.dp),
                    )
                } else {
                    SelectionContainer {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 8.dp,
                                end = 8.dp,
                                top = contentTopPadding(),
                                bottom = bottomInset + 140.dp,
                            ),
                        ) {
                            itemsIndexed(
                                items = visibleLines,
                                key = { index, _ -> index },
                                contentType = { _, _ -> 0 },
                            ) { _, entry ->
                                LogCard(
                                    logLine = entry.text,
                                    highlightQuery = queryLowerCase,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (visibleLines.isNotEmpty()) {
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(16.dp),
        ) {
            AnimatedVisibility(
                visible = !isAtBottom,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
            ) {
                SmallFloatingActionButton(
                    onClick = hapticClick {
                        autoScroll = true
                        scope.launch { listState.animateScrollToItem(visibleLines.lastIndex) }
                    },
                    shape = RoundedCornerShape(12.dp),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Scroll to bottom")
                }
            }
            ExtendedFloatingActionButton(
                onClick = hapticClick {
                    paused = !paused
                    if (!paused && isAtBottom) {
                        autoScroll = true
                    }
                },
                expanded = fabExpanded,
                shape = RoundedCornerShape(16.dp),
                icon = {
                    Icon(
                        if (paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = stringResource(if (paused) R.string.logcat_resume else R.string.logcat_pause),
                    )
                },
                text = {
                    Text(stringResource(if (paused) R.string.logcat_resume else R.string.logcat_pause))
                },
            )
        }
    }
    }
}

@Composable
private fun LogCard(
    modifier: Modifier = Modifier,
    logLine: String,
    highlightQuery: String? = null,
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Text(
            text = LogFormatter.ansiEscape(logLine, highlightQuery),
            modifier = Modifier.padding(12.dp),
        )
    }
}
