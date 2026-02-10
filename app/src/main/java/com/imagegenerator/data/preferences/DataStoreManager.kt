package com.imagegenerator.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * DataStore扩展
 */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_preferences")

/**
 * DataStore管理器 - 用于简单配置的持久化
 */
@Singleton
class DataStoreManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object PreferencesKeys {
        val API_TOKEN = stringPreferencesKey("api_token")
        val LAST_PROMPT = stringPreferencesKey("last_prompt")
        val LAST_IMAGE_PATHS = stringPreferencesKey("last_image_paths")
        val IMAGE_SIZE = stringPreferencesKey("image_size")
    }

    /**
     * 获取API Token
     */
    val apiToken: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.API_TOKEN]
    }

    /**
     * 保存API Token
     */
    suspend fun saveApiToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.API_TOKEN] = token
        }
    }

    /**
     * 获取上次使用的Prompt
     */
    val lastPrompt: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.LAST_PROMPT]
    }

    /**
     * 保存上次使用的Prompt
     */
    suspend fun saveLastPrompt(prompt: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_PROMPT] = prompt
        }
    }

    /**
     * 获取上次的图片路径
     */
    val lastImagePaths: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.LAST_IMAGE_PATHS]
    }

    /**
     * 保存上次的图片路径
     */
    suspend fun saveLastImagePaths(paths: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_IMAGE_PATHS] = paths
        }
    }

    /**
     * 获取上次的图片尺寸
     */
    val imageSize: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.IMAGE_SIZE]
    }

    /**
     * 保存图片尺寸
     */
    suspend fun saveImageSize(size: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IMAGE_SIZE] = size
        }
    }

    /**
     * 清空所有数据
     */
    suspend fun clear() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
