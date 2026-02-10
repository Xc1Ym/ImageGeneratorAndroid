@echo off
REM 图片生成工具 Android App 构建脚本 (Windows)

echo ======================================
echo   图片生成工具 Android App 构建脚本
echo ======================================
echo.

REM 检查JAVA_HOME
if "%JAVA_HOME%"=="" (
    echo 警告: JAVA_HOME 未设置
    echo 尝试使用系统的 java 命令...
    where java >nul 2>nul
    if %errorlevel% neq 0 (
        echo 错误: 未找到 Java，请安装 JDK 17
        exit /b 1
    )
)

REM 检查ANDROID_HOME
if "%ANDROID_HOME%"=="" (
    echo 错误: ANDROID_HOME 未设置
    echo 请设置 ANDROID_HOME 环境变量指向 Android SDK 路径
    exit /b 1
)

echo 构建类型: %1
echo.

REM 清理旧的构建
echo 1. 清理旧的构建...
call gradlew.bat clean

REM 构建项目
if "%1"=="release" (
    echo 2. 构建 Release 版本...
    call gradlew.bat assembleRelease
    echo.
    echo ✅ Release APK 构建完成!
    echo 📦 APK 位置: app^/build^/outputs^/apk^/release^/app-release.apk
) else if "%1"=="debug" (
    echo 2. 构建 Debug 版本...
    call gradlew.bat assembleDebug
    echo.
    echo ✅ Debug APK 构建完成!
    echo 📦 APK 位置: app^/build^/outputs^/apk^/debug^/app-debug.apk
) else (
    echo 2. 构建 Debug 版本...
    call gradlew.bat assembleDebug
    echo.
    echo ✅ Debug APK 构建完成!
    echo 📦 APK 位置: app^/build^/outputs^/apk^/debug^/app-debug.apk
)

echo.
echo ======================================
echo   构建完成!
echo ======================================
pause
