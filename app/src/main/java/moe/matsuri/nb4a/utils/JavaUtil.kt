package moe.matsuri.nb4a.utils

import android.annotation.SuppressLint
import android.annotation.TargetApi
import android.app.Application
import android.content.Context
import android.os.Build
import android.text.TextUtils
import android.webkit.WebView
import io.nekohasekai.sagernet.BuildConfig
import io.nekohasekai.sagernet.ktx.Logs
import java.io.File
import java.io.RandomAccessFile
import java.util.Arrays
import java.util.regex.Matcher
import java.util.regex.Pattern

object JavaUtil {

    private val ENCODED_ESCAPES = charArrayOf('"', '\'', '\\', 'b', 'f', 'n', 'r', 't')
    private val DECODED_ESCAPES = charArrayOf('"', '\'', '\\', '\b', '\u000C', '\n', '\r', '\t')
    private val PATTERN: Pattern = Pattern.compile("\\\\(?:(b|t|n|f|r|\"|'|\\\\)|((?:[0-3]?[0-7])?[0-7])|u+(\\p{XDigit}{4}))")
    private val HEX_ARRAY = "0123456789abcdef".toCharArray()

    @JvmStatic
    fun unescapeString(encodedString: CharSequence): String {
        val matcher = PATTERN.matcher(encodedString)
        val decodedString = StringBuffer()
        while (matcher.find()) {
            val ch: Char = when {
                matcher.start(1) >= 0 -> {
                    val g1 = matcher.group(1)!!
                    DECODED_ESCAPES[Arrays.binarySearch(ENCODED_ESCAPES, g1[0])]
                }
                matcher.start(2) >= 0 -> matcher.group(2)!!.toInt(8).toChar()
                else -> matcher.group(3)!!.toInt(16).toChar()
            }
            matcher.appendReplacement(decodedString, Matcher.quoteReplacement(ch.toString()))
        }
        matcher.appendTail(decodedString)
        return decodedString.toString()
    }

    @JvmStatic
    fun handleWebviewDir(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        try {
            val pathSet = HashSet<String>()
            val dataPath = context.dataDir.absolutePath
            val webViewDir = "/app_webview"
            val huaweiWebViewDir = "/app_hws_webview"
            val lockFile = "/webview_data.lock"
            val processName = Application.getProcessName()
            if (BuildConfig.APPLICATION_ID != processName) {
                var suffix = if (TextUtils.isEmpty(processName)) context.packageName else processName
                WebView.setDataDirectorySuffix(suffix)
                suffix = "_$suffix"
                pathSet.add(dataPath + webViewDir + suffix + lockFile)
                if (checkIsHuaweiRom()) {
                    pathSet.add(dataPath + huaweiWebViewDir + suffix + lockFile)
                }
            } else {
                val suffix = "_$processName"
                pathSet.add(dataPath + webViewDir + lockFile)
                pathSet.add(dataPath + webViewDir + suffix + lockFile)
                if (checkIsHuaweiRom()) {
                    pathSet.add(dataPath + huaweiWebViewDir + lockFile)
                    pathSet.add(dataPath + huaweiWebViewDir + suffix + lockFile)
                }
            }
            for (path in pathSet) {
                val file = File(path)
                if (file.exists()) {
                    tryLockOrRecreateFile(file)
                    break
                }
            }
        } catch (e: Exception) {
            Logs.e(e)
        }
    }

    @TargetApi(Build.VERSION_CODES.P)
    private fun tryLockOrRecreateFile(file: File) {
        try {
            val tryLock = RandomAccessFile(file, "rw").channel.tryLock()
            if (tryLock != null) {
                tryLock.close()
            } else {
                createFile(file, file.delete())
            }
        } catch (e: Exception) {
            e.printStackTrace()
            val deleted = if (file.exists()) file.delete() else false
            createFile(file, deleted)
        }
    }

    private fun createFile(file: File, deleted: Boolean) {
        try {
            if (deleted && !file.exists()) {
                file.createNewFile()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun checkIsHuaweiRom(): Boolean = Build.MANUFACTURER.contains("HUAWEI")

    @JvmStatic
    @SuppressLint("PrivateApi")
    fun getProcessName(): String {
        if (Build.VERSION.SDK_INT >= 28) {
            return Application.getProcessName()
        }
        return try {
            val activityThread = Class.forName("android.app.ActivityThread")
            val getProcessName = activityThread.getDeclaredMethod("currentProcessName")
            getProcessName.invoke(null) as String
        } catch (_: Exception) {
            BuildConfig.APPLICATION_ID
        }
    }

    @JvmStatic
    fun isNullOrBlank(str: String?): Boolean = str == null || str.isBlank()

    @JvmStatic
    fun isNotBlank(str: String?): Boolean = !isNullOrBlank(str)

    @JvmStatic
    fun bytesToHex(bytes: ByteArray): String {
        val hexChars = CharArray(bytes.size * 2)
        for (j in bytes.indices) {
            val v = bytes[j].toInt() and 0xFF
            hexChars[j * 2] = HEX_ARRAY[v ushr 4]
            hexChars[j * 2 + 1] = HEX_ARRAY[v and 0x0F]
        }
        return String(hexChars)
    }

    @JvmStatic
    fun isEmpty(array: ByteArray?): Boolean = array == null || array.isEmpty()
}
