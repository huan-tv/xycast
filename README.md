# xycast · 小柚投屏

> **当前状态：占位仓（placeholder）**。本仓仅包含项目定位、开源边界与许可证，尚未提交任何代码。

小柚投屏（xytp.tv）的开放接收端工程，隶属 `huan-tv` 组织。

目标是让 TV 厂、车机厂与酒店集成商**不必签署 NDA 即可对接**：把接收端宿主、插件契约、扫码配对规范做成公开工程；投屏协议实现与云端服务保持闭源。

## 范围

| 在本仓（开源） | 不在本仓（闭源） |
| --- | --- |
| Receiver Host：TV 端壳、生命周期、插件托管 | DLNA DMR / AirPlay / Cast+ / Miracast / 极速镜像的协议实现 |
| 插件 SPI 接口包（接口定义与注解，无实现） | 扫码配对的码生成算法与鉴权服务端 |
| Bundle 加载器与示例小程序 | 小柚盘、跨网中继、AI 搜片、酒店管理后台 |
| 集成文档与配对协议规范 | 任何密钥、证书、AppKey |

判定规则见 [docs/scope.md](docs/scope.md)。

## 规划中的结构

```
xycast/
├── host/          # Receiver Host（TV 端壳与生命周期）
├── spi/           # 插件接口定义与注解（无实现）
├── samples/       # 示例 bundle
├── docs/          # 集成文档、配对协议规范
├── LICENSE
└── NOTICE
```

## 状态

- [ ] 建仓
- [ ] Receiver Host 骨架
- [ ] 插件 SPI 接口包
- [ ] 示例 bundle
- [ ] v0.1.0

## 上游与合规

接收端运行时拟基于 [quicktvui](https://github.com/quicktvui/quicktvui) 三层（`quicktvui` / `quicktvui-sdk` / `hippy-tv`），三者均为 Apache-2.0。本仓若引用其代码或产物，将保留原 `LICENSE` 与 `NOTICE`，并在 `NOTICE` 中标注修改内容。

## 许可证

[Apache License 2.0](LICENSE)。商标与品牌使用另见 [TRADEMARK.md](TRADEMARK.md) —— Apache-2.0 不授予商标权。

---

小柚投屏官网：<https://xytp.tv>
