# 图片生成工具 Android App

一个功能完整的 Android 图片生成应用，使用 Kotlin 和 Jetpack Compose 构建，集成 tu-zi.com API 实现高质量 AI 图片生成。

## 📸 预览截图

![App 演示](https://github.com/Xc1Ym/ImageGeneratorAndroid/raw/master/img/PixPin_2026-03-02_10-59-50.gif)

## ✨ 功能特性

### 核心功能
- 🎨 **多种 AI 模型**：支持 Gemini 3 Pro (1k/2k/4k) 三种分辨率
- 📐 **多种尺寸比例**：1:1、16:9、9:16、4:5、5:4 等常用比例
- 🖼️ **参考图片上传**：支持最多 10 张参考图片，**按顺序**影响生成结果
- 📥 **自动保存相册**：生成完成自动下载到系统相册
- 🔄 **自动轮询**：后台自动检查任务状态，完成后立即下载

### 用户体验
- 💾 **智能记忆**：自动保存 API Token、Prompt、尺寸比例偏好
- 📊 **任务管理**：查看所有任务历史，支持删除操作
- 🌙 **Material 3 设计**：现代化 UI，支持深色模式
- ⚡ **流畅交互**：基于 Jetpack Compose 的高性能界面

## 🛠️ 技术栈

### 核心框架
- **UI 框架**：Jetpack Compose + Material 3
- **架构模式**：MVVM + Clean Architecture
- **依赖注入**：Hilt
- **异步处理**：Kotlin Coroutines + Flow

### 数据与网络
- **本地数据库**：Room
- **网络请求**：Retrofit 2 + OkHttp
- **配置存储**：DataStore Preferences
- **图片加载**：Coil

### 后台任务
- **任务调度**：WorkManager
- **前台服务**：用于长时间轮询

## 📁 项目结构

```
app/src/main/java/com/imagegenerator/
├── data/
│   ├── api/              # API 服务层
│   │   ├── ApiService.kt           # tu-zi API 接口定义
│   │   ├── RequestBodyHelper.kt   # Multipart 请求辅助
│   │   └── RetrofitClient.kt      # Retrofit 客户端配置
│   ├── db/               # Room 数据库
│   │   ├── TaskDao.kt              # 任务数据访问对象
│   │   ├── TaskEntity.kt           # 任务数据库实体
│   │   └── AppDatabase.kt          # 数据库配置
│   ├── model/            # 数据模型
│   │   ├── Task.kt                 # 任务领域模型
│   │   ├── VideoModel.kt           # 图片生成模型枚举
│   │   ├── ImageSize.kt            # 尺寸比例枚举
│   │   └── CreateTaskResponse.kt   # API 响应模型
│   ├── preferences/      # DataStore 配置
│   │   └── DataStoreManager.kt     # 偏好存储管理
│   └── repository/        # 仓库层
│       └── TaskRepository.kt       # 任务业务逻辑
├── ui/
│   ├── components/       # 可复用组件
│   │   ├── TaskCard.kt             # 任务卡片组件
│   │   ├── ImageSelector.kt       # 图片选择器
│   │   └── CommonDialogs.kt       # 通用对话框
│   ├── screens/          # 页面
│   │   └── HomeScreen.kt           # 主页面
│   └── viewmodel/        # ViewModel
│       └── TaskViewModel.kt        # 任务 ViewModel
├── di/                  # 依赖注入
│   └── AppModule.kt              # 应用模块
├── manager/            # 管理器
│   ├── FileManager.kt            # 文件管理（下载、保存）
│   └── PollingManager.kt         # 轮询管理
├── MainActivity.kt     # 主 Activity
└── ImageGeneratorApp.kt # Application 类
```

## 🚀 快速开始

### 环境要求
- **JDK**: 17
- **Android SDK**: 34
- **Gradle**: 8.5+
- **最低 Android 版本**: Android 7.0 (API 24)

### 编译步骤

#### 使用 Android Studio
1. 克隆仓库：`git clone <repository-url>`
2. 用 Android Studio 打开项目
3. 等待 Gradle 同步完成
4. 连接 Android 设备或启动模拟器
5. 点击 Run 按钮（或按 Shift+F10）

#### 使用命令行
```bash
# Debug 版本
./gradlew assembleDebug

# Release 版本（需要配置签名）
./gradlew assembleRelease

# 安装到设备
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 📝 使用说明

### 1. 配置 API Token
首次打开应用时会提示输入 tu-zi.com 的 API Token。

### 2. 创建任务
1. 输入图片描述（Prompt）
2. 选择生成模型（1k/2k/4k）
3. 选择尺寸比例（1:1、16:9、9:16 等）
4. （可选）添加参考图片（最多 10 张，按顺序）
5. 点击"生成图片"

### 3. 查看任务
- 任务列表显示所有创建的任务
- 自动刷新状态
- 完成后自动下载到相册

## 🔐 签名配置

项目使用 `keystore.properties` 文件管理签名信息（已加入 .gitignore）：

```properties
storePassword=your_store_password
keyPassword=your_key_password
keyAlias=image_generator
storeFile=release.keystore
```

## 📦 主要依赖

| 库 | 版本 | 用途 |
|---|------|------|
| Jetpack Compose | BOM 2024.02.00 | UI 框架 |
| Material 3 | 1.2.0 | Material Design 组件 |
| Room | 2.6.1 | 本地数据库 |
| Retrofit | 2.9.0 | 网络请求 |
| Hilt | 2.50 | 依赖注入 |
| WorkManager | 2.9.0 | 后台任务 |
| Coil | 2.5.0 | 图片加载 |
| DataStore | 1.0.0 | 配置存储 |
| Timber | 5.0.1 | 日志记录 |

## 🎯 API 集成

使用 [tu-zi.com](https://api.tu-zi.com) 的 nano-banana 异步图片生成 API：

- **端点**：`POST /v1/videos`
- **查询**：`GET /v1/videos/{id}`
- **模型**：`gemini-3-pro-image-preview-{1k,2k,4k}-async`
- **尺寸**：支持 `1:1`、`16:9`、`9:16`、`4:5`、`5:4` 等比例

## 📱 应用信息

- **包名**：`com.imagegenerator`
- **版本**：1.0
- **版本码**：1
- **最低 SDK**：24 (Android 7.0)
- **目标 SDK**：34 (Android 14)

## 🔄 更新日志

### v1.0.0 (2026-02-10)
- ✨ 初始版本发布
- 🎨 支持三种分辨率模型 (1k/2k/4k)
- 📐 支持五种尺寸比例
- 🖼️ 支持最多 10 张参考图片上传
- 📥 图片自动保存到系统相册
- 💾 智能保存用户偏好设置
- 🌙 Material 3 设计语言

## 📄 许可证

本项目基于原有的 Python 图片生成工具重构而来，实现 Android 原生体验。

## 👨‍💻 开发者

由 Claude Sonnet 4.5 辅助开发，使用 Kotlin + Jetpack Compose 构建。

---

**享受 AI 图片创作的乐趣！** 🎨
