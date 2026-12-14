# 小柚投屏 · xycast

### 免费跨网投屏神器

**简体中文** · [English](README.en.md)

`Apache-2.0` · `占位仓 · v0.1.0 未发布` · `Android TV / 车机` · `隶属于 huan-tv`

小柚投屏（[xytp.tv](https://xytp.tv)）是一款免费无广告的投屏工具：支持多终端投屏与屏幕镜像、跨网传文件、在大屏上浏览 PPT 与 PDF、投网页，也能直接播放百度网盘等主流网盘的分享链接。

本仓是它的**电视端接收宿主开源工程**——开源宿主与插件契约，闭源投屏协议栈与云端服务。

> **本仓是接收端宿主骨架与 SPI 契约，不包含任何投屏协议实现。**
> 编译产物仅用于验证插件与引擎的接线，不能作为投屏应用使用：
> `host-release-unsigned.apk` 约 16 KB（未签名，不可直装），`host-debug.apk` 约 20 KB（可直装，屏上只有一页诊断信息）。

开源边界见 [docs/scope.md](docs/scope.md)

---

## 能做什么

| 能力 | 说明 |
| --- | --- |
| 协议支持 | DLNA、苹果 AirPlay、华为 Cast+、Miracast 与低延迟屏幕镜像 |
| 多端发送 | Android、iOS、macOS、Windows、鸿蒙 |
| 跨网推送 | 用投屏码建立连接，手机不必连入同一 Wi-Fi 即可把文件推到大屏 |
| 大屏办公 | 推送 Office 与 PDF 文件，在电视上直接打开 |
| 网页投屏 | 网页链接投到电视 / 车机，手机变成遥控鼠标 |
| 电视小程序 | 内置电视小程序引擎，免安装打开猫眼电影、腾讯新闻、汽车之家、客厅健身等小程序 |
| 网盘播放 | 拉起百度网盘、阿里网盘、UC网盘、夸克网盘、天翼网盘的电视小程序播放 |
| 投屏反控 | 支持抖音、快手、红果短剧、汽水音乐 |

扩展能力均可跨网使用。接收端要求 Android 4.4.2 及以上、内存 512 MB 及以上；与车机上原有车载功能（乐播 / CarPlay / HiCar）不冲突，由用户自主选择。

## 酒店版

面向客房场景，把「投屏串房」从运维问题变成拓扑事实：

1. **只接收配对过的手机** —— 仅接收码扫配对后的投屏，从链路上杜绝串房。
2. **关机即清** —— 每次关机自动清理缓存记录，上一位客人的隐私不留存。
3. **可裁剪、可定制** —— 功能按业主需求裁剪，界面支持按设计图定制。

## 底层引擎：QuickTVUI

> QuickTVUI 是夸克网盘TV版、汽车之家、猫眼电影TV版等知名应用的底层快应用引擎，已服务海量智能电视用户。

电视小程序、网页投屏与各类电视端页面，都运行在同一个快应用运行时之上：

```
quicktvui        上层 Vue 集成开发库
    ↓ 运行于
quicktvui-sdk    Android Runtime SDK（TV 瀑布流 UI、动画、音视频、下载）
    ↓ 依赖
hippy-tv         Native 层运行库，基于 Hippy 2.8.2 针对电视设备优化
```

- 上游仓库：[quicktvui](https://github.com/quicktvui/quicktvui) · [quicktvui-sdk](https://github.com/quicktvui/quicktvui-sdk) · [hippy-tv](https://github.com/quicktvui/hippy-tv)
- 均采用 **Apache License 2.0**。本项目引用遵循其许可：保留原始版权、`LICENSE` 与 `NOTICE`，修改处一并标注。
- Apache-2.0 **不授予商标权**，上游名称与标识的使用另见 [TRADEMARK.md](TRADEMARK.md)。

## 本仓放什么，不放什么

| 在本仓（Apache-2.0） | 不在本仓（闭源） |
| --- | --- |
| Receiver Host：电视端壳、生命周期、插件托管 | DLNA / AirPlay / Cast+ / Miracast / 镜像的协议实现 |
| 插件 SPI 接口与注解定义 | 扫码配对的码生成算法与鉴权服务端 |
| Bundle 加载器与示例小程序 | 小柚盘、跨网中继、AI 搜片、酒店管理后台 |
| 集成文档与扫码配对协议规范 | 任何密钥、证书与应用凭据 |

判定规则见 [docs/scope.md](docs/scope.md)。

## 仓库结构

```
xycast/
├── index.html        产品首页（中文 / 日本語 / English 三语可切换）
├── assets/           首页配图
├── README.md         简体中文说明（本文件）
├── README.en.md      English README
├── spi/              插件 SPI 契约，纯 Java 无 Android 依赖 + JVM 自检
├── host/             电视端宿主骨架，产出可安装的 APK
├── docs/scope.md     开源边界判定规则
├── docs/host.md      宿主骨架说明、为什么不依赖引擎
├── gradle/wrapper    Gradle 8.9 wrapper
├── settings.gradle · build.gradle · gradle.properties
├── LICENSE           Apache License 2.0
├── NOTICE            上游与第三方声明
├── TRADEMARK.md      商标与品牌使用
└── CONTRIBUTING.md   贡献指南
```

## 构建

```bash
# 需要 JDK 17–21；首次构建会自动拉取 Gradle 8.9 与 AGP 8.6.1
./gradlew :spi:selfCheck :host:assembleDebug
adb install -r host/build/outputs/apk/debug/host-debug.apk
adb shell am start -n tv.xytp.receiver/.ReceiverActivity
```

`local.properties` 指向本机 Android SDK（`sdk.dir=…`，已在 `.gitignore` 中，不会进仓）。

**不上设备也能验证**：`:spi:selfCheck` 在普通 JVM 上跑 14 条注册规则（重复 id、缺注解、kind 不符、minSpi 过高、无无参构造等），任何一条被破坏都会让构建失败。

v0.1.0 的宿主不依赖任何引擎产物：`Engine` 接口在 `host/`，`NoopEngine` 把 `mount → start` 链路跑通并打印轨迹。接 QuickTVUI 时新增一个模块实现 `Engine`，`host/` 无需改动——原因见 [docs/host.md](docs/host.md)。

## 路线图

- [x] 建仓与开源边界声明
- [ ] 归属审计：现有模块标为开源候选 / 闭源 / 永不开源
- [x] Receiver Host 骨架，可编译运行（v0.1.0）
- [ ] SPI 契约冻结，给出语义化版本承诺（v0.1.0，待真实插件验证后定稿）
- [ ] 示例 bundle 跑通加载链路（v0.1.0，目前校验通过，脚本执行待接引擎）
- [ ] 扫码配对协议规范公开（v0.2.0）
- [ ] 由私有转公开（v0.1.0 之后）

## 许可证与贡献

- 代码：[Apache License 2.0](LICENSE)。可用于商业闭源集成，需保留 `LICENSE` 与 `NOTICE` 并标注修改。
- 商标：「小柚投屏」「xycast」「xytp」归 `huan-tv` 所有，许可不随代码授予，详见 [TRADEMARK.md](TRADEMARK.md)。
- 贡献：需签署 CLA；**CLA 发布前不合并外部 PR**。协议实现类 PR 与 GPL / AGPL 依赖一律不接受，详见 [CONTRIBUTING.md](CONTRIBUTING.md)。

---

产品官网：<https://xytp.tv> · 联系：<houguangmin@huan.tv>
