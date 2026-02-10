package com.imagegenerator

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.work.Configuration
import com.imagegenerator.util.Constants
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

/**
 * 应用类
 */
@HiltAndroidApp
class ImageGeneratorApp : Application(), Configuration.Provider {

    lateinit var workManagerConfiguration: Configuration

    override fun onCreate() {
        super.onCreate()

        // 初始化Timber
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        // 创建通知渠道
        createNotificationChannel()

        Timber.d("ImageGeneratorApp 初始化完成")
    }

    /**
     * 创建通知渠道（Android 8.0+需要）
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = Constants.CHANNEL_ID
            val channelName = Constants.CHANNEL_NAME
            val importance = NotificationManager.IMPORTANCE_LOW

            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = "图片生成任务通知"
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)

            Timber.d("通知渠道已创建: $channelId")
        }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()
}
