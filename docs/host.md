# Receiver Host 骨架（v0.1.0）

本目录是电视端接收宿主的**可编译最小骨架**。它证明三件事，其余一概不做：

1. 插件契约（`spi/`）能被宿主发现、校验、实例化并调用；
2. bundle 能被加载与校验，然后**经由 `Engine` 接口**交给运行时；
3. 以上全部不依赖任何闭源产物、不依赖上游引擎，clone 下来就能编译。

## 为什么宿主不依赖 QuickTVUI

`com.quicktvui:runtime:0.2.0` 在 Maven Central 不存在（`com/quicktvui` 索引为空），上游只在 JitPack 上有按 tag 构建的产物。如果宿主硬写这个坐标，任何人 clone 都编不过——那就不叫开源骨架了。

所以引擎被挡在 `host/.../engine/Engine.java` 这个接口后面：

```java
public interface Engine {
    String name();
    void mount(BundleManifest manifest, BundleSource source) throws IOException;
    void start(String bundleId) throws IOException;
    void destroy();
}
```

v0.1.0 提供 `NoopEngine`（只记录调用轨迹，不渲染），用于在没有引擎的情况下跑通启动链路、验证错误路径。接真引擎时新增 `host-engine-quicktvui` 模块实现这个接口，`host/` 一行不用改。

## 目录

```
spi/src/main/java/tv/xytp/spi/
├── XyPlugin.java         @XyPlugin 注解（id / kind / minSpi）
├── PluginKind.java       MODULE（无界面能力）· COMPONENT（引擎渲染的视觉元素）
├── XyModule.java         invoke(action, params) -> XyResult
├── XyComponent.java      name()
├── XyResult.java         ok / error + data
├── PluginInfo.java       已注册插件的只读描述
├── PluginRegistry.java   校验 + 注册 + 实例化；坏插件进 rejected()，不影响启动
└── Spi.java              VERSION = 1

host/src/main/java/tv/xytp/receiver/
├── ReceiverActivity.java 电视端壳：启动、诊断输出
├── PluginScanner.java    读 assets/plugins.txt -> Class.forName -> register
├── plugins/EchoModule.java 示例插件，验证调用链
├── bundle/               BundleSource / AssetBundleSource / BundleManifest / BundleLoader
└── engine/               Engine / NoopEngine
```

## 编译与运行

```bash
# 需要 JDK 17~21 与 Android SDK（platform 34 + build-tools 34.0.0）
./gradlew :spi:selfCheck      # 契约自检，14 条规则，纯 JVM 无需设备
./gradlew :host:assembleDebug
adb install -r host/build/outputs/apk/debug/host-debug.apk
adb shell am start -n tv.xytp.receiver/.ReceiverActivity
```

启动后屏幕上就是一份诊断报告：设备与 API、插件注册结果（含被拒原因）、bundle 校验结果、引擎调用轨迹、一次 `echo.ping` 调用。**没有安装真实引擎时，这份报告就是"骨架跑通"的证据。**

## 几个刻意的选择

- **不用 AndroidX**：`minSdk` 定在 19，产品口径是 Android 4.4.2 起的电视与车机；AndroidX 早已不支持这个下限，引入只会抬高 APK 体积并挡住老盒子。壳用原生 `Activity` + `TextView` 足够。
- **发现机制写在宿主、不在契约里**：v0.1.0 用 `assets/plugins.txt` 手工列类名，v0.2.0 换成 dex / 独立 APK 扫描时，`PluginRegistry` 与 SPI 都不用动。
- **校验失败不抛异常**：`PluginRegistry.register` 收集拒绝原因，`assets/plugins.txt` 里故意留了一个不存在的类名，用来证明单个坏条目不会拖垮启动。
- **bundle 校验在宿主侧**：`BundleLoader` 检查 `manifest.json` 必填字段与入口文件是否存在，避免把畸形包丢给引擎变成崩溃。

## 尚未做（明确不在 v0.1.0）

- 真实引擎适配（等 SPI 契约冻结后再定）
- 投屏协议实现（**永不在本仓**）
- 扫码配对、鉴权、设备注册（闭源侧）
- 跨网中继、小柚盘、酒店管理后台（闭源侧）
