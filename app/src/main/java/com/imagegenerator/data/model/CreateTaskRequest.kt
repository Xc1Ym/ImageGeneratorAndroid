package com.imagegenerator.data.model

import okhttp3.MultipartBody
import okhttp3.RequestBody

/**
 * 创建任务请求
 */
data class CreateTaskRequest(
    val model: String,
    val prompt: String,
    val size: String = "1024x1024",
    val referenceImages: List<String> = emptyList()
) {
    /**
     * 转换为MultipartBody用于上传
     */
    fun toMultipartBody(): MultipartBody {
        val builder = MultipartBody.Builder()
            .setType(MultipartBody.FORM)

        builder.addFormDataPart("model", model)
        builder.addFormDataPart("prompt", prompt)
        builder.addFormDataPart("size", size)

        return builder.build()
    }

    /**
     * 转换为带图片的MultipartBody
     */
    fun toMultipartBodyWithImages(imageFiles: List<RequestBody>): MultipartBody {
        val builder = MultipartBody.Builder()
            .setType(MultipartBody.FORM)

        builder.addFormDataPart("model", model)
        builder.addFormDataPart("prompt", prompt)
        builder.addFormDataPart("size", size)

        // 添加参考图片
        imageFiles.forEach { imageFile ->
            builder.addFormDataPart("input_reference", "image.jpg", imageFile)
        }

        return builder.build()
    }
}
