# Komelia - Komga media client

### Downloads:

- Latest prebuilt release is available at https://github.com/Snd-R/Komelia/releases
- Google Play Store https://play.google.com/store/apps/details?id=io.github.snd_r.komelia
- F-Droid https://f-droid.org/packages/io.github.snd_r.komelia/
- AUR package https://aur.archlinux.org/packages/komelia

## Windows 本地预览（Preview.cmd）

使用 `Preview.cmd` 可以在已安装的 **Komelia 0.20.0** 上试用主页分页和最新更新排序。脚本启动时优先加载同目录的 `changes.jar`，不会覆盖安装文件。

> **请先完全退出 Komelia。** 预览版和原版共用本机账号、设置和阅读进度。在预览版中保存的筛选器也会影响原版。

### 启动与退出

1. 打开项目下的 `build\komelia-check-1229\`，确认 `Preview.cmd` 和 `changes.jar` 在同一目录。
2. 双击 `Preview.cmd`，或在项目根目录打开 PowerShell，执行以下命令。

   ```powershell
   .\build\komelia-check-1229\Preview.cmd
   ```

3. 预览期间保持命令行窗口打开。要切回原版，退出预览版后从原来的 Komelia 快捷方式启动即可。

### 试用指定库的最新更新分页

在主页点击左上角的筛选图标，选择「添加筛选器」→ `Series` →「编辑」→ `Custom`。添加条件 `Library` → `Equals` → 目标书库，将排序设为 `LastModifiedDate`，方向设为 `DESC`。「范围」表示每页显示的系列数，例如 `50`。点击「完成」保存。

当结果超过一页时，分组底部会显示页码和上一页、下一页按钮。各个自定义系列分组可以独立翻页。若希望启动后只看到指定库，主页只保留这一组即可。

### 找不到文件或无法启动

- `build/` 下的预览文件仅在本地生成，Git 克隆和 GitHub 源码压缩包均不包含它们。已有预览文件请成对保留，清理构建目录前可将两者一起复制到其他目录。只有源码时，请参阅 [Build instructions](#build-instructions) 和 [Desktop App](#desktop-app) 构建桌面版。
- 脚本默认从 `%ProgramFiles%\Komelia\app` 加载 `desktopApp-0.20.0.jar`，并使用 `%ProgramFiles%\JetBrains\PyCharm 2024.3.2\jbr\bin\java.exe`。安装路径不同时，用文本编辑器修改脚本开头的 `APP` 和 `JAVA`，分别指向 Komelia 的 `app` 目录和 Java 21 的 `java.exe`。
- 在预览文件所在目录打开 PowerShell，运行 `.\Preview.cmd --dry-run` 可检查文件路径和 Java 启动参数。该命令不会打开图形界面。

## Screenshots

<details>
  <summary>Mobile</summary>
   <img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" alt="Komelia" width="270">  
   <img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" alt="Komelia" width="270">  
   <img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" alt="Komelia" width="270">  
   <img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" alt="Komelia" width="270">  
   <img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" alt="Komelia" width="270">  
   <img src="/fastlane/metadata/android/en-US/images/phoneScreenshots/6.png" alt="Komelia" width="270">  
</details>

<details>
  <summary>Tablet</summary>
   <img src="/fastlane/metadata/android/en-US/images/tenInchScreenshots/1.jpg" alt="Komelia" width="400" height="640">  
   <img src="/fastlane/metadata/android/en-US/images/tenInchScreenshots/2.jpg" alt="Komelia" width="400" height="640">  
   <img src="/fastlane/metadata/android/en-US/images/tenInchScreenshots/3.jpg" alt="Komelia" width="400" height="640">  
   <img src="/fastlane/metadata/android/en-US/images/tenInchScreenshots/4.jpg" alt="Komelia" width="400" height="640">  
   <img src="/fastlane/metadata/android/en-US/images/tenInchScreenshots/5.jpg" alt="Komelia" width="400" height="640">  
   <img src="/fastlane/metadata/android/en-US/images/tenInchScreenshots/6.jpg" alt="Komelia" width="400" height="640">  
</details>

<details>
  <summary>Desktop</summary>
   <img src="/screenshots/1.jpg" alt="Komelia" width="1280">  
   <img src="/screenshots/2.jpg" alt="Komelia" width="1280">  
   <img src="/screenshots/3.jpg" alt="Komelia" width="1280">  
   <img src="/screenshots/4.jpg" alt="Komelia" width="1280">  
   <img src="/screenshots/5.jpg" alt="Komelia" width="1280">  
</details>

## Translations
You can help translate this project to your language by using service provided by [Weblate](https://hosted.weblate.org/engage/komelia/)

[![Translation status](https://hosted.weblate.org/widget/komelia/horizontal-auto.svg)](https://hosted.weblate.org/engage/komelia/)

## Build instructions
Make sure you download all git submodules\
`git clone --recurse-submodules https://github.com/Snd-R/Komelia` \
if you already cloned repository without recurse command run\
`git submodule update --init --recursive`

Requires jdk 17 or higher\
Android and JVM targets require C and C++ compiler for native libraries and Node.js for epub readers build.\
Recommended way to build is by using docker images that contain all required build dependencies.\
If you want to build with system toolchain and dependencies try running:\
`./gradlew komeliaBuildNonJvmDependencies` (Linux Only)

## Desktop App
Replace <*platform*> placeholder with your target platform. \
Available platforms include: `linux-x86_64`, `windows-x86_64`

- `docker build -t komelia-build-<platfrom> . -f ./cmake/<paltform>.Dockerfile `
- `docker run -v .:/build komelia-build-<paltform>`
- `./gradlew <platform>_copyJniLibs`
- `./gradlew buildEpubReaders`

Then choose your packaging option:
- `./gradlew :desktopRun` to launch desktop app
- `./gradlew :desktopJar` output in `./komelia-app/desktopApp/build/compose/jars`
- `./gradlew :desktopDeb` output in `./komelia-app/desktopApp/build/compose/binaries`
- `./gradlew :desktopMsi` output in `./komelia-app/desktopApp/build/compose/binaries`

## Android App
Replace <*arch*> placeholder with your target architecture.\
Available architectures include:  `aarch64`, `armv7a`, `x86_64`, `x86`

- `docker build -t komelia-build-android . -f ./cmake/android.Dockerfile `
- `docker run -v .:/build komelia-build-android <arch>`
- `./gradlew <arch>_copyJniLibs`
- `./gradlew buildEpubReaders`

Then choose app build option:

- `./gradlew :androidDebug` output in `./komelia-app/androidApp/build/outputs/apk/debug`
- `./gradlew :androidRelease` output in `./komelia-app/androidApp/build/outputs/apk/release`


## Komf Wasm WebUI
run `./gradlew :komfWebUI` output will be in `./build/komf-webui`

## Komf Wasm Extension
for chrome `./gradlew :komfExtensionChrome` \
for firefox `./gradlew :komfExtensionFirefox` \
output archive will be in `./komelia-komf-extension/app/build/distributions`