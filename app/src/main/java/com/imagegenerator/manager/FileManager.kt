package com.imagegenerator.manager

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 文件管理器
 */
@Singleton
class FileManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    /**
     * 获取photo目录
     */
    fun getPhotoDir(): File {
        val photoDir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "photo")
        if (!photoDir.exists()) {
            photoDir.mkdirs()
        }
        return photoDir
    }

    /**
     * 生成唯一文件名
     */
    fun generateFileName(taskId: String, extension: String = "jpg"): String {
        val timestamp = System.currentTimeMillis()
        return "${taskId}_${timestamp}.$extension"
    }

    /**
     * 保存图片到photo目录
     */
    suspend fun saveImageToPhotoDir(
        taskId: String,
        bitmap: Bitmap
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val photoDir = getPhotoDir()
            val fileName = generateFileName(taskId, "jpg")
            val file = File(photoDir, fileName)

            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
            }

            Timber.d("图片已保存: ${file.absolutePath}")
            Result.success(file.absolutePath)
        } catch (e: Exception) {
            Timber.e(e, "保存图片失败")
            Result.failure(e)
        }
    }

    /**
     * 下载图片并保存到私有目录
     */
    suspend fun downloadAndSaveImage(
        taskId: String,
        imageUrl: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            Timber.d("开始下载图片: $imageUrl")

            // 下载图片
            val url = URL(imageUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 30000
            connection.readTimeout = 30000
            connection.requestMethod = "GET"
            connection.connect()

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw Exception("下载失败: ${connection.responseCode}")
            }

            // 解码图片
            val inputStream = connection.inputStream
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            connection.disconnect()

            if (bitmap == null) {
                throw Exception("图片解码失败")
            }

            // 保存图片
            saveImageToPhotoDir(taskId, bitmap)
        } catch (e: Exception) {
            Timber.e(e, "下载图片失败")
            Result.failure(e)
        }
    }

    /**
     * 保存到系统图库（Android 10+）
     */
    @RequiresApi(Build.VERSION_CODES.Q)
    suspend fun saveToMediaStore(
        taskId: String,
        bitmap: Bitmap
    ): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            val fileName = generateFileName(taskId, "jpg")

            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ImageGenerator")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }

            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

            uri?.let {
                resolver.openOutputStream(it)?.use { outputStream ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                }

                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(it, contentValues, null, null)

                Timber.d("图片已保存到图库: $it")
                Result.success(it)
            } ?: Result.failure(Exception("无法插入到MediaStore"))
        } catch (e: Exception) {
            Timber.e(e, "保存到图库失败")
            Result.failure(e)
        }
    }

    /**
     * 下载图片并保存到相册
     */
    suspend fun downloadAndSaveToGallery(
        taskId: String,
        imageUrl: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            Timber.d("开始下载图片到相册: $imageUrl")

            // 下载图片
            val url = URL(imageUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 30000
            connection.readTimeout = 30000
            connection.requestMethod = "GET"
            connection.connect()

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw Exception("下载失败: ${connection.responseCode}")
            }

            // 解码图片
            val inputStream = connection.inputStream
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            connection.disconnect()

            if (bitmap == null) {
                throw Exception("图片解码失败")
            }

            // 保存到相册
            val saveResult = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveToMediaStore(taskId, bitmap).map { it.toString() }
            } else {
                saveToMediaStoreLegacy(taskId, bitmap).map { it.toString() }
            }

            saveResult
        } catch (e: Exception) {
            Timber.e(e, "下载图片到相册失败")
            Result.failure(e)
        }
    }

    /**
     * 保存到系统图库（Android 10 以下）
     */
    @Suppress("DEPRECATION")
    private suspend fun saveToMediaStoreLegacy(
        taskId: String,
        bitmap: Bitmap
    ): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            val fileName = generateFileName(taskId, "jpg")
            val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val appDir = File(picturesDir, "ImageGenerator")
            if (!appDir.exists()) {
                appDir.mkdirs()
            }
            val file = File(appDir, fileName)

            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
            }

            // 通知媒体扫描器
            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DATA, file.absolutePath)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

            Timber.d("图片已保存到图库: ${file.absolutePath}")
            Result.success(uri ?: Uri.fromFile(file))
        } catch (e: Exception) {
            Timber.e(e, "保存到图库失败")
            Result.failure(e)
        }
    }

    /**
     * 追加成功记录到success_urls.txt
     */
    suspend fun appendToSuccessUrls(
        taskId: String,
        videoUrl: String,
        localPath: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val file = File(context.filesDir, "success_urls.txt")
            val line = "$taskId|$videoUrl|$localPath\n"

            FileOutputStream(file, true).bufferedWriter().use { writer ->
                writer.append(line)
            }

            Timber.d("成功记录已追加: $line")
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "追加成功记录失败")
            Result.failure(e)
        }
    }

    /**
     * 读取success_urls.txt内容
     */
    suspend fun readSuccessUrls(): Result<String> = withContext(Dispatchers.IO) {
        try {
            val file = File(context.filesDir, "success_urls.txt")
            if (!file.exists()) {
                return@withContext Result.success("")
            }

            val content = file.bufferedReader().use { it.readText() }
            Result.success(content)
        } catch (e: Exception) {
            Timber.e(e, "读取成功记录失败")
            Result.failure(e)
        }
    }

    /**
     * 清空success_urls.txt
     */
    suspend fun clearSuccessUrls(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val file = File(context.filesDir, "success_urls.txt")
            if (file.exists()) {
                file.writeText("")
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "清空成功记录失败")
            Result.failure(e)
        }
    }

    /**
     * 删除文件
     */
    suspend fun deleteFile(path: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "删除文件失败: $path")
            Result.failure(e)
        }
    }

    /**
     * 获取文件大小
     */
    fun getFileSize(path: String): Long {
        return try {
            val file = File(path)
            if (file.exists()) file.length() else 0L
        } catch (e: Exception) {
            0L
        }
    }
}
