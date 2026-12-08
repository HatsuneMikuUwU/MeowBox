package moe.matsuri.nb4a.utils

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration

object LogColors {
    val red = Color(0xFFFF2158)
    val green = Color(0xFF2ECC71)
    val yellow = Color(0xFFE5E500)
    val blue = Color(0xFF3498DB)
    val purple = Color(0xFFE500E5)
    val redLight = Color(0xFFE91E63)
    val blueLight = Color(0xFF00A6B2)
    val white = Color(0xFFECECEC)
}

object LogFormatter {
    data class ParsedLogLine(
        val text: String,
        val level: Int,
    )

    private val ANSI_ESCAPE_REGEX = Regex("""\u001B\[[;\d]*m""")
    private val ANSI_ANY_SGR_REGEX = Regex("""(?:\u001B)?\[(?:\d{1,3}(?:;\d{1,3})*)m""")
    private val LOG_LEVEL_REGEX = Regex(
        """(?:\[(Panic|Fatal|Error|Warning|Warn|Info|Debug|Trace)\]|\b(PANIC|FATAL|ERROR|WARN|WARNING|INFO|DEBUG|TRACE)(?:\[|\s|:))""",
        RegexOption.IGNORE_CASE,
    )

    fun stripAnsi(raw: String): String = raw
        .replace(ANSI_ESCAPE_REGEX, "")
        .replace(ANSI_ANY_SGR_REGEX, "")

    fun detectLogLevel(line: String): Int? {
        val m = LOG_LEVEL_REGEX.find(stripAnsi(line)) ?: return null
        val token = m.groupValues[1].ifEmpty { m.groupValues[2] }.lowercase()
        return when (token) {
            "panic" -> 0
            "fatal" -> 1
            "error" -> 2
            "warn", "warning" -> 3
            "info" -> 4
            "debug" -> 5
            "trace" -> 6
            else -> null
        }
    }

    @Composable
    fun ansiEscape(raw: String, highlightQuery: String? = null): AnnotatedString {
        val ansiParsed = remember(raw) { parseAnsi(raw) }
        if (highlightQuery.isNullOrEmpty()) return ansiParsed

        val highlightColor = MaterialTheme.colorScheme.onTertiaryContainer
        val highlightBg = MaterialTheme.colorScheme.tertiaryContainer

        return remember(ansiParsed, highlightQuery, highlightColor, highlightBg) {
            buildAnnotatedString {
                append(ansiParsed)
                val highlightStyle = SpanStyle(color = highlightColor, background = highlightBg)
                val lowerText = ansiParsed.text.lowercase()
                var searchStart = 0
                while (true) {
                    val index = lowerText.indexOf(highlightQuery, searchStart)
                    if (index < 0) break
                    addStyle(highlightStyle, index, index + highlightQuery.length)
                    searchStart = index + highlightQuery.length
                }
            }
        }
    }

    private fun parseAnsi(input: String): AnnotatedString {
        val matches = ANSI_ANY_SGR_REGEX.findAll(input).toList()
        if (matches.isEmpty()) {
            val lvlMatch = LOG_LEVEL_REGEX.find(input) ?: return AnnotatedString(input)
            val token = lvlMatch.groupValues[1].ifEmpty { lvlMatch.groupValues[2] }.lowercase()
            val color = when (token) {
                "panic", "fatal", "error" -> LogColors.red
                "warn", "warning" -> LogColors.yellow
                "info" -> LogColors.blueLight
                "debug" -> LogColors.white
                else -> return AnnotatedString(input)
            }
            val group = if (lvlMatch.groupValues[1].isNotEmpty()) lvlMatch.groups[1] else lvlMatch.groups[2]
            if (group == null) return AnnotatedString(input)
            return buildAnnotatedString {
                append(input)
                addStyle(
                    SpanStyle(color = color, fontWeight = FontWeight.Bold),
                    group.range.first,
                    group.range.last + 1,
                )
            }
        }
        val plainText = input.replace(ANSI_ANY_SGR_REGEX, "")
        return buildAnnotatedString {
            append(plainText)

            var currentStyle: SpanStyle? = null
            var currentStart = 0
            var offset = 0

            matches.forEach { match ->
                val code = match.value
                val codeStart = match.range.first - offset
                val style = parseAnsiCode(code)

                if (currentStyle != null && currentStart < codeStart) {
                    addStyle(currentStyle, currentStart, codeStart)
                }
                currentStyle = style
                currentStart = codeStart
                offset += code.length
            }

            if (currentStyle != null && currentStart < plainText.length) {
                addStyle(currentStyle, currentStart, plainText.length)
            }
        }
    }

