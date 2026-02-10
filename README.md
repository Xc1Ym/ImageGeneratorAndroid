# 图片生成工具 Android App

这是一个基于 Kotlin 和 Jetpack Compose 的 Android 应用，用于通过 API 生成图片。

## 功能特性

- 🎨 **多模型支持**：支持 1k/2k/4k 三种图片生成模型
- 📤 **参考图片**：支持上传多张参考图片（最多10张）
- 🔄 **自动轮询**：每 3 分钟自动检查未完成任务状态
- 📥 **自动下载**：任务完成后自动下载图片到本地
- 💾 **历史记录**：查看所有任务历史，支持清理已完成和失败任务
- 🔐 **配置保存**：API Token、Prompt、图片路径自动保存和加载
- 🌙 **深色模式**：支持深色模式

## 技术栈

- **UI**: Jetpack Compose + Material3
- **架构**: MVVM + Repository Pattern
- **依赖注入**: Hilt
- **数据库**: Room
- **网络**: Retrofit + OkHttp
- **异步处理**: Coroutines + Flow
- **后台任务**: WorkManager
- **配置存储**: DataStore
- **图片加载**: Coil

## 项目结构

```
app/src/main/java/com/imagegenerator/
├── data/
│   ├── api/          # API接口
│   ├── db/           # Room数据库
│   ├── model/        # 数据模型
│   ├── preferences/  # DataStore配置
│   └── repository/   # 仓库层
├── ui/
│   ├── components/   # UI组件
│   ├── screens/      # 页面
│   ├── theme/        # 主题
│   └── viewmodel/    # ViewModel
├── di/               # 依赖注入模块
├── manager/          # 管理器
├── util/             # 工具类
├── MainActivity.kt   # 主Activity
└── ImageGeneratorApp.kt # Application类
```

## 配置说明

### API Token
首次打开应用时会提示输入 API Token。Token 会加密保存在本地。

### 轮询设置
- 默认每 3 分钟轮询一次未完成任务
- 可通过顶部工具栏开启/停止轮询
- 使用 WorkManager 实现定期后台轮询

### 图片存储
- 下载的图片保存在：`Android/data/com.imagegenerator/files/Pictures/photo/`
- 成功记录保存在：`success_urls.txt`

## 编译说明

### 要求
- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17
- Android SDK 34
- Gradle 8.2

### 编译步骤
1. 克隆项目
2. 用 Android Studio 打开项目
3. 等待 Gradle 同步完成
4. 连接 Android 设备或启动模拟器
5. 点击 Run 按钮

## 依赖版本

主要依赖版本：
- Compose BOM: 2024.02.00
- Room: 2.6.1
- Retrofit: 2.9.0
- Hilt: 2.50
- WorkManager: 2.9.0
- Coil: 2.5.0

## 许可证

本项目基于原有的 Python 图片生成工具重构而来。

## 更新日志

### v1.0.0
- 初始版本发布
- 支持基本的图片生成功能
- 自动轮询和下载
- 任务历史管理
