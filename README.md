# AlgoLearn (算法学习)

AlgoLearn 是一款专为算法学习设计的混合式 (Hybrid) Android 应用程序。它通过原生 Android 壳程序加载 Web 算法学习资源，为用户提供沉浸式的学习体验。

## 项目简介

该项目采用了 Hybrid 开发模式，底层基于 Android 系统，核心内容由 Web 容器（WebView）承载，能够快速迭代并复用 [labuladong 的算法笔记](https://labuladong.online/) 优质资源。
安装包大小**不到2M**

| 原手机浏览器效果            | app效果                   |
|---------------------|-------------------------|
| ![img.png](img.png) | ![img_1.png](img_1.png) |


## 功能特性

*   **混合架构**：原生 Android 开发确保了良好的系统交互能力，Web 资源确保了内容的丰富与动态更新。
*   **Material Design 3**：应用 UI 遵循 Material Design 3 设计规范，提供现代且一致的用户界面。
*   **深色模式支持**：适配系统深色/浅色模式，保护视力（取决于 Web 内容支持）。
*   **离线基础页**：内置 `index.html` 作为加载过渡，提升用户体验。

## 技术栈

*   **Android**: Kotlin, Android SDK 34
*   **UI 框架**: Material Design 3 (M3)
*   **Web 技术**: HTML5, JavaScript (用于 WebView 内容加载与交互)
*   **构建系统**: Gradle 8.2+

## 开发环境要求

*   Android Studio Iguana 或更高版本
*   JDK 17
*   Android SDK 34 (API Level 34)

## 快速开始

### 1. 克隆项目
```bash
git clone <repository-url>
cd algorithm
```

### 2. 构建项目
在项目根目录下，使用 Gradle Wrapper 构建调试版本：
```bash
./gradlew assembleDebug
```

### 3. 安装与运行
生成的 APK 位于：`app/build/outputs/apk/debug/app-debug.apk`。
您可以使用以下命令安装到连接的设备：
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 项目结构

*   `/app/src/main/java`: 原生 Kotlin 代码，负责 WebView 容器的初始化与配置。
*   `/app/src/main/assets/www`: 存放 Web 资源文件，包括 `index.html`。
*   `/app/src/main/res`: 原生资源文件（图标、布局、样式等）。
*   `build.gradle`: 项目构建配置文件。

## 许可证

本项目遵循 MIT 许可证。详见 `LICENSE` 文件。

---
*Powered by labuladong & AlgoLearn Team*
