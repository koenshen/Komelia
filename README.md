# Komelia - Komga media client

## 下载与构建定制版

在 [Build APK and MSI](https://github.com/koenshen/Komelia/actions/workflows/build.yml) 选择 `Run workflow` 和 `main`，或推送与构建版本完全一致的数字标签（例如 `0.20.10001`）。工作流用同一个提交并行构建两端。进入成功的运行记录，在 **Artifacts** 分别下载 Android 和 Windows 压缩包并解压。

| 设备 | 安装包示例 | 安装说明 |
| --- | --- | --- |
| Android 平板或手机 | `Komelia-0.20.10001-Android.apk` | 支持 arm64-v8a、armeabi-v7a 和 x86_64。包名为 `io.github.koenshen.komelia`。首次安装需要重新登录，后续使用同一签名升级。 |
| Windows x64 | `Komelia-0.20.10001-Windows-x64.msi` | 退出 Komelia，再运行安装程序。沿用原安装标识和本机数据目录。安装后从开始菜单启动，无需使用预览脚本。 |

应用从 [本仓库的 Releases](https://github.com/koenshen/Komelia/releases) 检查正式更新。发布时请将两个安装包放在同一个版本下，每种格式各一个。仅上传到 Actions 或保留为草稿的构建不会触发应用内更新。

### 构建依赖与签名

- 工作流从源码编译 Kotlin 客户端，原生库和两份 EPUB 阅读器页面取自匹配版本的上游 APK、MSI。提取前会核对 SHA-256。升级上游时，请先确认资源兼容，再更新 [校验值](.github/scripts/prepare-runtime.py)。修改原生代码或 EPUB 阅读器后，需要改用下方的源码构建流程重新生成这些资源。
- Android 签名步骤使用仓库 Actions Secrets 中的 `KOMELIA_KEYSTORE`（Base64 编码的 PKCS#12 密钥库，别名 `komelia`）和 `KOMELIA_STORE_PASSWORD`（密钥库与私钥使用相同密码）。请妥善备份签名材料，切勿提交到仓库。Windows MSI 未配置代码签名。

### Upstream downloads

- Latest prebuilt release is available at https://github.com/Snd-R/Komelia/releases
- Google Play Store https://play.google.com/store/apps/details?id=io.github.snd_r.komelia
- F-Droid https://f-droid.org/packages/io.github.snd_r.komelia/
- AUR package https://aur.archlinux.org/packages/komelia

## 定制版版本号

**`0.20.10001` 表示基于上游 `0.20.0` 的第 1 次定制修订。** Android 和 Windows 使用相同的三段式版本名。

- 上游版本 `major.minor.patch` 取自 [gradle/libs.versions.toml](gradle/libs.versions.toml) 的 `app-version`，同步上游时保留该值。
- 定制修订号 `revision` 取自 [gradle.properties](gradle.properties) 的 `komelia.revision=1`。在相同上游版本上再次发布时，只需递增修订号。

构建时保留上游版本的前两段，按 `major.minor.(10000 + 100 × patch + revision)` 计算定制版版本名。

| 上游版本 | 定制修订号 | 定制版版本名 |
| --- | ---: | --- |
| `0.20.0` | 1 | `0.20.10001` |
| `0.20.0` | 2 | `0.20.10002` |
| `0.20.3` | 2 | `0.20.10302` |
| `0.21.0` | 2 | `0.21.10002` |

反查时，将第三段减去 `10000`，再除以 `100`。整数商是上游补丁号，余数是定制修订号。例如 `0.20.10302` 的第三段减去 `10000` 得到 `302`，除以 `100` 得商 `3`、余数 `2`，对应上游 `0.20.3` 的第 2 次修订。

### 发布前检查

- 上游补丁号取 `0–99`，定制修订号取 `1–99`。同一上游版本的修订号用到 `99` 后，请先升级上游版本或调整编号方案。
- Android 的安装版本号 `versionCode` 按 `android-versionCode × 100 + revision` 计算。上游的 `android-versionCode` 同样来自 `gradle/libs.versions.toml`。例如 `25 × 100 + 1 = 2501`，结果不得超过 `2100000000`。
- **每次发布都要确认定制版版本名和 Android 的 `versionCode` 均高于上一版。** 如果上游只改了版本名，仍沿用原来的 `android-versionCode`，请继续递增修订号，避免安装版本号回退。

## Windows 本地预览（Preview.cmd，仅适用于历史版本 0.20.0）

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
