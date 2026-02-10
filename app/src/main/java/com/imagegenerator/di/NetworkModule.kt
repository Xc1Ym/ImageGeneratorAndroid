package com.imagegenerator.di

import com.imagegenerator.data.api.RetrofitClient
import com.imagegenerator.data.api.VideoApiService
import com.imagegenerator.data.preferences.DataStoreManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Singleton

/**
 * 网络模块
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideVideoApiService(dataStoreManager: DataStoreManager): VideoApiService {
        // 获取保存的API Token
        val apiToken = runBlocking {
            dataStoreManager.apiToken.first()
        }

        return RetrofitClient.createApiService(apiToken)
    }
}
