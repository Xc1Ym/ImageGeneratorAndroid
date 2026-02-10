package com.imagegenerator.data.model

/**
 * 图片尺寸比例枚举
 */
enum class ImageSize(val displayName: String, val apiValue: String) {
    RATIO_1_1("1:1 (正方形)", "1:1"),
    RATIO_16_9("16:9 (横屏)", "16:9"),
    RATIO_9_16("9:16 (竖屏)", "9:16"),
    RATIO_4_5("4:5 (竖方)", "4:5"),
    RATIO_5_4("5:4 (横方)", "5:4");

    companion object {
        fun fromApiValue(apiValue: String): ImageSize? {
            return values().find { it.apiValue == apiValue }
        }

        fun fromIndex(index: Int): ImageSize {
            return values()[index.coerceIn(0, values().size - 1)]
        }
    }
}
