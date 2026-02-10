package com.imagegenerator.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * 任务数据访问对象
 */
@Dao
interface TaskDao {
    /**
     * 获取所有任务（按创建时间倒序）
     */
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    /**
     * 根据状态获取任务
     */
    @Query("SELECT * FROM tasks WHERE status = :status ORDER BY createdAt DESC")
    fun getTasksByStatus(status: String): Flow<List<TaskEntity>>

    /**
     * 获取未完成任务（QUEUED或PROCESSING）
     */
    @Query("SELECT * FROM tasks WHERE status IN ('queued', 'processing') ORDER BY createdAt ASC")
    fun getPendingTasks(): Flow<List<TaskEntity>>

    /**
     * 根据ID获取任务
     */
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: String): TaskEntity?

    /**
     * 插入任务
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    /**
     * 批量插入任务
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    /**
     * 更新任务
     */
    @Update
    suspend fun updateTask(task: TaskEntity)

    /**
     * 删除任务
     */
    @Delete
    suspend fun deleteTask(task: TaskEntity)

    /**
     * 根据ID删除任务
     */
    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: String)

    /**
     * 删除已完成和失败的任务
     */
    @Query("DELETE FROM tasks WHERE status IN ('completed', 'failed')")
    suspend fun clearCompletedTasks(): Int

    /**
     * 删除所有任务
     */
    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    /**
     * 获取任务数量
     */
    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun getTaskCount(): Int

    /**
     * 根据状态获取任务数量
     */
    @Query("SELECT COUNT(*) FROM tasks WHERE status = :status")
    suspend fun getTaskCountByStatus(status: String): Int
}
