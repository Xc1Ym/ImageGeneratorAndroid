package com.imagegenerator.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/**
 * 图片选择器
 */
@Composable
fun ImageSelector(
    images: List<com.imagegenerator.ui.viewmodel.SelectedImage>,
    maxImages: Int = 10,
    onAddImage: () -> Unit,
    onRemoveImage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // 标题
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "参考图片 (按顺序)",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "${images.size}/$maxImages",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 图片列表
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            // 添加按钮
            if (images.size < maxImages) {
                item {
                    AddImageButton(onClick = onAddImage)
                }
            }

            // 已选图片 - 使用 itemsIndexed 保持顺序
            itemsIndexed(images) { index, image ->
                ImageItem(
                    uri = image.uri,
                    name = image.name,
                    index = index + 1,  // 显示序号，从1开始
                    onRemove = { onRemoveImage(image.uri) }
                )
            }
        }
    }
}

/**
 * 添加图片按钮
 */
@Composable
private fun AddImageButton(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(80.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "添加图片",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 图片项
 */
@Composable
private fun ImageItem(
    uri: String,
    name: String,
    index: Int,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(80.dp)
    ) {
        // 图片
        AsyncImage(
            model = uri,
            contentDescription = name,
            modifier = Modifier
                .fillMaxSize()
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(8.dp)
                ),
            contentScale = ContentScale.Crop
        )

        // 序号标签
        Surface(
            modifier = Modifier
                .padding(4.dp)
                .align(Alignment.TopStart),
            shape = RoundedCornerShape(4.dp),
            color = MaterialTheme.colorScheme.primary
        ) {
            Text(
                text = index.toString(),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
            )
        }

        // 删除按钮
        Surface(
            modifier = Modifier
                .padding(4.dp)
                .size(20.dp)
                .align(Alignment.TopEnd),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.error,
            onClick = onRemove
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "移除",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}
