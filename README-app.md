# DSH 容器控制台（Android 原生应用）

原生 Kotlin 应用（**纯 Android framework API，零第三方依赖**），用于管理 KernelSU 模块里跑 DSH WebUI 的 Ubuntu 容器。

## 功能

- **状态条**：HttpURLConnection 探测 `http://127.0.0.1:3080/`（2 秒超时），显示容器在线/离线
- **容器控制**：启动 / 停止 / 重启容器（通过 `su -c` 执行模块脚本）
  - 启动：`sh /data/adb/modules/dsh-container/bin/start.sh`
  - 停止：`sh /data/adb/modules/dsh-container/bin/stop.sh`
  - 重启：停止后再启动
- **WebView**：加载 WebUI（启用 JS、DOM storage，UA 保持默认，保证 webui 正常渲染）
- **WebView 工具条**：显示当前地址，一键复制
- **设置**：WebUI 地址可改（默认 `http://127.0.0.1:3080/`）；开机自启开关（`RECEIVE_BOOT_COMPLETED` receiver 备用通道）

## 装机后使用流程

1. **安装 APK**：模块 zip 解压后 APK 在 `app/DeepSeekHarness.apk`，用 `adb install` 或文件管理器安装
2. **授权 root**：打开 KernelSU 管理器 → 找到「DSH 控制台」→ 授予 root 权限（首次点「启动容器」时系统也会弹授权框，同样要允许）
3. **首次使用**：
   - 主界面状态条显示「○ 容器离线」时，点「启动容器」，等几秒后点「刷新状态」确认变绿
   - WebView 里即显示 DSH WebUI 操作界面
4. 地址被改过或换端口，去「⚙ 设置」改 WebUI 地址即可

## 构建

需要 JDK 17、Android SDK（platform-33、build-tools 33.0.2）、Gradle 8.7。环境准备：

```bash
apt-get install -y openjdk-17-jdk-headless unzip
# SDK 下载（dl.google.com 不通时用腾讯云镜像）
wget -O cmdtools.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
unzip cmdtools.zip -d /opt/android-sdk/cmdline-tools
# 然后装 platform-33、build-tools 33.0.2
# Gradle 发行包（国内镜像）
wget -O gradle.zip https://mirrors.cloud.tencent.com/gradle/gradle-8.7-bin.zip
unzip gradle.zip -d /opt/
```

项目配置：compileSdk 33、minSdk 26、targetSdk 33，纯 framework 依赖
（`implementation files("$androidSdk/platforms/android-33/android.jar")`），不下载任何三方库。

```bash
cd /root/workspace/dsh-android-app
/opt/gradle-8.7/bin/gradle assembleDebug
# 签名 + 产出
bash build.sh        # 或按 build.sh 里的步骤手动执行
```

签名：keytool 生成 debug keystore → `build-tools/33.0.2/apksigner` 签名（v1+v2+v3）。

## 文件结构

```
app/src/main/java/com/dsh/container/
├── MainActivity.kt    主界面 + WebView
├── SettingsActivity.kt 设置页
├── HttpProbe.kt       状态探测
├── SuExecutor.kt      su 执行器
├── ModuleScripts.kt   模块脚本路径
├── Prefs.kt           SharedPreferences
└── BootReceiver.kt    开机自启 receiver
```
