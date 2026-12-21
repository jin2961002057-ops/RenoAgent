# RenoAgent v0.1
面向 OPPO Reno14 / ColorOS 16.0.1 的 Android Kotlin 项目。

## 当前功能
- 独立 APP 启动。
- 用户配置兼容 OpenAI Chat Completions 的 HTTPS API。
- 将用户输入任务交给云端模型，显示任务计划。
- 提供无障碍设置入口。
- 声明 Android ASSIST intent（不保证小布会调用第三方应用）。

## 当前不具备
尚不能读取当前屏幕并上传分析、自动点击/滑动/输入、接管小布、查找微信联系人或发送微信消息。后续版本需逐项开发和实机测试。

## 用 GitHub Actions 编译 APK（无需 Android Studio）
1. 登录 GitHub，新建空仓库，例如 RenoAgent。
2. 将压缩包内所有文件上传到仓库根目录，务必包含隐藏目录 `.github`。
3. 打开仓库 Actions 页面。
4. 选择 `Build RenoAgent APK`，点击 `Run workflow`。
5. 等待运行成功，进入该次运行详情。
6. 在 Artifacts 下载 `RenoAgent-debug-apk`。
7. 解压后得到 `app-debug.apk`，传到手机安装。

提交到 main 分支也会自动触发构建。

## 构建环境
JDK 17、Gradle 8.11.1、AGP 8.9.2、Kotlin 2.1.10、compileSdk 35。

## 安全
API Key 当前以应用私有 SharedPreferences 保存，未使用 Android Keystore 加密。不要提交密钥到 GitHub，也不要使用高权限长期主密钥。正式版本应使用 Keystore 或自有服务端短期令牌。无障碍权限敏感，需由用户自行启用。Android 普通应用无法获得系统最高权限，也不能绕过锁屏、验证码或支付确认。
