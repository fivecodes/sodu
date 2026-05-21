# 数独游戏

一个简洁大方的 Android 数独应用。支持三档难度、数字剩余计数、错误提示、胜利动画，以及通过横向划动棋盘开启新一局。

## 使用场景

这款应用主要面向小朋友的数字娱乐和逻辑练习场景。它不包含任何弹窗广告，也不需要连接网络，打开后即可专注地玩数独、认识数字、训练观察力和推理能力，是一款轻量、安静、纯粹的数字小游戏。

## 截图

| 一般模式 | 困难模式 | 划动换题 |
| --- | --- | --- |
| <img src="docs/screenshots/home.png" width="240" alt="一般模式截图" /> | <img src="docs/screenshots/difficulty-hard.png" width="240" alt="困难模式截图" /> | <img src="docs/screenshots/swipe-new-game.png" width="240" alt="划动换题截图" /> |

## 功能

- 生成唯一解数独题目
- 支持简单、一般、困难三档难度
- 通过难度滑块即时切换题目难度
- 左右划动棋盘开启新游戏
- 数字键显示每个数字剩余可填数量
- 自动校验输入，错误数字会有提示动画
- 完成后显示胜利提示和棋盘动画
- 使用自适应应用图标，适配 Android 启动器

## 下载 APK

可以从 GitHub Release 下载最新 Debug APK：

[SudokuGame-v1.0.0-debug.apk](https://github.com/fivecodes/sodu/releases/download/v1.0.0/SudokuGame-v1.0.0-debug.apk)

## 构建

项目使用 Gradle Wrapper 构建，推荐 JDK 17。

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat assembleDebug --no-problems-report
```

构建产物位于：

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 运行到设备或模拟器

先确保 Android 设备或模拟器已连接：

```powershell
adb devices
```

然后安装并启动：

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -W -n com.openclaw.sudoku/com.openclaw.sudoku.MainActivity
```

也可以参考 [RUN_ANDROID.md](RUN_ANDROID.md)。

## 技术栈

- Java
- Android AppCompat
- Material Components
- Gradle Android Plugin
- ViewBinding

## 项目结构

```text
app/src/main/java/com/openclaw/sudoku/
  MainActivity.java   # UI、交互、动画
  SudokuGame.java     # 数独生成、校验、求解逻辑

app/src/main/res/
  layout/             # 页面布局
  drawable/           # 背景、图标前景、按钮样式
  mipmap*/            # 应用图标
  values/             # 颜色、尺寸、文案、主题

docs/screenshots/     # README 使用的应用截图
```

## 仓库

GitHub: [fivecodes/sodu](https://github.com/fivecodes/sodu)
