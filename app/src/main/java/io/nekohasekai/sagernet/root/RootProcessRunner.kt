package io.nekohasekai.sagernet.root

import android.os.Build
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

/** Owns one bounded root command. Neither inherited stdout nor output volume extends its deadline. */
internal object RootProcessRunner {
    data class Outcome(val code: Int, val output: String)

    fun run(command: List<String>, timeoutMillis: Long, outputLimit: Int = 65536): Outcome {
        val process = ProcessBuilder(command).redirectErrorStream(true).start()
        val captured = ByteArrayOutputStream()
        val buffer = ByteArray(4096)
        val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMillis)
        var code = -1
        try {
            while (System.nanoTime() < deadline) {
                val available = process.inputStream.available()
                if (available > 0) {
                    val size = process.inputStream.read(buffer, 0, minOf(buffer.size, available))
                    val remaining = outputLimit - captured.size()
                    if (size > 0 && remaining > 0) captured.write(buffer, 0, minOf(size, remaining))
                }
                try {
                    code = process.exitValue()
                    if (process.inputStream.available() == 0) break
                } catch (_: IllegalThreadStateException) {
                    if (available == 0) Thread.sleep(10)
                }
            }
        } finally {
            if (code == -1) {
                process.destroy()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && process.isAlive) {
                    process.destroyForcibly()
                }
            }
            runCatching { process.inputStream.close() }
            runCatching { process.outputStream.close() }
            runCatching { process.errorStream.close() }
        }
        return Outcome(code, captured.toString("UTF-8"))
    }
}
