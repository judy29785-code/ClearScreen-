# ClearScreen

ClearScreen 是一个 Android 广告辅助拦截工具原型，使用 Kotlin、Jetpack Compose 与 Android AccessibilityService。

## 当前状态

项目工程正在恢复与完善中。APK 尚未构建或真机验证。后续将通过 GitHub Actions 构建 Debug APK。

## 功能设计

- 概览、应用管理、记录、统计、设置五个页面
- 按应用启用或关闭保护
- 仅在可访问页面内容存在广告语境时，尝试点击明确的“跳过广告”或“关闭广告”控件
- 本地保存事件记录

## 限制

Android 无障碍服务不能保证识别图片广告、自绘界面、游戏画面或不可访问的 WebView，也不能拦截所有应用内跳转。用户必须在系统设置中主动启用服务。当前代码尚未完成构建验证。
