package com.imagegenerator.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imagegenerator.data.model.ApiResult
import com.imagegenerator.data.model.ImageSize
import com.imagegenerator.data.model.Task
import com.imagegenerator.data.model.TaskStatus
import com.imagegenerator.data.model.VideoModel
import com.imagegenerator.data.preferences.DataStoreManager
import com.imagegenerator.data.repository.SettingsRepository
import com.imagegenerator.data.repository.TaskRepository
import com.imagegenerator.manager.FileManager
import com.imagegenerator.manager.PollingManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

/**
 * 任务ViewModel
 */
@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val settingsRepository: SettingsRepository,
    private val dataStoreManager: DataStoreManager,
    private val fileManager: FileManager,
    private val pollingManager: PollingManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    // UI状态
    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    // 任务列表
    val tasks: StateFlow<List<Task>> = taskRepository.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // API Token
    val apiToken: StateFlow<String?> = dataStoreManager.apiToken
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // 上次的Prompt
    val lastPrompt: StateFlow<String?> = dataStoreManager.lastPrompt
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // 选中的图片
    private val _selectedImages = MutableStateFlow<List<SelectedImage>>(emptyList())
    val selectedImages: StateFlow<List<SelectedImage>> = _selectedImages.asStateFlow()

    // 事件
    private val _event = MutableSharedFlow<TaskEvent>()
    val event: SharedFlow<TaskEvent> = _event.asSharedFlow()

    init {
        // 加载上次的Prompt
        viewModelScope.launch {
            dataStoreManager.lastPrompt.collectLatest { prompt ->
                _uiState.update { it.copy(prompt = prompt ?: "") }
            }
        }

        // 加载上次的尺寸比例
        viewModelScope.launch {
            dataStoreManager.imageSize.collectLatest { sizeApiValue ->
                sizeApiValue?.let { apiValue ->
                    ImageSize.fromApiValue(apiValue)?.let { size ->
                        _uiState.update { it.copy(selectedSize = size) }
                    }
                }
            }
        }
    }

    /**
     * 更新Prompt
     */
    fun updatePrompt(prompt: String) {
        _uiState.update { it.copy(prompt = prompt) }
        viewModelScope.launch {
            dataStoreManager.saveLastPrompt(prompt)
        }
    }

    /**
     * 更新API Token
     */
    fun updateApiToken(token: String) {
        viewModelScope.launch {
            dataStoreManager.saveApiToken(token)
            _event.emit(TaskEvent.TokenSaved)
        }
    }

    /**
     * 更新选中的模型
     */
    fun updateModel(model: VideoModel) {
        _uiState.update { it.copy(selectedModel = model) }
    }

    /**
     * 更新选中的尺寸比例
     */
    fun updateImageSize(size: ImageSize) {
        _uiState.update { it.copy(selectedSize = size) }
        viewModelScope.launch {
            dataStoreManager.saveImageSize(size.apiValue)
        }
    }

    /**
     * 添加图片
     */
    fun addImage(uri: String, name: String) {
        val current = _selectedImages.value.toMutableList()
        if (current.size < 10) {
            current.add(SelectedImage(uri, name))
            _selectedImages.value = current
        }
    }

    /**
     * 移除图片
     */
    fun removeImage(uri: String) {
        val current = _selectedImages.value.toMutableList()
        current.removeAll { it.uri == uri }
        _selectedImages.value = current
    }

    /**
     * 清空图片
     */
    fun clearImages() {
        _selectedImages.value = emptyList()
    }

    /**
     * 创建任务
     */
    fun createTask() {
        val state = _uiState.value
        val token = apiToken.value

        if (token.isNullOrBlank()) {
            viewModelScope.launch {
                _event.emit(TaskEvent.ShowError("请先设置API Token"))
            }
            return
        }

        if (state.prompt.isBlank()) {
            viewModelScope.launch {
                _event.emit(TaskEvent.ShowError("请输入Prompt"))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCreating = true) }

            try {
                // 转换图片URI为File对象
                val selectedImagesList = _selectedImages.value
                val imageFiles = selectedImagesList.mapNotNull { selectedImage ->
                    uriToFile(selectedImage.uri)
                }

                val result = taskRepository.createTask(
                    model = state.selectedModel.apiValue,
                    prompt = state.prompt,
                    size = state.selectedSize.apiValue,
                    referenceImages = imageFiles
                )

                when (result) {
                    is ApiResult.Success -> {
                        _event.emit(TaskEvent.TaskCreated)
                        Timber.d("任务创建成功: ${result.data.id}")
                    }
                    is ApiResult.Error -> {
                        _event.emit(TaskEvent.ShowError(result.message ?: "创建任务失败"))
                        Timber.e(result.exception, "创建任务失败")
                    }
                    is ApiResult.Loading -> {
                        // 不处理
                    }
                }
            } catch (e: Exception) {
                _event.emit(TaskEvent.ShowError("创建任务异常: ${e.message}"))
                Timber.e(e, "创建任务异常")
            } finally {
                _uiState.update { it.copy(isCreating = false) }
            }
        }
    }

    /**
     * 将URI转换为临时文件
     */
    private fun uriToFile(uriString: String): File? {
        return try {
            val uri = Uri.parse(uriString)
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val fileName = getFileName(uri) ?: "temp_image_${System.currentTimeMillis()}.jpg"
            val tempFile = File(context.cacheDir, fileName)

            FileOutputStream(tempFile).use { output ->
                inputStream.copyTo(output)
            }
            inputStream.close()

            Timber.d("URI转文件成功: ${tempFile.absolutePath}")
            tempFile
        } catch (e: Exception) {
            Timber.e(e, "URI转文件失败: $uriString")
            null
        }
    }

    /**
     * 从URI获取文件名
     */
    private fun getFileName(uri: Uri): String? {
        var fileName: String? = null
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    fileName = cursor.getString(nameIndex)
                }
            }
        }
        return fileName
    }

    /**
     * 刷新任务状态
     */
    fun refreshTaskStatus(taskId: String) {
        viewModelScope.launch {
            val result = taskRepository.refreshTaskStatus(taskId)
            when (result) {
                is ApiResult.Success -> {
                    val task = result.data
                    if (task.isCompleted && task.hasVideoUrl) {
                        // 自动下载
                        downloadTaskImage(task)
                    }
                }
                is ApiResult.Error -> {
                    Timber.e(result.exception, "刷新任务状态失败")
                }
                is ApiResult.Loading -> {
                    // 不处理
                }
            }
        }
    }

    /**
     * 下载任务图片
     */
    fun downloadTaskImage(task: Task) {
        viewModelScope.launch {
            _uiState.update { it.copy(downloadingTaskId = task.id) }

            if (task.hasVideoUrl) {
                val result = fileManager.downloadAndSaveToGallery(task.id, task.videoUrl!!)
                if (result.isSuccess) {
                    val path = result.getOrNull() ?: ""
                    taskRepository.updateTaskImagePath(task.id, path)
                    _event.emit(TaskEvent.ImageDownloaded(task.id))
                    _event.emit(TaskEvent.ShowMessage("图片已保存到相册"))

                    // 追加到success_urls.txt
                    fileManager.appendToSuccessUrls(
                        task.id,
                        task.videoUrl!!,
                        path
                    )
                } else {
                    _event.emit(TaskEvent.ShowError("下载失败: ${result.exceptionOrNull()?.message}"))
                }
            }

            _uiState.update { it.copy(downloadingTaskId = null) }
        }
    }

    /**
     * 删除任务
     */
    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            taskRepository.deleteTask(taskId)
            _event.emit(TaskEvent.TaskDeleted)
        }
    }

    /**
     * 清理已完成和失败的任务
     */
    fun clearCompletedTasks() {
        viewModelScope.launch {
            val count = taskRepository.clearCompletedTasks()
            _event.emit(TaskEvent.ShowMessage("已清理 $count 个任务"))
        }
    }

    /**
     * 刷新所有任务
     */
    fun refreshAllTasks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }

            // 刷新所有未完成任务
            tasks.value.filter { it.isProcessing }.forEach { task ->
                refreshTaskStatus(task.id)
            }

            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    /**
     * 开始轮询
     */
    fun startPolling() {
        pollingManager.startPeriodicPolling()
        _uiState.update { it.copy(isPolling = true) }
    }

    /**
     * 停止轮询
     */
    fun stopPolling() {
        pollingManager.stopPolling()
        _uiState.update { it.copy(isPolling = false) }
    }

    /**
     * 获取任务统计
     */
    fun getTaskStats(): TaskStats {
        val allTasks = tasks.value
        return TaskStats(
            total = allTasks.size,
            queued = allTasks.count { it.status == TaskStatus.QUEUED },
            processing = allTasks.count { it.status == TaskStatus.PROCESSING },
            completed = allTasks.count { it.status == TaskStatus.COMPLETED },
            failed = allTasks.count { it.status == TaskStatus.FAILED }
        )
    }
}

/**
 * UI状态
 */
data class TaskUiState(
    val prompt: String = "",
    val selectedModel: VideoModel = VideoModel.MODEL_1K,
    val selectedSize: ImageSize = ImageSize.RATIO_1_1,
    val isCreating: Boolean = false,
    val isRefreshing: Boolean = false,
    val isPolling: Boolean = false,
    val downloadingTaskId: String? = null
)

/**
 * 选中的图片
 */
data class SelectedImage(
    val uri: String,
    val name: String
)

/**
 * 任务事件
 */
sealed class TaskEvent {
    data class ShowError(val message: String) : TaskEvent()
    data class ShowMessage(val message: String) : TaskEvent()
    object TokenSaved : TaskEvent()
    object TaskCreated : TaskEvent()
    object TaskDeleted : TaskEvent()
    data class ImageDownloaded(val taskId: String) : TaskEvent()
}

/**
 * 任务统计
 */
data class TaskStats(
    val total: Int,
    val queued: Int,
    val processing: Int,
    val completed: Int,
    val failed: Int
)
