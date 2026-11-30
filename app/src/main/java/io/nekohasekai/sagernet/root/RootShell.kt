package io.nekohasekai.sagernet.root

import android.content.Context
import io.nekohasekai.sagernet.ktx.Logs
import java.io.File

/**
 * Minimal root command runner backed by the `su` binary.
 */
object RootShell {

    const val ROOT_RUNTIME_DIR = "root_runtime"

    data class Result(val code: Int, val output: String) {
        val success: Boolean get() = code == 0
    }

    /** Write [script] to `<filesDir>/root_runtime/<name>` and run it as root. */
    fun runScript(context: Context, name: String, script: String): Result {
        val dir = File(context.filesDir, ROOT_RUNTIME_DIR).apply { mkdirs() }
        val file = File(dir, name).apply {
            writeText(script)
            setReadable(false, false)
            setReadable(true, true)
            setWritable(false, false)
            setWritable(true, true)
        }
        val safePath = file.absolutePath.replace("'", "'\\''")
        return exec("timeout -s TERM -k 2 25 sh '$safePath'")
    }

    private fun exec(command: String, timeoutSeconds: Long = 30): Result {
        return try {
            val outcome = RootProcessRunner.run(listOf("su", "-c", command), timeoutSeconds * 1000)
            val result = Result(outcome.code, outcome.output)
            if (!result.success) {
                Logs.w("RootShell: root command exited ${result.code}: ${result.output.trim()}")
            }
            result
        } catch (e: Exception) {
            if (e is InterruptedException) Thread.currentThread().interrupt()
            Logs.e("RootShell: root command failed", e)
            Result(-1, e.javaClass.simpleName)
        }
    }
}
