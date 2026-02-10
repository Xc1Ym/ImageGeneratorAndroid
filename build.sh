#!/bin/bash
# 图片生成工具 Android App 构建脚本

set -e

echo "======================================"
echo "  图片生成工具 Android App 构建脚本"
echo "======================================"
echo ""

# 检查JAVA_HOME
if [ -z "$JAVA_HOME" ]; then
    echo "警告: JAVA_HOME 未设置"
    echo "尝试使用系统的 java 命令..."
    if ! command -v java &> /dev/null; then
        echo "错误: 未找到 Java，请安装 JDK 17"
        exit 1
    fi
fi

# 检查Android SDK
if [ -z "$ANDROID_HOME" ]; then
    echo "错误: ANDROID_HOME 未设置"
    echo "请设置 ANDROID_HOME 环境变量指向 Android SDK 路径"
    exit 1
fi

echo "构建类型: $1"
echo ""

# 清理旧的构建
echo "1. 清理旧的构建..."
./gradlew clean

# 构建项目
if [ "$1" == "release" ]; then
    echo "2. 构建 Release 版本..."
    ./gradlew assembleRelease
    echo ""
    echo "✅ Release APK 构建完成!"
    echo "📦 APK 位置: app/build/outputs/apk/release/app-release.apk"
elif [ "$1" == "debug" ]; then
    echo "2. 构建 Debug 版本..."
    ./gradlew assembleDebug
    echo ""
    echo "✅ Debug APK 构建完成!"
    echo "📦 APK 位置: app/build/outputs/apk/debug/app-debug.apk"
else
    echo "2. 构建 Debug 版本..."
    ./gradlew assembleDebug
    echo ""
    echo "✅ Debug APK 构建完成!"
    echo "📦 APK 位置: app/build/outputs/apk/debug/app-debug.apk"
fi

echo ""
echo "======================================"
echo "  构建完成!"
echo "======================================"
