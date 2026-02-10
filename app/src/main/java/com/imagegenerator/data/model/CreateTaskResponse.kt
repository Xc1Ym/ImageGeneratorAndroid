package com.imagegenerator.data.model

import com.google.gson.annotations.SerializedName

/**
 * 创建任务响应
 */
data class CreateTaskResponse(
    @SerializedName("id")
    val id: String,

    @SerializedName("model")
    val model: String? = null,

    @SerializedName("status")
    val status: String,

    @SerializedName("created_at")
    val createdAt: String
)

/**
 * 任务状态响应
 */
data class TaskStatusResponse(
    @SerializedName("id")
    val id: String,

    @SerializedName("model")
    val model: String? = null,

    @SerializedName("status")
    val status: String,

    @SerializedName("progress")
    val progress: Int? = 0,

    @SerializedName("video_url")
    val videoUrl: String? = null,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updated_at")
    val updatedAt: String? = null,

    @SerializedName("completed_at")
    val completedAt: String? = null
)
