# HTML2APK · 手机端 HTML → APK 转换器

HTML2APK 是一个不需要电脑的 Android 应用：在手机上选择 HTML 文件并填写应用名、包名，即可在本地生成可安装的 APK。二进制清单编码、ZIP 组装、v1/v2 签名全部由纯 Java 实现，全程离线，不依赖 aapt2 / d8 / Gradle / Android SDK / 服务器。

当前发布：**v1.3.1**（与 v1.3 为同一 APK 构建）　｜　系统要求：**Android 8.0（API 26）及以上**　｜　许可证：**MIT**

## 界面预览

> 截图占位：主界面包含「选择 HTML 文件」「应用名称」「包名」「生成 APK」「安装」等区域；后续可替换为实际截图或 GIF。

## 下载与安装

- 下载地址：[Releases · HTML-TO-APK](https://github.com/gfgjdkf/HTML-TO-APK/releases/latest)
- 安装包：`HTML2APK-v1.3.1.apk`
- 系统要求：Android 8.0（API 26）及以上
- 安装步骤：
  1. 下载 APK 到手机；
  2. 在系统提示中允许「安装未知来源应用」；
  3. 按提示完成安装。

## 使用步骤

1. 打开 HTML2APK，选择一个本地 HTML 文件。
2. 填写应用名称和包名（建议使用全小写的反向域名，例如 `com.example.myapp`）。
3. 点击生成，等待 APK 构建完成。
4. 点击安装，按系统提示允许安装。
5. 生成的应用已将 HTML 内置在 APK 中，可离线打开；页面通过 `file://` 加载，请求远程接口会受到跨域限制。

## 功能特性

- 手机端离线完成打包与签名，无需电脑、服务器或网络。
- 纯 Java 打包链路：手写 AXML、ZIP 组装、内嵌 apksig 完成 v1/v2 签名。
- 支持填写应用名称和包名，一键生成并调起系统安装器。
- 运行时按包名为每个应用生成独立的 RSA 2048 密钥和自签名证书，工程内不保存私钥。
- 中英双语界面，跟随系统语言，也可在标题栏手动切换。

## 已知限制

- 生成的应用没有自定义图标：手机端无法生成 `resources.arsc`，桌面显示系统默认图标。
- 同包名覆盖升级依赖本机保存的签名密钥；清除应用数据或更换设备后需要先卸载旧版。
- 网页通过 `file://` 加载，请求远程接口会遇到跨域限制，纯本地页面不受影响。
- 本应用自身包名为 `com.htmitoapk.A`，包含大写字母；部分应用商店要求包名全小写。
- 最低支持 Android 8.0（API 26）。

## 版本历史

| 版本 | 说明 |
|---|---|
| v1.0 | 第一版；`versionName` 1.0 / `versionCode` 1；包名 `com.doubao.html2apk` |
| v1.1 | 英文版中间构建；`versionName` 1.1 / `versionCode` 2；包名 `com.doubao.html2apk` |
| v1.2 | 源码阶段；`versionName` 1.2 / `versionCode` 3；采用固定密钥方案，无独立 APK 资产 |
| v1.3 | 第二版；`versionName` 1.3 / `versionCode` 4；包名 `com.htmitoapk.A`，改为按包名在运行时生成密钥 |
| v1.3.1 | 与 v1.3 为同一 APK 构建（SHA256 相同），仅做规范命名、源码打包与文档整理 |

> `HTML2APK-v1.3.1.apk` 与 gfgjdkf 仓库的 `HTML2APK-v1.3.apk` 为同一文件，SHA256 均为 `dc84ba2b5c8a7f118d44cb1a87847e18c7f32057c8d581ed6530531a099cbd26`。

## 源码与构建

源码与完整安卓工程位于 [gfgjdkf/gfgjdkf](https://github.com/gfgjdkf/gfgjdkf)，源码包可在该仓库的 [Releases](https://github.com/gfgjdkf/gfgjdkf/releases/latest) 下载（`HTML2APK-Android-v1.3.1-source.zip`）。

本地构建需要 JDK 17、Android build-tools 34 和 platform 34：

```bash
export JDK=/path/to/jdk-17
export SDK=/path/to/android-sdk
bash tools/build.sh
# 产物：build/HTML2APK.apk
```

首次运行会自动在 `keys/` 下生成构建签名密钥（已加入 `.gitignore`）；也可以通过 `KS_PATH`、`KS_ALIAS`、`KS_PASS` 使用自己的密钥。

## 安全与签名

- 仓库不包含任何私钥，也不需要在仓库中存放密钥。
- 工具运行时为本机生成的每个包名单独创建 RSA 2048 密钥和自签名证书，保存在应用私有目录 `files/signing/`。
- 同一包名复用同一套密钥，可以覆盖升级；不同包名、不同设备之间互不影响。
- 构建本工具自身 APK 的签名密钥由构建者在本地生成，不随仓库分发。

## 许可证

本项目使用 [MIT License](LICENSE)。

`libs/apksigner.jar` 来自 Android Open Source Project，使用 Apache License 2.0。

## FAQ

**生成的 APK 为什么没有图标？**
自定义图标需要 `resources.arsc`，目前手机端无法生成；生成的应用会显示系统默认图标。

**重新生成后为什么提示签名不一致？**
同一包名的覆盖升级依赖本机保存的签名密钥。清除应用数据或更换设备后密钥会变化，需要先卸载旧版再安装。

**生成的网页为什么请求不了接口？**
页面通过 `file://` 加载，浏览器安全策略会限制跨域请求；纯本地页面不受影响。

**支持哪些 Android 版本？**
Android 8.0（API 26）及以上。
