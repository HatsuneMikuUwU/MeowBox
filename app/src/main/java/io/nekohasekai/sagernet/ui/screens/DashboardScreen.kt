package io.nekohasekai.sagernet.ui.screens

import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ui.components.AppDialog
import io.nekohasekai.sagernet.ui.components.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.ExpressiveEmptyState
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.ExpressiveIconBadge
import io.nekohasekai.sagernet.ui.components.ExpressivePillBadge
import io.nekohasekai.sagernet.ui.components.ExpressiveSearchField
import io.nekohasekai.sagernet.ui.components.ExpressiveSectionHeader
import io.nekohasekai.sagernet.ui.components.ExpressiveSurfaceItem
import io.nekohasekai.sagernet.ui.components.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.LocalBottomInset
import io.nekohasekai.sagernet.ui.components.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.rememberBlurBackdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private const val CLASH_API_BASE = "http://127.0.0.1:9090"

private data class ClashConnectionItem(
    val id: String,
    val host: String,
    val destinationIp: String,
    val destinationPort: String,
    val sourceIp: String,
    val sourcePort: String,
    val network: String,
    val type: String,
    val rule: String,
    val rulePayload: String,
    val chains: List<String>,
    val upload: Long,
    val download: Long,
    val start: String,
)

private data class ClashProxyGroupItem(
    val name: String,
    val type: String,
    val now: String,
    val members: List<ClashProxyMember>,
)

private data class ClashProxyMember(
    val name: String,
    val type: String,
    val delay: Int,
)

private data class ClashSnapshot(
    val connected: Boolean = false,
    val mode: String = "rule",
    val uploadTotal: Long = 0L,
    val downloadTotal: Long = 0L,
    val memoryBytes: Long = 0L,
    val connections: List<ClashConnectionItem> = emptyList(),
    val groups: List<ClashProxyGroupItem> = emptyList(),
)

