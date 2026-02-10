package com.imagegenerator.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.imagegenerator.data.model.Task
import com.imagegenerator.data.model.TaskStatus
import com.imagegenerator.ui.theme.StatusCompleted
import com.imagegenerator.ui.theme.StatusFailed
import com.imagegenerator.ui.theme.StatusProcessing
import com.imagegenerator.ui.theme.StatusQueued
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 任务卡片
 */
@Composable
fun TaskCard(
    task: Task,
    isDownloading: Boolean = false,
    onRefresh: () -> Unit,
    onDownload: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 头部：状态和操作按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 状态标签
                StatusBadge(task.status)

                // 操作按钮
                Row {
                    when {
                        task.isProcessing -> {
                            IconButton(onClick = onRefresh, enabled = !isDownloading) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "刷新",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        task.isCompleted && !task.hasLocalImage && task.hasVideoUrl -> {
                            FilledIconButton(
                                onClick = onDownload,
                                enabled = !isDownloading
                            ) {
                                if (isDownloading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "下载"
                                    )
                                }
                            }
                        }
                    }

                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "删除",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Prompt
            Text(
                text = task.prompt,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 模型
            Text(
                text = "模型: ${task.model}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 进度条（处理中时显示）
            if (task.isProcessing) {
                LinearProgressIndicator(
                    progress = task.progress / 100f,
                    modifier = Modifier.fillMaxWidth(),
                    color = StatusProcessing
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "进度: ${task.progress}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 底部信息
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 时间
                Text(
                    text = formatDate(task.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // 任务ID
                Text(
                    text = "ID: ${task.id.take(8)}...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 本地路径
            if (task.hasLocalImage) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "已保存: ${task.imagePath}",
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusCompleted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 状态标签
 */
@Composable
fun StatusBadge(status: TaskStatus) {
    val (text, color) = when (status) {
        TaskStatus.QUEUED -> "排队中" to StatusQueued
        TaskStatus.PROCESSING -> "处理中" to StatusProcessing
        TaskStatus.COMPLETED -> "已完成" to StatusCompleted
        TaskStatus.FAILED -> "失败" to StatusFailed
    }

    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = color
        )
    }
}

/**
 * 格式化日期
 */
private fun formatDate(date: Date): String {
    val sdf = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
    return sdf.format(date)
}
