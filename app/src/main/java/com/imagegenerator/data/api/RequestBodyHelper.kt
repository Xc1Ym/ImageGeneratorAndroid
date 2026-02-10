package com.imagegenerator.data.api

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

/**
 * RequestBody辅助工具
 */
object RequestBodyHelper {

    private val MEDIA_TYPE_TEXT = "text/plain".toMediaType()
    private val MEDIA_TYPE_IMAGE = "image/jpeg".toMediaType()

    /**
     * 创建文本Part
     */
    fun createTextPart(text: String): RequestBody {
        return text.toRequestBody(MEDIA_TYPE_TEXT)
    }

    /**
     * 创建图片Part
     */
    fun createImagePart(file: File): MultipartBody.Part {
        val requestFile = file.asRequestBody(MEDIA_TYPE_IMAGE)
        return MultipartBody.Part.createFormData("input_reference", file.name, requestFile)
    }

    /**
     * 从Uri创建图片Part（用于Android ContentResolver）
     */
    fun createImagePartFromBytes(
        bytes: ByteArray,
        filename: String = "image.jpg"
    ): MultipartBody.Part {
        val requestFile = bytes.toRequestBody(MEDIA_TYPE_IMAGE)
        return MultipartBody.Part.createFormData("input_reference", filename, requestFile)
    }
}
