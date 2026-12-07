# Hyper锁定帧率上限

小米 HyperOS 的独立 LSPosed 模块。它阻止「电量与性能」通过一条自动刷新率策略改写系统选定的刷新率上限。**不会把屏幕固定在某个 Hz，也不会解锁游戏帧率。**

**版本 1.0.0** · 需要支持 **Modern Xposed API 102** 的框架

## 下载与安装

1. 从 [v1.0.0 发布页](https://github.com/SixCrowd8247081/HyperFpsLock/releases/tag/v1.0.0) 下载正式签名 APK。同页提供 SHA-256 校验文件。
2. 在 LSPosed 中启用模块，作用域只选 **电量与性能**（`com.miui.powerkeeper`），不用勾选系统框架。如果其他模块已启用同类功能，请先关闭那一项。
3. 重启手机，在 LSPosed 日志中搜索 `HyperFpsLock`。`Hook installed` 表示挂钩成功；`Skipped` 表示未挂钩。禁用模块后重启即可恢复。

如果手机上已有同版号的包，以本页提供的 APK 和校验文件为准。安装时若提示签名冲突或版本降级，先卸载旧包。

## 原理与兼容性

- 只跳过 PowerKeeper 的三参数 `setScreenEffect` 方法，不拦截两参数重载，也不修改系统设置。其他刷新率调节路径仍可生效。
- 仅在小米 14 的 HyperOS 4.0.33.0（Android 17）移植包上测试，其他机型请自行测试。
- 只安装一个 Hook，没有后台服务、轮询或逐帧处理。如果屏幕因此更长时间维持高刷新率，耗电仍可能增加。

## 从源码构建

使用 JDK 21、Android SDK Platform 36 和 Build-Tools 36.1.0，并设置 `ANDROID_HOME`。

- Windows PowerShell：`.\gradlew.bat :app:assembleRelease`
- Linux/macOS：`./gradlew :app:assembleRelease`

构建得到的是未签名 APK；自行安装前需用 `zipalign` 对齐，再用 `apksigner` 签名。

## 参考与许可证

策略入口参考 [HyperCeiler 的 LockMaxFps](https://github.com/ReChronoRain/HyperCeiler/blob/66fd3f3d12c9082f8b5f4dd70b64ba56b14b94a8/library/libhook/src/main/java/com/sevtinge/hyperceiler/libhook/rules/powerkeeper/LockMaxFps.kt)。本模块用 Java 和 Modern Xposed API 102 独立实现，不依赖或打包 HyperCeiler，也不是其官方发布。

本项目按 [GNU Affero General Public License v3](LICENSE) 发布。
