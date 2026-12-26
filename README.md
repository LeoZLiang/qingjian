# 晴笺

晴笺是我做的一本 Android 日记本。有些日子想写满一页，有些日子只想留下一张照片，或者记一句刚读到的话。打开晴笺，写多写少都随你。

## 安装

**[直接下载晴笺 v2.1.0（APK）](https://github.com/LeoZLiang/qingjian/releases/download/v2.1.0/qingjian-v2.1.0.apk)** · [查看版本说明与校验文件](https://github.com/LeoZLiang/qingjian/releases/tag/v2.1.0)

适用于 Android 8.0 及以上。已经装过晴笺的话，先从应用里导出一份备份，再覆盖安装。

## 用晴笺记些什么

- **写日记**：写几句今天的心情，配上照片、录音或贴纸。想慢慢写的时候，也可以换一种纸张。
- **翻翻以前的日子**：从日历按日期找回旧日记，或在相册里回看照片。纪念日和待办也可以顺手记在这里。
- **换个喜欢的样子**：有抹茶绿、天空蓝和夜间星空等主题，配上小新和小白的场景图。
- **把日记留在自己手里**：日记默认保存在设备上，可离线写，也能设置隐私密码、导出加密备份或保存为 PDF。

## 每日金句

我选了《三体》《文化苦旅》《置身事内》和《知否知否应是绿肥红瘦》里想留住的原句，整理成了 **290 条摘录**。有时翻到的是一句关于宇宙的话，有时是旅行中的一眼风景，也会读到关于世事和人情的片段。

首页默认按作品轮换，每天读一条，也可以在「我的 → 每日摘录」改成每天两条。长句点开就能读全文，喜欢的可以收藏，也可以把自己遇到的句子加进去。

## 界面预览

| 首页 | 编辑日记 | 日历 |
| --- | --- | --- |
| ![首页](docs/screenshots/home.png) | ![编辑日记](docs/screenshots/editor.png) | ![日历](docs/screenshots/calendar.png) |

更多预览见 [界面截图目录](docs/screenshots)。

### 小新和小白

| 草地上的风 | 抹茶色的午后 | 星空下 |
| --- | --- | --- |
| <img src="docs/illustrations/breezy-day.png" alt="蓝天下奔跑的小新和小白" width="150"> | <img src="docs/illustrations/meadow.png" alt="躺在草地上的小新和小白" width="150"> | <img src="docs/illustrations/starry-night.png" alt="星空下的小新和小白" width="150"> |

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

场景图与预览插画含《蜡笔小新》相关角色。内置摘录按整理时记录的作品归属展示。
