#!/bin/bash
# DSH Android 控制台构建脚本（lead 直接执行，云构建走的也是它）
# 路径说明：gradle assembleDebug 在本环境/部分 runner 上会碰到
# 「already contains entry AndroidManifest.xml」增量打包 bug，
# 故改用 bundleDebug（不同打包代码路径）+ bundletool 转 universal APK。
set -e

SDK=${ANDROID_HOME:-/opt/android-sdk}
PROJECT=$(git rev-parse --show-toplevel 2>/dev/null || pwd)
ABOUT=$PROJECT/app/build/outputs/bundle/debug/app-debug.aab
BT=$SDK/build-tools/33.0.2
export ANDROID_HOME=$SDK
unset ANDROID_SDK_ROOT

echo "== 1. Gradle bundle 构建 =="
GRADLE_BIN=${GRADLE_BIN:-gradle}
if ! command -v "$GRADLE_BIN" >/dev/null 2>&1; then
    echo "gradle 未找到，请先安装 Gradle 8.9" >&2
    exit 1
fi
cd "$PROJECT"
"$GRADLE_BIN" :app:bundleDebug --no-build-cache

echo "== 2. 下载 bundletool =="
BT_JAR=$PROJECT/bundletool-all.jar
VER=${BUNDLETOOL_VERSION:-1.17.2}
curl -sSL -o "$BT_JAR" \
  "https://github.com/google/bundletool/releases/download/${VER}/bundletool-all-${VER}.jar"

echo "== 3. 密钥库 =="
KS=$PROJECT/debug.keystore
if [ ! -f "$KS" ]; then
    keytool -genkeypair -v -keystore "$KS" -storepass android \
        -alias androiddebugkey -keypass android \
        -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Android Debug,O=Android,C=US"
fi

echo "== 4. bundle 转 universal APK =="
APKS=$PROJECT/apks.zip
java -jar "$BT_JAR" build-apks \
  --bundle="$ABOUT" --output="$APKS" --mode=universal \
  --ks="$KS" --ks-pass=pass:android

echo "== 5. 提取 APK =="
APK_SIGNED=$PROJECT/DeepSeekHarness.apk
unzip -p "$APKS" universal.apk > "$APK_SIGNED"

echo "== 6. 校验签名 =="
"$BT/apksigner" verify --print-certs "$APK_SIGNED"

ls -lh "$APK_SIGNED"
echo "APK 路径: $APK_SIGNED"
