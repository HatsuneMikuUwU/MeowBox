package io.nekohasekai.sagernet.bg

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkerParameters
import androidx.work.multiprocess.RemoteWorkManager
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ktx.app
import io.nekohasekai.sagernet.ui.components.dialogs.loadInstalledPluginOptions
import io.nekohasekai.sagernet.utils.AppUpdateManager
import io.nekohasekai.sagernet.utils.PackageCache
import io.nekohasekai.sagernet.utils.PluginUpdateManager
import io.nekohasekai.sagernet.utils.UpdateCheckResult
import java.util.concurrent.TimeUnit

object UpdateCheckWorker {

    private const val WORK_NAME = "MeowBoxUpdateChecker"
    private const val REPEAT_INTERVAL_HOURS = 6L

    fun schedule(enabled: Boolean = AppUpdateManager.autoCheckEnabled) {
        val wm = RemoteWorkManager.getInstance(app)
        if (!enabled) {
            wm.cancelUniqueWork(WORK_NAME)
            return
        }
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<CheckTask>(REPEAT_INTERVAL_HOURS, TimeUnit.HOURS)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
            .build()
        wm.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    class CheckTask(
        appContext: Context,
        params: WorkerParameters,
    ) : CoroutineWorker(appContext, params) {

        override suspend fun doWork(): Result {
            if (!AppUpdateManager.autoCheckEnabled) return Result.success()

            var anyError = false
            when (val appRes = AppUpdateManager.checkForUpdate(respectIgnored = true)) {
                is UpdateCheckResult.Error -> {
                    Logs.w("UpdateCheckWorker app check failed: ${appRes.message}")
                    anyError = true
                }

                else -> Unit
            }

            runCatching {
                PackageCache.awaitLoadSync()
                val installedMap = loadInstalledPluginOptions().associate { it.pluginId to it.version }
                if (installedMap.isNotEmpty()) {
                    val plugRes = PluginUpdateManager.checkInstalledPlugins(installedMap)
                    if (plugRes is UpdateCheckResult.Error) {
                        Logs.w("UpdateCheckWorker plugin check failed: ${plugRes.message}")
                        anyError = true
                    }
                }
            }.onFailure { Logs.w("UpdateCheckWorker plugin scan failed", it) }

            return if (anyError && runAttemptCount < 3) Result.retry() else Result.success()
        }
    }
}
