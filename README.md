# RenoAgent v0.2
面向 OPPO Reno14 / ColorOS 16.0.1 的精简 Android Kotlin 项目。

## 本版本做什么
- 在 Android 分享列表中注册为图片/文字接收目标。
- 接收小布分享的问答图片（`image/*`）。
- 使用 Google ML Kit 中文文字识别，在手机本地 OCR，不调用云端大模型、不需要 API Key。
- 尝试从 OCR 文字中提取明确的 A-F 选项答案，并同时显示完整识别文字，供用户核对。

## 本版本暂不做什么
- 不直接调用小布内部模型；小布仍负责识题和给出答案。
- 不配置 API Key、不发起云端模型请求；旧版 `CloudBrain.kt` 仅为兼容仓库文件而保留，当前界面不会调用它，Manifest 也不声明 INTERNET 权限。
- 不会自动点击、自动填写或自动提交答案。无障碍执行需要单独开发和实机测试，并且只能用于允许自动化/AI 辅助的界面。
- 不会获取厂商级或系统最高权限，也不绕过锁屏、验证码、支付确认或应用自身的访问限制。

## 使用方式
1. 从小布的问答回答页点击分享。
2. 在分享目标中选择 RenoAgent。
3. RenoAgent 接收图片并在本机进行中文 OCR。
4. 核对“候选选项”和完整识别文字。

如果分享列表暂时没有 RenoAgent，请先确认安装的是 v0.2.0，而不是旧版 v0.1.0。

## 用 GitHub Actions 编译 APK（无需 Android Studio）
1. 将本项目所有文件上传到 GitHub 仓库根目录，覆盖旧版本同名文件；务必包含 `.github` 目录。
2. 打开仓库 Actions 页面。
3. 选择 `Build RenoAgent APK`，点击 `Run workflow`。
4. 等待成功后进入运行详情，在 Artifacts 下载 `RenoAgent-debug-apk`。
5. 解压后得到 `app-debug.apk`，传到手机安装。

提交到 main 分支也会自动触发构建。

## 构建环境
JDK 17、Gradle 8.11.1、AGP 8.9.2、Kotlin 2.1.10、compileSdk 35。
中文 OCR 使用捆绑模型 `com.google.mlkit:text-recognition-chinese:16.0.1`，模型随 APK 安装，无需调用云端识别服务。
