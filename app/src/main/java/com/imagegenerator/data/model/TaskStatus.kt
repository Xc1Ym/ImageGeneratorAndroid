package com.imagegenerator.data.model

/**
 * 任务状态枚举
 */
enum class TaskStatus {
    QUEUED,
    PROCESSING,
    COMPLETED,
    FAILED;

    companion object {
        fun fromString(value: String): TaskStatus {
            return when (value.lowercase()) {
                "queued" -> QUEUED
                "processing" -> PROCESSING
                "completed" -> COMPLETED
                "failed" -> FAILED
                else -> QUEUED
            }
        }
    }
}
