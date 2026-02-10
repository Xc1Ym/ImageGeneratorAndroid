package com.imagegenerator.di

import com.imagegenerator.data.repository.SettingsRepository
import com.imagegenerator.data.repository.TaskRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 仓库模块
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideTaskRepository(
        taskRepository: TaskRepository
    ): TaskRepository = taskRepository

    @Provides
    @Singleton
    fun provideSettingsRepository(
        settingsRepository: SettingsRepository
    ): SettingsRepository = settingsRepository
}