    private fun parseAnsiCode(code: String): SpanStyle? {
        val codes = code.substringAfter('[').substringBefore('m').split(';')

        var color: Color? = null
        var fontWeight: FontWeight? = null
        var fontStyle: FontStyle? = null
        var textDecoration: TextDecoration? = null

        var i = 0
        while (i < codes.size) {
            when (val c = codes[i]) {
                "0" -> return null

                "1" -> fontWeight = FontWeight.Bold

                "3" -> fontStyle = FontStyle.Italic

                "4" -> textDecoration = TextDecoration.Underline

                "30" -> color = Color.Gray

                "31" -> color = LogColors.red

                "32" -> color = LogColors.green

                "33" -> color = LogColors.yellow

                "34" -> color = LogColors.blue

                "35" -> color = LogColors.purple

                "36" -> color = LogColors.blueLight

                "37" -> color = LogColors.white

                "38" -> {
                    if (i + 2 < codes.size && codes[i + 1] == "5") {
                        val idx = codes[i + 2].toIntOrNull()
                        if (idx != null) {
                            color = xterm256Color(idx)
                        }
                        i += 2
                    } else if (i + 4 < codes.size && codes[i + 1] == "2") {
                        val r = codes[i + 2].toIntOrNull()?.coerceIn(0, 255) ?: 0
                        val g = codes[i + 3].toIntOrNull()?.coerceIn(0, 255) ?: 0
                        val b = codes[i + 4].toIntOrNull()?.coerceIn(0, 255) ?: 0
                        color = Color(r, g, b)
                        i += 4
                    }
                }

                else -> {
                    val codeInt = c.toIntOrNull()
                    if (codeInt != null && codeInt in 90..97) {
                        color = when (codeInt) {
                            90 -> Color.Gray
                            91 -> LogColors.redLight
                            92 -> LogColors.green
                            93 -> LogColors.yellow
                            94 -> LogColors.blue
                            95 -> LogColors.purple
                            96 -> LogColors.blueLight
                            else -> LogColors.white
                        }
                    }
                }
            }
            i++
        }

        return if (color != null || fontWeight != null || fontStyle != null || textDecoration != null) {
            SpanStyle(
                color = color ?: Color.Unspecified,
                fontWeight = fontWeight,
                fontStyle = fontStyle,
                textDecoration = textDecoration,
            )
        } else {
            null
        }
    }

    private fun xterm256Color(index: Int): Color = when {
        index < 0 -> Color.Unspecified

        index < 16 -> when (index) {
            0 -> Color.Black
            1 -> LogColors.red
            2 -> LogColors.green
            3 -> LogColors.yellow
            4 -> LogColors.blue
            5 -> LogColors.purple
            6 -> LogColors.blueLight
            7 -> LogColors.white
            8 -> Color.Gray
            9 -> LogColors.redLight
            10 -> LogColors.green
            11 -> LogColors.yellow
            12 -> LogColors.blue
            13 -> LogColors.purple
            14 -> LogColors.blueLight
            else -> LogColors.white
        }

        index in 16..231 -> {
            val n = index - 16
            val r = n / 36
            val g = (n % 36) / 6
            val b = n % 6

            fun level(v: Int) = if (v == 0) 0 else 55 + v * 40
            Color(level(r), level(g), level(b))
        }

        index in 232..255 -> {
            val gray = 8 + (index - 232) * 10
            Color(gray, gray, gray)
        }

        else -> Color.Unspecified
    }
}
