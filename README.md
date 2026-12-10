# HTML2APK · 手机端 HTML → APK 转换器

[English](README.en.md) | 简体中文

HTML2APK 是一个不需要电脑的 Android 应用：在手机上选择 HTML 文件并填写应用名、包名、版本信息，即可在本地生成可安装的 APK。二进制清单编码、ZIP 组装、v1/v2 签名全部由纯 Java 实现，全程离线，不依赖 aapt2 / d8 / Gradle / Android SDK / 服务器。

当前发布：**v1.3.2**　｜　系统要求：**Android 8.0（API 26）及以上**　｜　许可证：**MIT**

## 界面预览

> 截图占位：主界面包含「选择 HTML 文件」「应用名称」「包名」「生成 APK」「安装」等区域；后续可替换为实际截图或 GIF。

## 下载与安装

- 下载页面：[Releases · v1.3.2](https://github.com/gfgjdkf/HTML-TO-APK/releases/tag/v1.3.2)
- 安装包：[`HTML2APK-v1.3.2.apk`](https://github.com/gfgjdkf/HTML-TO-APK/releases/download/v1.3.2/HTML2APK-v1.3.2.apk)
- 源码包：[`HTML2APK-v1.3.2-source.zip`](https://github.com/gfgjdkf/HTML-TO-APK/releases/download/v1.3.2/HTML2APK-v1.3.2-source.zip)（源码同时已入库，见「目录结构」）
- 签名说明：v1.3.2 使用新签名证书（SHA-256 指纹 `A9:B2:84:26:6F:80:2E:DC:88:18:F2:F0:4E:03:07:EA:53:16:4D:66:89:FB:0A:95:EC:3B:DF:DF:0B:EA:19:31`），与 v1.3.1 不同；已安装旧版需先卸载再安装。
- 系统要求：Android 8.0（API 26）及以上
- 安装步骤：
  1. 下载 APK 到手机；
  2. 在系统提示中允许「安装未知来源应用」；
  3. 按提示完成安装。

## 资产与版本对应

源码已入库（`app/`、`src/`、`libs/`、`tools/`），两个资产随 tag `v1.3.2` 的 Release 发布。以下版本信息为对资产的实际读取结果。

| 资产 | 实测 versionName / versionCode | 对应 tag / 提交 | 说明 |
|---|---|---|---|
| `HTML2APK-v1.3.2.apk` | 1.3.2 / 5 | tag `v1.3.2`（源码提交 b18d15c） | 应用 v1.3.2；与源码包同版本 |
| `HTML2APK-v1.3.2-source.zip` | 1.3.2 / 5（源码清单） | tag `v1.3.2`（源码提交 b18d15c） | 源码已入库；APK 内 `assets/shell.dex` 由 `tools/build.sh` 从源码重新生成 |

以上资产与 tag 保持发布时状态。v1.3.2 使用新签名证书，与 v1.3.1 不同；已安装 v1.3.1 的用户需先卸载再安装。

## 使用步骤

1. 打开 HTML2APK，选择一个本地 HTML 文件。
2. 填写应用名称、包名（建议使用全小写的反向域名，例如 `com.example.myapp`）以及版本名称 / 版本号（默认 `1.0` / `1`）。
3. 点击生成，等待 APK 构建完成。
4. 点击安装，按系统提示允许安装。
5. 生成的应用已将 HTML 内置在 APK 中，可离线打开；页面通过 `file://` 加载，仅允许同源本地资源访问，不申请联网权限。

## 功能特性

- 手机端离线完成打包与签名，无需电脑、服务器或网络。
- 纯 Java 打包链路：手写 AXML、ZIP 组装、内嵌 apksig 完成 v1/v2 签名。
- 支持填写应用名称、包名、版本名称与版本号（默认 `1.0` / `1`），一键生成并调起系统安装器。
- 运行时按包名为每个应用生成独立的 RSA 2048 密钥和自签名证书，工程内不保存私钥。
- 生成的应用仅加载本地 assets：关闭 `file://` 跨源访问与明文流量，不申请 `INTERNET` 权限；JavaScript 仅为本地页面保留。
- 中英双语界面，跟随系统语言，也可在标题栏手动切换。

## 目录结构

```
.
├── app/
│   ├── AndroidManifest.xml           应用清单（包名 com.htmitoapk.A）
│   ├── res/                          应用名称与图标资源
│   └── assets/shell.dex              网页外壳 dex 的入库副本（构建时由 build.sh 重新生成）
├── src/com/doubao/html2apk/
│   ├── ConverterActivity.java        主界面：选文件 / 填名称 / 生成 / 安装（中英双语）
│   ├── ApkFileProvider.java          把 APK 交给系统安装器
│   ├── core/MiniApkBuilder.java      AXML 编码 + ZIP 组装 + apksig 签名
│   ├── core/OnDeviceKeys.java        按包名生成并缓存运行时签名身份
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

构建脚本会用 `javac` 编译 `src/com/doubao/html2apk/shell/ShellActivity.java`，再通过 build-tools 中的 `d8` 生成 `build/assets/shell.dex` 并打进 APK。`app/assets/shell.dex` 只是入库的预编译副本，构建时始终从源码重新生成，不会直接使用该副本；缺少 build-tools 时脚本会直接提示所需目录及环境变量，不会静默回退到旧 dex。

首次运行会在 `keys/` 下生成构建签名密钥 `app.p12` 与随机口令文件 `.pass`（权限 600，已被 `.gitignore` 排除）。也可通过 `KS_PATH`、`KS_ALIAS`、`KS_PASS` 指定已有密钥。

## 签名与密钥

- 仓库不包含私钥或 keystore；`.gitignore` 已排除 `keys/`、`*.p12`、`*.pk8`、`*.der` 等。
- 本工具自身签名：`tools/build.sh` 在首次构建时生成 `keys/app.p12`（PKCS12）与随机口令文件 `keys/.pass`，仅用于给本应用 APK 签名，不会打进 APK。
- 生成应用的签名：运行时由 `OnDeviceKeys` 按包名生成本机 RSA 2048 密钥与自签名证书（`CN=HTML2APK OnDevice`，SHA256withRSA，有效期至 2049-12-31），私钥与证书保存在应用私有目录 `files/signing/<包名>.pk8` 和 `.crt`。
- 升级一致性：同一设备上同一包名复用同一套密钥，可覆盖升级；清除应用数据、卸载或更换设备会生成新密钥，旧版本只能卸载后重装。
- 风险：签名身份只保存在本机，没有密钥托管或备份；设备数据丢失会导致升级链断裂。该方案适合个人或内部使用，上架应用商店应改用固定发布密钥并妥善保管。

## 已知限制

- 生成的应用没有自定义图标：手机端无法生成 `resources.arsc`，桌面显示系统默认图标。
- 同包名覆盖升级依赖本机保存的签名密钥；清除应用数据或更换设备后需要先卸载旧版。
- 生成的应用不申请 `INTERNET` 权限且关闭明文流量，只能使用打包进 APK 的本地资源，无法请求远程接口。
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
| v1.3.2 | `versionName` 1.3.2 / `versionCode` 5；WebView 安全加固、可配置版本名称/版本号、`shell.dex` 纳入构建；改用新签名证书，已安装旧版需卸载后重装 |

## 许可证

本项目使用 [MIT License](LICENSE)。

`libs/apksigner.jar` 来自 Android Open Source Project，使用 Apache License 2.0。

## FAQ

**生成的 APK 为什么没有图标？**
自定义图标需要 `resources.arsc`，目前手机端无法生成；生成的应用会显示系统默认图标。

**重新生成后为什么提示签名不一致？**
同一包名的覆盖升级依赖本机保存的签名密钥。清除应用数据或更换设备后密钥会变化，需要先卸载旧版再安装。

**生成的网页为什么请求不了接口？**
生成的应用不申请 `INTERNET` 权限，且 `usesCleartextTraffic` 为 `false`；`file://` 页面也只允许同源本地资源，因此无法访问远程接口。纯本地页面不受影响。

**支持哪些 Android 版本？**
Android 8.0（API 26）及以上。
