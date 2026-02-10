package com.imagegenerator.data.api

import com.imagegenerator.data.model.CreateTaskResponse
import com.imagegenerator.data.model.TaskStatusResponse
import okhttp3.MultipartBody
import retrofit2.http.*

/**
 * 视频生成API服务
 */
interface VideoApiService {

    /**
     * 创建任务（无图片）
     */
    @Multipart
    @POST("videos")
    suspend fun createTask(
        @Header("Authorization") authorization: String,
        @Part("model") model: okhttp3.RequestBody,
        @Part("prompt") prompt: okhttp3.RequestBody,
        @Part("size") size: okhttp3.RequestBody
    ): CreateTaskResponse

    /**
     * 创建任务（带参考图片）
     */
    @Multipart
    @POST("videos")
    suspend fun createTaskWithImages(
        @Header("Authorization") authorization: String,
        @Part("model") model: okhttp3.RequestBody,
        @Part("prompt") prompt: okhttp3.RequestBody,
        @Part("size") size: okhttp3.RequestBody,
        @Part inputReference: List<MultipartBody.Part>?
    ): CreateTaskResponse

    /**
     * 查询任务状态
     */
    @GET("videos/{taskId}")
    suspend fun getTaskStatus(
        @Header("Authorization") authorization: String,
        @Path("taskId") taskId: String
    ): TaskStatusResponse
}
