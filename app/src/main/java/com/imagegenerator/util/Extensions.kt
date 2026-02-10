package com.imagegenerator.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.DialogWindowProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Context扩展函数
 */

/**
 * 获取颜色资源
 */
// fun Context.getColorCompat(@ColorRes colorRes: Int): Int {
//     return ContextCompat.getColor(this, colorRes)
// }

/**
 * 格式化时间
 */
fun Date.format(pattern: String = "yyyy-MM-dd HH:mm:ss"): String {
    return SimpleDateFormat(pattern, Locale.getDefault()).format(this)
}

/**
 * Long转时间格式化
 */
fun Long.formatTime(pattern: String = "yyyy-MM-dd HH:mm:ss"): String {
    return Date(this).format(pattern)
}

/**
 * 获取文件扩展名
 */
fun String.getFileExtension(): String {
    return this.substringAfterLast('.', "")
}

/**
 * 判断是否为图片URL
 */
fun String.isImageUrl(): Boolean {
    val imageExtensions = listOf("jpg", "jpeg", "png", "gif", "webp", "bmp")
    val extension = this.getFileExtension().lowercase()
    return imageExtensions.contains(extension)
}

/**
 * 打开浏览器
 */
fun Context.openBrowser(url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

/**
 * 分享文本
 */
fun Context.shareText(text: String, title: String = "分享") {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(intent, title)
    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(chooser)
}

/**
 * Compose工具函数
 */

/**
 * 获取当前Activity的Window
 */
@Composable
fun findWindow(): android.view.Window? {
    return LocalContext.current.let { context ->
        (context as? android.app.Activity)?.window
    }
}
