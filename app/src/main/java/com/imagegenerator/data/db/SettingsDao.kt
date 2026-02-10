package com.imagegenerator.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * 设置数据访问对象
 */
@Dao
interface SettingsDao {
    /**
     * 获取所有设置
     */
    @Query("SELECT * FROM settings")
    fun getAllSettings(): Flow<List<SettingsEntity>>

    /**
     * 根据键获取设置
     */
    @Query("SELECT * FROM settings WHERE key = :key")
    suspend fun getSettingByKey(key: String): SettingsEntity?

    /**
     * 获取设置值（Flow）
     */
    @Query("SELECT value FROM settings WHERE key = :key")
    fun getSettingValue(key: String): Flow<String?>

    /**
     * 插入或更新设置
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: SettingsEntity)

    /**
     * 批量插入设置
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: List<SettingsEntity>)

    /**
     * 更新设置
     */
    @Update
    suspend fun updateSetting(setting: SettingsEntity)

    /**
     * 删除设置
     */
    @Delete
    suspend fun deleteSetting(setting: SettingsEntity)

    /**
     * 根据键删除设置
     */
    @Query("DELETE FROM settings WHERE key = :key")
    suspend fun deleteSettingByKey(key: String)

    /**
     * 保存设置值（便捷方法）
     */
    @Query("INSERT OR REPLACE INTO settings (key, value, updatedAt) VALUES (:key, :value, :updatedAt)")
    suspend fun saveSetting(key: String, value: String, updatedAt: Long = System.currentTimeMillis())
}
