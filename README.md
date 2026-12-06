# HTML2APK · 手机端 HTML → APK 转换器

[English](README.en.md) | 简体中文

HTML2APK 是一个不需要电脑的 Android 应用：在手机上选择 HTML 文件并填写应用名、包名，即可在本地生成可安装的 APK。二进制清单编码、ZIP 组装、v1/v2 签名全部由纯 Java 实现，全程离线，不依赖 aapt2 / d8 / Gradle / Android SDK / 服务器。

当前发布：**v1.3.1**（与 v1.3 为同一 APK 构建）　｜　系统要求：**Android 8.0（API 26）及以上**　｜　许可证：**MIT**

## 界面预览

> 截图占位：主界面包含「选择 HTML 文件」「应用名称」「包名」「生成 APK」「安装」等区域；后续可替换为实际截图或 GIF。

## 下载与安装

- 下载页面：[Releases · v1.3.1](https://github.com/gfgjdkf/HTML-TO-APK/releases/tag/v1.3.1)
- 安装包：[`HTML2APK-v1.3.1.apk`](https://github.com/gfgjdkf/HTML-TO-APK/releases/download/v1.3.1/HTML2APK-v1.3.1.apk)
- 源码包：[`HTML2APK-Android-v1.3.1-source.zip`](https://github.com/gfgjdkf/HTML-TO-APK/releases/download/v1.3.1/HTML2APK-Android-v1.3.1-source.zip)（源码同时已入库，见「目录结构」）
- 系统要求：Android 8.0（API 26）及以上
- 安装步骤：
  1. 下载 APK 到手机；
  2. 在系统提示中允许「安装未知来源应用」；
  3. 按提示完成安装。

## 资产与版本对应

源码已入库（`app/`、`src/`、`libs/`、`tools/`），两个资产随 tag `v1.3.1` 的 Release 发布。以下版本信息为对资产的实际读取结果。

| 资产 | 实测 versionName / versionCode | 对应 tag / 提交 | 说明 |
|---|---|---|---|
| `HTML2APK-v1.3.1.apk` | 1.3 / 4 | tag `v1.3.1`（源码提交 ba78678） | 应用 v1.3.1；与源码包同版本 |
| `HTML2APK-Android-v1.3.1-source.zip` | 1.3 / 4 | tag `v1.3.1`（源码提交 ba78678） | 源码已入库；与 APK 同版本（包名 com.htmitoapk.A 一致），APK 内 `assets/shell.dex` 与源码中的同名文件字节一致 |

## 使用步骤

1. 打开 HTML2APK，选择一个本地 HTML 文件。
2. 填写应用名称和包名（建议使用全小写的反向域名，例如 `com.example.myapp`）。
3. 点击生成，等待 APK 构建完成。
4. 点击安装，按系统提示允许安装。
5. 生成的应用已将 HTML 内置在 APK 中，可离线打开；页面通过 `file://` 加载，请求远程接口会受到跨域限制。

## 备份与迁移签名密钥

1. 在旧设备主界面底部点击「导出密钥」，设置至少 6 位密码并选择保存位置，得到 `.p12` 文件。
2. 将 `.p12` 文件传到新设备，或保存在安全位置。
3. 在新设备安装本应用后点击「导入密钥」，选择该文件并输入密码。
4. 导入后，同包名应用可继续覆盖升级；导入会覆盖新设备上同包名的现有密钥。

## 功能特性

- 手机端离线完成打包与签名，无需电脑、服务器或网络。
- 纯 Java 打包链路：手写 AXML、ZIP 组装、内嵌 apksig 完成 v1/v2 签名。
- 支持填写应用名称和包名，一键生成并调起系统安装器。
- 运行时按包名为每个应用生成独立的 RSA 2048 密钥和自签名证书，工程内不保存私钥。
- 签名密钥可导出为受密码保护的 PKCS12 备份，并在换机后通过系统文件选择器导入恢复。
- 中英双语界面，跟随系统语言，也可在标题栏手动切换。

## 目录结构

```
.
├── app/
│   ├── AndroidManifest.xml           应用清单（包名 com.htmitoapk.A）
│   ├── res/                          应用名称与图标资源
│   └── assets/shell.dex              网页外壳 dex（所有生成的应用共用）
├── src/com/doubao/html2apk/
│   ├── ConverterActivity.java        主界面：选文件 / 填名称 / 生成 / 安装（中英双语）
│   ├── ApkFileProvider.java          把 APK 交给系统安装器
│   ├── core/MiniApkBuilder.java      AXML 编码 + ZIP 组装 + apksig 签名
│   ├── core/OnDeviceKeys.java        按包名生成/缓存运行时签名身份，支持 PKCS12 导出与导入
│   └── shell/ShellActivity.java      生成应用的 WebView 外壳
├── libs/apksigner.jar                apksig 签名库（Apache License 2.0）
├── tools/build.sh                    无 Gradle 构建脚本（构建入口）
├── README.md / README.en.md
├── LICENSE
└── .gitignore
```

构建入口为 `tools/build.sh`，详见下节。

## 构建

需要 JDK 17、Android build-tools 34 与 platform 34：

```bash
export JDK=/path/to/jdk-17
export SDK=/path/to/android-sdk    # 含 build-tools/34.0.0 与 platforms/android-34/android.jar
bash tools/build.sh
# 产物：build/HTML2APK.apk
```

首次运行会在 `keys/` 下生成构建签名密钥 `app.p12` 与随机口令文件 `.pass`（权限 600，已被 `.gitignore` 排除）。也可通过 `KS_PATH`、`KS_ALIAS`、`KS_PASS` 指定已有密钥。

## 签名与密钥

- 仓库不包含私钥或 keystore；`.gitignore` 已排除 `keys/`、`*.p12`、`*.pk8`、`*.der` 等。
- 本工具自身签名：`tools/build.sh` 在首次构建时生成 `keys/app.p12`（PKCS12）与随机口令文件 `keys/.pass`，仅用于给本应用 APK 签名，不会打进 APK。
- 生成应用的签名：运行时由 `OnDeviceKeys` 按包名生成本机 RSA 2048 密钥与自签名证书（`CN=HTML2APK OnDevice`，SHA256withRSA，有效期至 2049-12-31），私钥与证书保存在应用私有目录 `files/signing/<包名>.pk8` 和 `.crt`。
- 备份与迁移：主界面「导出密钥」会把全部包名的密钥写入受密码保护的 PKCS12 文件；「导入密钥」可恢复这些密钥。备份文件包含私钥，请妥善保管；导入会覆盖同包名现有密钥。
- 升级一致性：同一设备上同一包名复用同一套密钥，可覆盖升级；清除应用数据、卸载或更换设备会生成新密钥，旧版本只能卸载后重装。
- 风险：签名身份只保存在本机，应用不做云端托管；请定期导出 PKCS12 备份，设备数据丢失或未备份会导致升级链断裂。该方案适合个人或内部使用，上架应用商店应改用固定发布密钥并妥善保管。

## 已知限制

- 生成的应用没有自定义图标：手机端无法生成 `resources.arsc`，桌面显示系统默认图标。
- 同包名覆盖升级依赖本机保存的签名密钥；更换设备前请先用「导出密钥 / 导入密钥」迁移，清除应用数据后需要先卸载旧版。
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

> 说明：当前 `main` 源码在 v1.3.1 基础上新增了签名密钥导出/导入；该功能尚未包含在现有 v1.3.1 APK 资产中。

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
