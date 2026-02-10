package com.imagegenerator.data.model

import java.util.Date

/**
 * 任务领域模型
 */
data class Task(
    val id: String,
    val model: String,
    val prompt: String,
    val size: String,
    val status: TaskStatus,
    val progress: Int = 0,
    val videoUrl: String? = null,
    val imagePath: String? = null,
    val referenceImagePaths: List<String> = emptyList(),
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val completedAt: Date? = null
) {
    val isCompleted: Boolean
        get() = status == TaskStatus.COMPLETED

    val isFailed: Boolean
        get() = status == TaskStatus.FAILED

    val isProcessing: Boolean
        get() = status == TaskStatus.PROCESSING || status == TaskStatus.QUEUED

    val hasVideoUrl: Boolean
        get() = !videoUrl.isNullOrEmpty()

    val hasLocalImage: Boolean
        get() = !imagePath.isNullOrEmpty()
}
