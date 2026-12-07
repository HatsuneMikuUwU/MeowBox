package moe.matsuri.nb4a.utils

object LogFormatter {
    data class ParsedLogLine(
        val text: String,
        val level: Int,
        val timeTag: String? = null,
        val body: String = text,
    )

    private val ANSI_ESCAPE_REGEX = Regex("""\u001B\[[0-9;?]*[ -/]*[@-~]""")
    private val ORPHAN_SGR_REGEX = Regex("""\[(?:\d{1,3}(?:;\d{1,3})*)m""")
    private val XRAY_PREFIX_REGEX = Regex(
        """^(?:\[([^\]]+)\]\s+)?(?:\d{4}[/-]\d{2}[/-]\d{2}[T\s](\d{2}:\d{2}:\d{2})(?:\.\d+)?(?:Z|[+-]\d{2}:?\d{2})?\s+)?\[(PANIC|FATAL|ERROR|WARN|WARNING|INFO|DEBUG|TRACE)\]\s*(.*)$""",
        RegexOption.IGNORE_CASE,
    )
    private val SINGBOX_PREFIX_REGEX = Regex(
        """^(?:\+?\d{4}-\d{2}-\d{2}[T\s]\d{2}:\d{2}:\d{2}(?:\.\d+)?(?:Z|[+-]\d{2}:?\d{2})?\s+)?(?:\[?(PANIC|FATAL|ERROR|WARN|WARNING|INFO|DEBUG|TRACE)\]?)(?:\[([^\]]+)\])?[:\s]+(.*)$""",
        RegexOption.IGNORE_CASE,
    )
    private val LOG_LEVEL_REGEX = Regex(
        """(?:\[(Panic|Fatal|Error|Warning|Warn|Info|Debug|Trace)\]|\b(PANIC|FATAL|ERROR|WARN|WARNING|INFO|DEBUG|TRACE)(?:\[|\s|:))""",
        RegexOption.IGNORE_CASE,
    )

    fun sanitizeLogLine(raw: String): String = raw
        .replace(ANSI_ESCAPE_REGEX, "")
        .replace(ORPHAN_SGR_REGEX, "")
        .trimEnd()

    fun detectLogLevel(line: String): Int? {
        val m = LOG_LEVEL_REGEX.find(line) ?: return null
        val token = m.groupValues[1].ifEmpty { m.groupValues[2] }
        return parseLevelToken(token, 4)
    }

    private fun parseLevelToken(token: String, fallback: Int): Int = when (token.lowercase()) {
        "panic" -> 0
        "fatal" -> 1
        "error" -> 2
        "warn", "warning" -> 3
        "info" -> 4
        "debug" -> 5
        "trace" -> 6
        else -> fallback
    }

    fun levelShortLabel(level: Int): String = when (level) {
        0 -> "PANIC"
        1 -> "FATAL"
        2 -> "ERROR"
        3 -> "WARN "
        4 -> "INFO "
        5 -> "DEBUG"
        6 -> "TRACE"
        else -> "INFO "
    }

    fun parseLogLine(raw: String, fallbackLevel: Int): ParsedLogLine {
        val clean = sanitizeLogLine(raw)
        val xrayMatch = XRAY_PREFIX_REGEX.matchEntire(clean)
        if (xrayMatch != null) {
            val rawSource = xrayMatch.groupValues[1].trim()
            val time = xrayMatch.groupValues[2].takeIf { it.isNotBlank() }
            val parsedLevel = parseLevelToken(xrayMatch.groupValues[3], fallbackLevel)
            val rest = xrayMatch.groupValues[4].trimStart()
            val sourcePrefix = when {
                rawSource.equals("libxray.so", ignoreCase = true) -> "[xray] "
                rawSource.isNotEmpty() -> "[$rawSource] "
                else -> ""
            }
            val body = (sourcePrefix + rest).trim()
            return ParsedLogLine(text = clean, level = parsedLevel, timeTag = time, body = body.ifEmpty { clean })
        }
        val match = SINGBOX_PREFIX_REGEX.matchEntire(clean)
        if (match != null) {
            val parsedLevel = parseLevelToken(match.groupValues[1], fallbackLevel)
            val tag = match.groupValues[2].takeIf { it.isNotBlank() }
            val body = match.groupValues[3].trimStart()
            return ParsedLogLine(text = clean, level = parsedLevel, timeTag = tag, body = body.ifEmpty { clean })
        }
        return ParsedLogLine(text = clean, level = fallbackLevel, body = clean)
    }

    fun formatParsedLine(entry: ParsedLogLine): String = buildString {
        append(levelShortLabel(entry.level))
        if (!entry.timeTag.isNullOrBlank()) {
            append(' ')
            append(entry.timeTag)
        }
        append(" │ ")
        append(entry.body)
    }

    fun formatCoreLogText(raw: String): String {
        var currentLevel = 4
        return buildString {
            for (line in raw.lineSequence()) {
                val clean = sanitizeLogLine(line)
                if (clean.isBlank()) continue
                val detected = detectLogLevel(clean)
                if (detected != null) {
                    currentLevel = detected
                }
                val parsed = parseLogLine(clean, currentLevel)
                appendLine(formatParsedLine(parsed))
            }
        }
    }
}
