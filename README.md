# 晴笺

晴笺是一款离线优先的私人日记应用，支持图文日记、日历、主题、每日摘录、本机备份和 PDF 导出。日记默认保存在设备上。

## 安装

从 [v2.1.0 Release](https://github.com/LeoZLiang/qingjian/releases/tag/v2.1.0) 下载 `qingjian-v2.1.0.apk`。需要 Android 8.0 或更新版本。已有旧版时，升级前先在应用内导出备份，再覆盖安装。

## 界面预览

| 首页 | 编辑日记 | 日历 |
| --- | --- | --- |
| ![首页](docs/screenshots/home.png) | ![编辑日记](docs/screenshots/editor.png) | ![日历](docs/screenshots/calendar.png) |

更多预览见 [界面截图目录](docs/screenshots)。

## 源码

| 位置 | 内容 |
| --- | --- |
| [index.html](index.html) 及根目录的 JavaScript、CSS | 网页端入口、日记功能及主题 |
| [assets](assets) | 六张场景图、SVG 图标及内置摘录数据 |
| [android](android) | Android WebView 宿主、原生接口及构建配置 |
| [android/app/src/main/assets](android/app/src/main/assets) | 打入 APK 的网页资源 |

网页资源有两份。修改网页端后，将相关文件同步到 Android 的 `assets` 目录，再重新构建 APK。

### 网页预览

在仓库根目录启动 HTTP 服务，然后打开 [本地预览](http://localhost:8765)。

```sh
python -m http.server 8765
```

### Android 构建

使用 JDK 17 和 Android SDK 34。可在 Android Studio 中打开 `android`，或设置 `JAVA_HOME` 与 `ANDROID_HOME` 后，在该目录运行 Gradle Wrapper。

```sh
./gradlew :app:assembleDebug
```

Windows 使用 `gradlew.bat :app:assembleDebug`。调试包位于 `android/app/build/outputs/apk/debug/app-debug.apk`。运行 `:app:assembleRelease` 可生成未签名的发布包。要延续正式版的覆盖安装，需使用原发布签名。

## 内置素材

场景图含《蜡笔小新》相关插画，内置摘录来自用户整理的四部作品。摘录的作品归属沿用原素材记录。