private fun clashHttpRequest(method: String, path: String, body: String? = null, timeoutMs: Int = 3000): String? {
    var conn: HttpURLConnection? = null
    return try {
        conn = (URL("$CLASH_API_BASE$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("Accept", "application/json")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
        }
        val code = conn.responseCode
        if (code in 200..299) {
            conn.inputStream?.bufferedReader()?.use { it.readText() } ?: ""
        } else {
            null
        }
    } catch (_: Exception) {
        null
    } finally {
        conn?.disconnect()
    }
}

private fun fetchClashSnapshot(): ClashSnapshot {
    val connRaw = clashHttpRequest("GET", "/connections") ?: return ClashSnapshot(connected = false)
    val connJson = runCatching { JSONObject(connRaw) }.getOrNull() ?: return ClashSnapshot(connected = false)
    val upTotal = connJson.optLong("uploadTotal", 0L)
    val downTotal = connJson.optLong("downloadTotal", 0L)
    val memBytes = connJson.optLong("memory", 0L)

    val connList = mutableListOf<ClashConnectionItem>()
    val arr = connJson.optJSONArray("connections")
    if (arr != null) {
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val meta = o.optJSONObject("metadata") ?: JSONObject()
            val chainsArr = o.optJSONArray("chains")
            val chains = mutableListOf<String>()
            if (chainsArr != null) {
                for (j in 0 until chainsArr.length()) {
                    chains.add(chainsArr.optString(j))
                }
            }
            connList.add(
                ClashConnectionItem(
                    id = o.optString("id"),
                    host = meta.optString("host").ifBlank { meta.optString("destinationIP") },
                    destinationIp = meta.optString("destinationIP"),
                    destinationPort = meta.optString("destinationPort"),
                    sourceIp = meta.optString("sourceIP"),
                    sourcePort = meta.optString("sourcePort"),
                    network = meta.optString("network").uppercase(),
                    type = meta.optString("type"),
                    rule = o.optString("rule"),
                    rulePayload = o.optString("rulePayload"),
                    chains = chains,
                    upload = o.optLong("upload", 0L),
                    download = o.optLong("download", 0L),
                    start = o.optString("start"),
                )
            )
        }
    }

    val cfgRaw = clashHttpRequest("GET", "/configs")
    val mode = cfgRaw?.let { runCatching { JSONObject(it).optString("mode", "rule") }.getOrNull() }
        ?.lowercase()?.ifBlank { "rule" } ?: "rule"

    val groups = mutableListOf<ClashProxyGroupItem>()
    val proxiesRaw = clashHttpRequest("GET", "/proxies")
    if (proxiesRaw != null) {
        val proxiesObj = runCatching { JSONObject(proxiesRaw).optJSONObject("proxies") }.getOrNull()
        if (proxiesObj != null) {
            val groupTypes = setOf("Selector", "URLTest", "Fallback", "LoadBalance")
            val keys = proxiesObj.keys()
            while (keys.hasNext()) {
                val gName = keys.next()
                val gObj = proxiesObj.optJSONObject(gName) ?: continue
                val gType = gObj.optString("type")
                if (gType !in groupTypes) continue
                val now = gObj.optString("now")
                val allArr = gObj.optJSONArray("all") ?: continue
                val members = mutableListOf<ClashProxyMember>()
                for (i in 0 until allArr.length()) {
                    val mName = allArr.optString(i)
                    val mObj = proxiesObj.optJSONObject(mName)
                    val mType = mObj?.optString("type").orEmpty()
                    val hist = mObj?.optJSONArray("history")
                    val lastDelay = if (hist != null && hist.length() > 0) {
                        hist.optJSONObject(hist.length() - 1)?.optInt("delay", 0) ?: 0
                    } else 0
                    members.add(ClashProxyMember(name = mName, type = mType, delay = lastDelay))
                }
                groups.add(ClashProxyGroupItem(name = gName, type = gType, now = now, members = members))
            }
        }
    }

    return ClashSnapshot(
        connected = true,
        mode = mode,
        uploadTotal = upTotal,
        downloadTotal = downTotal,
        memoryBytes = memBytes,
        connections = connList,
        groups = groups.sortedBy { it.name.lowercase() },
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DashboardScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var paused by remember { mutableStateOf(false) }
    var snapshot by remember { mutableStateOf(ClashSnapshot()) }
    var prevUp by remember { mutableLongStateOf(0L) }
    var prevDown by remember { mutableLongStateOf(0L) }
    var upSpeed by remember { mutableLongStateOf(0L) }
    var downSpeed by remember { mutableLongStateOf(0L) }
    var searchQuery by remember { mutableStateOf("") }
    var sortByTraffic by remember { mutableStateOf(false) }
    var detailConnection by remember { mutableStateOf<ClashConnectionItem?>(null) }
    var showCloseAllConfirm by remember { mutableStateOf(false) }
    var testingGroup by remember { mutableStateOf<String?>(null) }

    suspend fun refreshOnce() {
        val next = withContext(Dispatchers.IO) { fetchClashSnapshot() }
        if (next.connected) {
            if (prevUp > 0L || prevDown > 0L) {
                upSpeed = (next.uploadTotal - prevUp).coerceAtLeast(0L)
                downSpeed = (next.downloadTotal - prevDown).coerceAtLeast(0L)
            }
            prevUp = next.uploadTotal
            prevDown = next.downloadTotal
        } else {
            upSpeed = 0L
            downSpeed = 0L
            prevUp = 0L
            prevDown = 0L
        }
        snapshot = next
    }

    LaunchedEffect(paused) {
        while (true) {
            if (!paused) {
                refreshOnce()
            }
            delay(1000L)
        }
    }

    val topInset = floatingTopBarSpace()
    val bottomInset = LocalBottomInset.current
    val topBackdrop = rememberBlurBackdrop()

    val tabs = listOf(
        stringResource(R.string.dashboard_tab_status),
        stringResource(R.string.dashboard_tab_connections),
        stringResource(R.string.proxy_set),
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blurBackdropSource(topBackdrop),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topInset),
            ) {
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = hapticClick { selectedTab = index },
                            text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }

                if (!snapshot.connected) {
                    ExpressiveEmptyState(
                        icon = Icons.Rounded.Router,
                        title = stringResource(R.string.dashboard_disconnected_title),
                        subtitle = stringResource(R.string.dashboard_disconnected_summary),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = bottomInset),
                    )
                } else {
                    when (selectedTab) {
                        0 -> DashboardStatusTab(
                            snapshot = snapshot,
                            upSpeed = upSpeed,
                            downSpeed = downSpeed,
                            bottomInset = bottomInset,
                            onSwitchMode = { newMode ->
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        clashHttpRequest("PATCH", "/configs", """{"mode":"$newMode"}""")
                                    }
                                    refreshOnce()
                                }
                            },
                            onCloseAll = { showCloseAllConfirm = true },
                        )

                        1 -> DashboardConnectionsTab(
                            connections = snapshot.connections,
                            searchQuery = searchQuery,
                            onSearchChange = { searchQuery = it },
                            sortByTraffic = sortByTraffic,
                            bottomInset = bottomInset,
                            onInspect = { detailConnection = it },
                            onCloseOne = { connId ->
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        clashHttpRequest("DELETE", "/connections/$connId")
                                    }
                                    refreshOnce()
                                }
                            },
                        )

                        2 -> DashboardProxySetsTab(
                            groups = snapshot.groups,
                            testingGroup = testingGroup,
                            bottomInset = bottomInset,
                            onSelectMember = { groupName, memberName ->
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        val enc = URLEncoder.encode(groupName, "UTF-8").replace("+", "%20")
                                        val body = JSONObject().put("name", memberName).toString()
                                        clashHttpRequest("PUT", "/proxies/$enc", body)
                                    }
                                    refreshOnce()
                                }
                            },
                            onTestGroup = { groupName ->
                                if (testingGroup == null) {
                                    testingGroup = groupName
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            val encGroup = URLEncoder.encode(groupName, "UTF-8").replace("+", "%20")
                                            val encUrl = URLEncoder.encode(DataStore.connectionTestURL, "UTF-8")
                                            val timeout = DataStore.connectionTestTimeout.coerceIn(1000, 15000)
                                            clashHttpRequest(
                                                "GET",
                                                "/group/$encGroup/delay?url=$encUrl&timeout=$timeout",
                                                timeoutMs = timeout + 3000,
                                            )
                                        }
                                        testingGroup = null
                                        refreshOnce()
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }

        FloatingTopBar(
            backdrop = topBackdrop,
            title = stringResource(R.string.menu_dashboard),
            onBack = onBack,
            actions = {
                if (selectedTab == 1) {
                    IconButton(onClick = hapticClick { sortByTraffic = !sortByTraffic }) {
                        Icon(
                            Icons.Rounded.SwapVert,
                            contentDescription = "Sort",
                            tint = if (sortByTraffic) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = hapticClick { showCloseAllConfirm = true }) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = stringResource(R.string.dashboard_close_all))
                    }
                }
                IconButton(onClick = hapticClick { paused = !paused }) {
                    Icon(
                        if (paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (paused) "Resume" else "Pause",
                    )
                }
                IconButton(onClick = hapticClick { scope.launch { refreshOnce() } }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                }
            },
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }

    detailConnection?.let { item ->
        AppDialog(
            icon = Icons.Rounded.Lan,
            title = item.host.ifBlank { item.destinationIp },
            onDismiss = { detailConnection = null },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DetailLine("Network", "${item.network} (${item.type})")
                    DetailLine("Source", "${item.sourceIp}:${item.sourcePort}")
                    DetailLine("Destination", "${item.destinationIp}:${item.destinationPort}")
                    DetailLine("Rule", if (item.rulePayload.isNotBlank()) "${item.rule} (${item.rulePayload})" else item.rule)
                    DetailLine("Chains", item.chains.reversed().joinToString(" → "))
                    DetailLine(
                        "Traffic",
                        "↑ ${Formatter.formatFileSize(context, item.upload)}   ↓ ${Formatter.formatFileSize(context, item.download)}",
                    )
                }
            },
            confirmButton = {
                DialogConfirmButton(stringResource(R.string.dashboard_close_connection)) {
                    val id = item.id
                    detailConnection = null
                    scope.launch {
                        withContext(Dispatchers.IO) { clashHttpRequest("DELETE", "/connections/$id") }
                        refreshOnce()
                    }
                }
            },
            dismissButton = {
                DialogCancelButton(stringResource(android.R.string.ok)) {
                    SagerNet.trySetPrimaryClip(item.host.ifBlank { item.destinationIp })
                    detailConnection = null
                }
            },
        )
    }

    if (showCloseAllConfirm) {
        AppDialog(
            icon = Icons.Rounded.DeleteSweep,
            title = stringResource(R.string.dashboard_close_all),
            onDismiss = { showCloseAllConfirm = false },
            text = { Text(stringResource(R.string.dashboard_close_all_confirm)) },
            confirmButton = {
                DialogConfirmButton(stringResource(android.R.string.ok)) {
                    showCloseAllConfirm = false
                    scope.launch {
                        withContext(Dispatchers.IO) { clashHttpRequest("DELETE", "/connections") }
                        refreshOnce()
                    }
                }
            },
            dismissButton = {
                DialogCancelButton(stringResource(android.R.string.cancel)) {
                    showCloseAllConfirm = false
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DashboardStatusTab(
    snapshot: ClashSnapshot,
    upSpeed: Long,
    downSpeed: Long,
    bottomInset: androidx.compose.ui.unit.Dp,
    onSwitchMode: (String) -> Unit,
    onCloseAll: () -> Unit,
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomInset + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item {
            ExpressiveSectionHeader(title = stringResource(R.string.dashboard_clash_mode))
        }
        item {
            ExpressiveSurfaceItem(position = ExpressiveGroupPosition.SINGLE) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("rule" to "Rule", "global" to "Global", "direct" to "Direct").forEach { (key, label) ->
                        FilterChip(
                            selected = snapshot.mode == key,
                            onClick = hapticClick { onSwitchMode(key) },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }
        item {
            ExpressiveSectionHeader(title = stringResource(R.string.dashboard_traffic_overview))
        }
        item {
            ExpressiveSurfaceItem(position = ExpressiveGroupPosition.TOP) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ExpressiveIconBadge(icon = Icons.Rounded.Speed)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.dashboard_live_speed),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "↑ ${Formatter.formatFileSize(context, upSpeed)}/s   ↓ ${Formatter.formatFileSize(context, downSpeed)}/s",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        item {
            ExpressiveSurfaceItem(position = ExpressiveGroupPosition.MIDDLE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ExpressiveIconBadge(icon = Icons.Rounded.Public)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.dashboard_total_traffic),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "↑ ${Formatter.formatFileSize(context, snapshot.uploadTotal)}   ↓ ${Formatter.formatFileSize(context, snapshot.downloadTotal)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        item {
            ExpressiveSurfaceItem(position = ExpressiveGroupPosition.BOTTOM, onClick = onCloseAll) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ExpressiveIconBadge(icon = Icons.Rounded.Memory)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.dashboard_active_connections),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        val memStr = if (snapshot.memoryBytes > 0L) {
                            " • RAM ${Formatter.formatFileSize(context, snapshot.memoryBytes)}"
                        } else ""
                        Text(
                            text = "${snapshot.connections.size} active$memStr",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = stringResource(R.string.dashboard_close_all))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DashboardConnectionsTab(
    connections: List<ClashConnectionItem>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    sortByTraffic: Boolean,
    bottomInset: androidx.compose.ui.unit.Dp,
    onInspect: (ClashConnectionItem) -> Unit,
    onCloseOne: (String) -> Unit,
) {
    val context = LocalContext.current
    val filtered = remember(connections, searchQuery, sortByTraffic) {
        val base = if (searchQuery.isBlank()) {
            connections
        } else {
            val q = searchQuery.trim()
            connections.filter {
                it.host.contains(q, true) ||
                    it.destinationIp.contains(q, true) ||
                    it.rule.contains(q, true) ||
                    it.chains.any { c -> c.contains(q, true) }
            }
        }
        if (sortByTraffic) base.sortedByDescending { it.upload + it.download } else base.reversed()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ExpressiveSearchField(
            query = searchQuery,
            onQueryChange = onSearchChange,
            placeholder = stringResource(R.string.search),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        if (filtered.isEmpty()) {
            ExpressiveEmptyState(
                icon = Icons.Rounded.Lan,
                title = stringResource(R.string.dashboard_no_connections),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = bottomInset),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = bottomInset + 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                itemsIndexed(filtered, key = { _, item -> item.id }) { idx, item ->
                    val pos = when {
                        filtered.size == 1 -> ExpressiveGroupPosition.SINGLE
                        idx == 0 -> ExpressiveGroupPosition.TOP
                        idx == filtered.lastIndex -> ExpressiveGroupPosition.BOTTOM
                        else -> ExpressiveGroupPosition.MIDDLE
                    }
                    ExpressiveSurfaceItem(position = pos, onClick = { onInspect(item) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.host.ifBlank { item.destinationIp }}:${item.destinationPort}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(4.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    ExpressivePillBadge(text = item.network)
                                    if (item.chains.isNotEmpty()) {
                                        ExpressivePillBadge(text = item.chains.first())
                                    }
                                    ExpressivePillBadge(
                                        text = "↑${Formatter.formatShortFileSize(context, item.upload)} ↓${Formatter.formatShortFileSize(context, item.download)}",
                                    )
                                }
                            }
                            IconButton(onClick = hapticClick { onCloseOne(item.id) }) {
                                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.dashboard_close_connection))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DashboardProxySetsTab(
    groups: List<ClashProxyGroupItem>,
    testingGroup: String?,
    bottomInset: androidx.compose.ui.unit.Dp,
    onSelectMember: (String, String) -> Unit,
    onTestGroup: (String) -> Unit,
) {
    if (groups.isEmpty()) {
        ExpressiveEmptyState(
            icon = Icons.Rounded.Layers,
            title = stringResource(R.string.dashboard_no_proxy_sets),
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = bottomInset),
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = bottomInset + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            groups.forEach { group ->
                item(key = "hdr_${group.name}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = group.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${group.type} • ${group.now.ifBlank { "-" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (testingGroup == group.name) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            IconButton(onClick = hapticClick { onTestGroup(group.name) }) {
                                Icon(Icons.Rounded.NetworkCheck, contentDescription = stringResource(R.string.connection_test))
                            }
                        }
                    }
                }
                itemsIndexed(group.members, key = { idx, m -> "${group.name}_${m.name}_$idx" }) { idx, member ->
                    val pos = when {
                        group.members.size == 1 -> ExpressiveGroupPosition.SINGLE
                        idx == 0 -> ExpressiveGroupPosition.TOP
                        idx == group.members.lastIndex -> ExpressiveGroupPosition.BOTTOM
                        else -> ExpressiveGroupPosition.MIDDLE
                    }
                    val selected = member.name == group.now
                    val selectable = group.type == "Selector"
                    ExpressiveSurfaceItem(
                        position = pos,
                        selected = selected,
                        onClick = if (selectable) ({ onSelectMember(group.name, member.name) }) else null,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = member.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (member.type.isNotBlank()) {
                                    Text(
                                        text = member.type,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (member.delay > 0) {
                                val delayColor = when {
                                    member.delay < 200 -> Color(0xFF2E7D32)
                                    member.delay < 500 -> Color(0xFFEF6C00)
                                    else -> MaterialTheme.colorScheme.error
                                }
                                Surface(shape = CircleShape, color = delayColor.copy(alpha = 0.14f)) {
                                    Text(
                                        text = "${member.delay} ms",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = delayColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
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
private fun DetailLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = value.ifBlank { "-" },
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
        )
    }
}
