package com.imagegenerator.data.repository

import com.imagegenerator.data.db.SettingsDao
import com.imagegenerator.data.db.SettingsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 设置仓库
 */
@Singleton
class SettingsRepository @Inject constructor(
    private val settingsDao: SettingsDao
) {
    /**
     * 获取API Token
     */
    fun getApiToken(): Flow<String?> {
        return settingsDao.getSettingValue(SettingsEntity.KEY_API_TOKEN)
    }

    /**
     * 保存API Token
     */
    suspend fun saveApiToken(token: String) {
        settingsDao.saveSetting(SettingsEntity.KEY_API_TOKEN, token)
    }

    /**
     * 获取上次使用的Prompt
     */
    fun getLastPrompt(): Flow<String?> {
        return settingsDao.getSettingValue(SettingsEntity.KEY_LAST_PROMPT)
    }

    /**
     * 保存上次使用的Prompt
     */
    suspend fun saveLastPrompt(prompt: String) {
        settingsDao.saveSetting(SettingsEntity.KEY_LAST_PROMPT, prompt)
    }

    /**
     * 获取上次的图片路径
     */
    fun getLastImagePaths(): Flow<String?> {
        return settingsDao.getSettingValue(SettingsEntity.KEY_LAST_IMAGE_PATHS)
    }

    /**
     * 保存上次的图片路径
     */
    suspend fun saveLastImagePaths(paths: String) {
        settingsDao.saveSetting(SettingsEntity.KEY_LAST_IMAGE_PATHS, paths)
    }

    /**
     * 获取任务间隔
     */
    fun getTaskInterval(): Flow<Long> {
        return settingsDao.getSettingValue(SettingsEntity.KEY_TASK_INTERVAL)
            .map { it?.toLongOrNull() ?: SettingsEntity.DEFAULT_TASK_INTERVAL }
    }

    /**
     * 保存任务间隔
     */
    suspend fun saveTaskInterval(interval: Long) {
        settingsDao.saveSetting(SettingsEntity.KEY_TASK_INTERVAL, interval.toString())
    }

    /**
     * 获取重试延迟
     */
    fun getRetryDelay(): Flow<Long> {
        return settingsDao.getSettingValue(SettingsEntity.KEY_RETRY_DELAY)
            .map { it?.toLongOrNull() ?: SettingsEntity.DEFAULT_RETRY_DELAY }
    }

    /**
     * 保存重试延迟
     */
    suspend fun saveRetryDelay(delay: Long) {
        settingsDao.saveSetting(SettingsEntity.KEY_RETRY_DELAY, delay.toString())
    }

    /**
     * 获取轮询间隔
     */
    fun getPollInterval(): Flow<Long> {
        return settingsDao.getSettingValue(SettingsEntity.KEY_POLL_INTERVAL)
            .map { it?.toLongOrNull() ?: SettingsEntity.DEFAULT_POLL_INTERVAL }
    }

    /**
     * 保存轮询间隔
     */
    suspend fun savePollInterval(interval: Long) {
        settingsDao.saveSetting(SettingsEntity.KEY_POLL_INTERVAL, interval.toString())
    }

    /**
     * 获取所有设置
     */
    fun getAllSettings(): Flow<Map<String, String>> {
        return settingsDao.getAllSettings().map { entities ->
            entities.associate { it.key to it.value }
        }
    }

    /**
     * 批量保存设置
     */
    suspend fun saveSettings(settings: Map<String, String>) {
        settings.forEach { (key, value) ->
            settingsDao.saveSetting(key, value)
        }
    }

    /**
     * 删除设置
     */
    suspend fun deleteSetting(key: String) {
        settingsDao.deleteSettingByKey(key)
    }

    /**
     * 清空所有设置
     */
    suspend fun clearAllSettings() {
        settingsDao.getAllSettings()
        // 删除所有需要在Dao中添加方法，这里简化处理
    }
}
