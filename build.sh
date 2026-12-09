#!/bin/bash
# DSH Android 控制台构建脚本（lead 可直接执行）
# 前置：JDK 17 + Android SDK（platform-33、build-tools 33.0.2）+ Gradle 8.7
set -e

SDK=${ANDROID_HOME:-/opt/android-sdk}
PROJECT=$(git rev-parse --show-toplevel 2>/dev/null || pwd)
OUT=$PROJECT/app/build/outputs/apk/debug
export ANDROID_HOME=$SDK
unset ANDROID_SDK_ROOT

echo "== 1. Gradle 构建 =="
GRADLE_BIN=${GRADLE_BIN:-gradle}
if ! command -v "$GRADLE_BIN" >/dev/null 2>&1; then
    echo "gradle 未找到，请先安装 Gradle 8.7" >&2
    exit 1
fi
cd "$PROJECT"
"$GRADLE_BIN" clean assembleDebug --no-build-cache

echo "== 2. 签名（debug keystore + apksigner）="
KS=$PROJECT/debug.keystore
if [ ! -f "$KS" ]; then
    keytool -genkeypair -v -keystore "$KS" -storepass android \
        -alias androiddebugkey -keypass android \
        -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Android Debug,O=Android,C=US"
fi
APK_UNSIGNED=$OUT/app-debug.apk
APK_SIGNED=$PROJECT/DeepSeekHarness.apk
"$SDK/build-tools/33.0.2/apksigner" sign \
    --ks "$KS" --ks-pass pass:android \
    --out "$APK_SIGNED" "$APK_UNSIGNED"

echo "== 3. 校验签名 =="
"$SDK/build-tools/33.0.2/apksigner" verify --print-certs "$APK_SIGNED"

ls -lh "$APK_SIGNED"
echo "APK 路径: $APK_SIGNED"
