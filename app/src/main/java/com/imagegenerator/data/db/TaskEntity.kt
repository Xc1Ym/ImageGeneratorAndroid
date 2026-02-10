package com.imagegenerator.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.imagegenerator.data.model.TaskStatus
import java.util.Date

/**
 * 任务数据库实体
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey
    val id: String,
    val model: String,
    val prompt: String,
    val size: String,
    val status: String,
    val progress: Int = 0,
    val videoUrl: String? = null,
    val imagePath: String? = null,
    val referenceImagePaths: String? = null, // JSON字符串
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
) {
    companion object {
        const val STATUS_QUEUED = "queued"
        const val STATUS_PROCESSING = "processing"
        const val STATUS_COMPLETED = "completed"
        const val STATUS_FAILED = "failed"
    }
}
