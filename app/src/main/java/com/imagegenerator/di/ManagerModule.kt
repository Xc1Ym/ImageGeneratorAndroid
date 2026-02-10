package com.imagegenerator.di

import com.imagegenerator.manager.FileManager
import com.imagegenerator.manager.PollingManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 管理器模块
 */
@Module
@InstallIn(SingletonComponent::class)
object ManagerModule {

    @Provides
    @Singleton
    fun provideFileManager(fileManager: FileManager): FileManager = fileManager

    @Provides
    @Singleton
    fun providePollingManager(pollingManager: PollingManager): PollingManager = pollingManager
}
