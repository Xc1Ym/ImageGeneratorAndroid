package com.imagegenerator.data.model

/**
 * 视频生成模型枚举
 */
enum class VideoModel(val displayName: String, val apiValue: String) {
    MODEL_1K("1k (1024x1024)", "gemini-3-pro-image-preview-async"),
    MODEL_2K("2k (2048x2048)", "gemini-3-pro-image-preview-2k-async"),
    MODEL_4K("4k (4096x4096)", "gemini-3-pro-image-preview-4k-async");

    companion object {
        fun fromApiValue(apiValue: String): VideoModel? {
            return values().find { it.apiValue == apiValue }
        }

        fun fromIndex(index: Int): VideoModel {
            return values()[index.coerceIn(0, values().size - 1)]
        }
    }
}
