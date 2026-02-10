package com.imagegenerator.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 设置数据库实体
 */
@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey
    val key: String,
    val value: String,
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        // 设置键常量
        const val KEY_API_TOKEN = "api_token"
        const val KEY_LAST_PROMPT = "last_prompt"
        const val KEY_LAST_IMAGE_PATHS = "last_image_paths"
        const val KEY_TASK_INTERVAL = "task_interval"
        const val KEY_RETRY_DELAY = "retry_delay"
        const val KEY_POLL_INTERVAL = "poll_interval"

        // 默认值
        const val DEFAULT_TASK_INTERVAL = 2000L // 2秒
        const val DEFAULT_RETRY_DELAY = 3000L // 3秒
        const val DEFAULT_POLL_INTERVAL = 180000L // 3分钟
    }
}
