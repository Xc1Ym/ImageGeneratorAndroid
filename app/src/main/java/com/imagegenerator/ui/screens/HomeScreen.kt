package com.imagegenerator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.imagegenerator.data.model.TaskStatus
import com.imagegenerator.data.model.VideoModel
import com.imagegenerator.ui.components.*
import com.imagegenerator.ui.viewmodel.TaskViewModel
import com.imagegenerator.util.openBrowser

/**
 * 主屏幕
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    viewModel: TaskViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val selectedImages by viewModel.selectedImages.collectAsState()
    val apiToken by viewModel.apiToken.collectAsState()

    // 对话框状态
    var showTokenDialog by remember { mutableStateOf(false) }
    var tokenInput by remember { mutableStateOf("") }
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }

    // 权限请求
    val permissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.READ_EXTERNAL_STORAGE,
            android.Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
    )

    // 事件处理
    LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {
                is com.imagegenerator.ui.viewmodel.TaskEvent.ShowError -> {
                    errorMessage = event.message
                    showErrorDialog = true
                }
                is com.imagegenerator.ui.viewmodel.TaskEvent.ShowMessage -> {
                    // 显示消息（可以用Snackbar）
                }
                is com.imagegenerator.ui.viewmodel.TaskEvent.TokenSaved -> {
                    // Token已保存
                }
                else -> {}
            }
        }
    }

    // 检查Token
    LaunchedEffect(apiToken) {
        if (apiToken.isNullOrBlank()) {
            showTokenDialog = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("图片生成工具") },
                actions = {
                    // API Token按钮
                    IconButton(onClick = { showTokenDialog = true }) {
                        Icon(Icons.Default.Key, contentDescription = "设置Token")
                    }

                    // 轮询开关
                    IconButton(onClick = {
                        if (uiState.isPolling) {
                            viewModel.stopPolling()
                        } else {
                            viewModel.startPolling()
                        }
                    }) {
                        Icon(
                            if (uiState.isPolling) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (uiState.isPolling) "停止轮询" else "开始轮询"
                        )
                    }

                    // 刷新按钮
                    IconButton(onClick = { viewModel.refreshAllTasks() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "刷新")
                    }

                    // 清理按钮
                    IconButton(onClick = { showClearConfirmDialog = true }) {
                        Icon(Icons.Default.CleaningServices, contentDescription = "清理")
                    }
                }
            )
        },
        bottomBar = {
            // 统计栏
            BottomAppBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                val stats = viewModel.getTaskStats()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatItem("总计", stats.total.toString())
                    StatItem("排队", stats.queued.toString())
                    StatItem("处理中", stats.processing.toString())
                    StatItem("完成", stats.completed.toString())
                    StatItem("失败", stats.failed.toString())
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // 任务创建区
            item {
                TaskCreationSection(
                    prompt = uiState.prompt,
                    onPromptChange = { viewModel.updatePrompt(it) },
                    selectedModel = uiState.selectedModel,
                    onModelChange = { viewModel.updateModel(it) },
                    selectedImages = selectedImages,
                    onAddImage = { /* TODO: 打开图片选择器 */ },
                    onRemoveImage = { viewModel.removeImage(it) },
                    isCreating = uiState.isCreating,
                    onCreateTask = { viewModel.createTask() }
                )
            }

            // 任务列表
            items(tasks, key = { it.id }) { task ->
                TaskCard(
                    task = task,
                    isDownloading = uiState.downloadingTaskId == task.id,
                    onRefresh = { viewModel.refreshTaskStatus(task.id) },
                    onDownload = { viewModel.downloadTaskImage(task) },
                    onDelete = { viewModel.deleteTask(task.id) }
                )
            }

            // 空状态
            if (tasks.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "暂无任务，创建一个吧！",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    // Token对话框
    if (showTokenDialog) {
        InputDialog(
            title = "设置API Token",
            value = tokenInput,
            onValueChange = { tokenInput = it },
            onConfirm = {
                if (tokenInput.isNotBlank()) {
                    viewModel.updateApiToken(tokenInput)
                    showTokenDialog = false
                }
            },
            onDismiss = { showTokenDialog = false },
            placeholder = "请输入API Token",
            isPassword = true
        )
    }

    // 清理确认对话框
    if (showClearConfirmDialog) {
        ConfirmDialog(
            title = "清理任务",
            message = "确定要清理所有已完成和失败的任务吗？",
            onConfirm = {
                viewModel.clearCompletedTasks()
                showClearConfirmDialog = false
            },
            onDismiss = { showClearConfirmDialog = false }
        )
    }

    // 错误对话框
    if (showErrorDialog) {
        ErrorDialog(
            message = errorMessage,
            onDismiss = { showErrorDialog = false }
        )
    }

    // 加载对话框
    LoadingDialog(isLoading = uiState.isCreating, message = "创建任务中...")
}

/**
 * 任务创建区
 */
@Composable
private fun TaskCreationSection(
    prompt: String,
    onPromptChange: (String) -> Unit,
    selectedModel: VideoModel,
    onModelChange: (VideoModel) -> Unit,
    selectedImages: List<com.imagegenerator.ui.viewmodel.SelectedImage>,
    onAddImage: () -> Unit,
    onRemoveImage: (String) -> Unit,
    isCreating: Boolean,
    onCreateTask: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 标题
            Text(
                text = "创建任务",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Prompt输入
            OutlinedTextField(
                value = prompt,
                onValueChange = onPromptChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Prompt") },
                placeholder = { Text("请输入图片描述...") },
                minLines = 3,
                maxLines = 5
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 模型选择
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    value = selectedModel.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("模型") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    VideoModel.entries.forEach { model ->
                        DropdownMenuItem(
                            text = { Text(model.displayName) },
                            onClick = {
                                onModelChange(model)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 图片选择器
            ImageSelector(
                images = selectedImages,
                onAddImage = onAddImage,
                onRemoveImage = onRemoveImage
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 生成按钮
            Button(
                onClick = onCreateTask,
                modifier = Modifier.fillMaxWidth(),
                enabled = prompt.isNotBlank() && !isCreating
            ) {
                if (isCreating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.Send, contentDescription = null)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("生成图片")
            }
        }
    }
}

/**
 * 统计项
 */
@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
