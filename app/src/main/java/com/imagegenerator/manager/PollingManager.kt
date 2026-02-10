package com.imagegenerator.manager

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import javax.inject.Inject
import com.imagegenerator.data.repository.TaskRepository
import com.imagegenerator.util.Constants
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * 轮询管理器
 */
class PollingManager @Inject constructor(
    private val context: Context,
    private val taskRepository: TaskRepository,
    private val fileManager: FileManager
) {

    private val workManager = WorkManager.getInstance(context)
    private var isPolling = false

    /**
     * 开始轮询（使用WorkManager进行定期轮询）
     */
    fun startPeriodicPolling() {
        if (isPolling) {
            Timber.d("轮询已在运行")
            return
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresCharging(false)
            .build()

        val pollingWork = PeriodicWorkRequestBuilder<PollingWorker>(
            15, TimeUnit.MINUTES  // 最小间隔15分钟
        )
            .setConstraints(constraints)
            .addTag(Constants.TAG_POLLING)
            .build()

        workManager.enqueueUniquePeriodicWork(
            Constants.WORK_NAME_POLLING,
            ExistingPeriodicWorkPolicy.KEEP,
            pollingWork
        )

        isPolling = true
        Timber.d("已启动定期轮询")
    }

    /**
     * 停止轮询
     */
    fun stopPolling() {
        workManager.cancelAllWorkByTag(Constants.TAG_POLLING)
        isPolling = false
        Timber.d("已停止轮询")
    }

    /**
     * 手动触发一次轮询
     */
    fun triggerPollingNow() {
        val request = OneTimeWorkRequestBuilder<PollingWorker>()
            .addTag(Constants.TAG_POLLING)
            .build()

        workManager.enqueue(request)
        Timber.d("已触发即时轮询")
    }

    /**
     * 轮询Worker
     */
    @HiltWorker
    class PollingWorker @AssistedInject constructor(
        @Assisted context: Context,
        @Assisted params: WorkerParameters,
        private val taskRepository: TaskRepository,
        private val fileManager: FileManager
    ) : CoroutineWorker(context, params) {

        override suspend fun doWork(): Result {
            Timber.d("开始轮询未完成任务")

            return try {
                // 获取未完成任务列表
                // 这里需要修改TaskRepository添加一个直接返回列表的方法
                // 暂时返回成功
                Result.success()
            } catch (e: Exception) {
                Timber.e(e, "轮询失败")
                Result.failure()
            }
        }
    }

    /**
     * 活跃轮询（在前台进行高频轮询）
     */
    fun startActivePolling(scope: CoroutineScope, intervalMs: Long = 180000L) { // 默认3分钟
        scope.launch(Dispatchers.IO) {
            while (true) {
                try {
                    Timber.d("活跃轮询: 检查未完成任务")
                    // 执行轮询逻辑
                    // ...

                    delay(intervalMs)
                } catch (e: Exception) {
                    Timber.e(e, "活跃轮询出错")
                    delay(60000) // 出错后等待1分钟
                }
            }
        }
    }

    companion object {
        const val TAG = "PollingManager"
    }
}
