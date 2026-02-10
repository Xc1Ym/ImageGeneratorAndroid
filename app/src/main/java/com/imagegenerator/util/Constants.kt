package com.imagegenerator.util

/**
 * 应用常量
 */
object Constants {
    // API相关
    const val BASE_URL = "https://api.tu-zi.com/v1/"
    const val DEFAULT_TIMEOUT = 30000L // 30秒

    // 默认配置
    const val DEFAULT_MODEL = "gemini-3-pro-image-preview"
    const val DEFAULT_SIZE = "1024x1024"
    const val DEFAULT_TASK_INTERVAL = 2000L // 2秒
    const val DEFAULT_RETRY_DELAY = 3000L // 3秒
    const val DEFAULT_POLL_INTERVAL = 180000L // 3分钟
    const val MAX_RETRY_COUNT = 3

    // 通知相关
    const val CHANNEL_ID = "image_generator_channel"
    const val CHANNEL_NAME = "图片生成"
    const val NOTIFICATION_ID = 1001

    // 工作管理标签
    const val WORK_NAME_POLLING = "polling_work"
    const val WORK_NAME_DOWNLOAD = "download_work"
    const val TAG_POLLING = "polling"
    const val TAG_DOWNLOAD = "download"

    // 文件相关
    const val PHOTO_DIR_NAME = "photo"
    const val SUCCESS_URLS_FILE = "success_urls.txt"

    // 图片选择
    const val MAX_IMAGE_COUNT = 10
    const val IMAGE_QUALITY = 90
}
