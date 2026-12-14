# Xiaoyou Cast · xycast

### Free cross-network casting

[简体中文](README.md) · **English**

`Apache-2.0` · `Placeholder repo · v0.1.0 unreleased` · `Android TV / head unit` · `Part of huan-tv`

Xiaoyou Cast ([xytp.tv](https://xytp.tv)) is a free, ad-free casting tool. It casts and mirrors from multiple devices, transfers files across networks, opens PPT and PDF on the big screen, casts web pages, and plays share links from Baidu Netdisk and other mainstream cloud drives directly.

This repository is the **open-source receiver host for its TV client** — the host and the plugin contract are open; the casting protocol stack and cloud services stay closed.

> **This repository is the receiver host skeleton and SPI contract only — it contains no casting protocol implementation.**
> The build output verifies plugin and engine wiring and is not a usable casting app:
> `host-release-unsigned.apk` is ~16 KB (unsigned, not installable) and `host-debug.apk` is ~20 KB (installable; its screen is one diagnostics page).

Scope rules: [docs/scope.md](docs/scope.md)

---

## What it does

| Capability | Detail |
| --- | --- |
| Protocols | DLNA, Apple AirPlay, Huawei Cast+, Miracast and low-latency screen mirroring |
| Senders | Android, iOS, macOS, Windows, HarmonyOS |
| Cross-network push | A casting code establishes the link, so a phone on any network can push files to the screen |
| Big-screen office | Push Office and PDF files and open them on the TV |
| Web casting | Send a URL to a TV or head unit; the phone becomes a remote trackpad |
| TV mini programs | A built-in TV mini-program engine opens Maoyan Movie, Tencent News, Autohome, Living-room Fitness and more — no install needed |
| Netdisk playback | Launches the Baidu, Aliyun, UC, Quark and Tianyi netdisk TV mini programs |
| Cast remote control | Douyin, Kuaishou, Hongguo Drama, Qishui Music |

Every extension works across networks. Receiver requirements: Android 4.4.2 or later, 512 MB RAM or more. It coexists with whatever the head unit already runs (LeBo, CarPlay, HiCar) — the user chooses.

## Hotel Edition

Built for guest rooms, turning "casting to the wrong room" from an ops problem into a topology fact:

1. **Only paired phones are accepted** — casts are accepted solely from QR-paired phones, ruling out cross-room casting at the link layer.
2. **Cleared on power-off** — cache and history are wiped on every shutdown, so nothing about the previous guest remains.
3. **Trimmable and customisable** — features are trimmed to the owner's needs, and the UI can be rebuilt to a supplied design.

## Underlying engine: QuickTVUI

> QuickTVUI is the underlying quick-app engine for well-known apps such as Quark Netdisk TV, Autohome and Maoyan Movie TV, and already serves a large base of smart TV users.

TV mini programs, web casting and every TV-side page run on the same quick-app runtime:

```
quicktvui        Vue integration layer for TV apps
    ↓ runs on
quicktvui-sdk    Android Runtime SDK (TV waterfall UI, animation, audio/video, downloads)
    ↓ depends on
hippy-tv         Native runtime, tuned for TV devices on top of Hippy 2.8.2
```

- Upstream repositories: [quicktvui](https://github.com/quicktvui/quicktvui) · [quicktvui-sdk](https://github.com/quicktvui/quicktvui-sdk) · [hippy-tv](https://github.com/quicktvui/hippy-tv)
- All **Apache License 2.0**. This project follows those terms: original copyright, `LICENSE` and `NOTICE` are retained, and modifications are marked.
- Apache-2.0 **grants no trademark rights**. Use of upstream names and logos is covered in [TRADEMARK.md](TRADEMARK.md).

## What lives here, what does not

| In this repo (Apache-2.0) | Not in this repo (closed) |
| --- | --- |
| Receiver Host: TV shell, lifecycle, plugin hosting | Protocol implementations for DLNA / AirPlay / Cast+ / Miracast / mirroring |
| Plugin SPI interfaces and annotations | QR pairing code generation and the auth backend |
| Bundle loader and sample mini programs | Xiaoyou Drive, cross-network relay, AI title search, hotel admin console |
| Integration docs and the pairing protocol spec | Any keys, certificates or app credentials |

Decision rules: [docs/scope.md](docs/scope.md).

## Repository layout

```
xycast/
├── index.html       Product page (Chinese / Japanese / English)
├── assets/          Images used by the product page
├── README.md        Simplified Chinese README
├── README.en.md     English README (this file)
├── spi/             Plugin SPI contract, plain Java, no Android dependency + JVM self-check
├── host/            TV receiver host skeleton, builds to an installable APK
├── docs/scope.md    Open-source scope rules
├── docs/host.md     Host skeleton notes, and why it does not link the engine
├── gradle/wrapper   Gradle 8.9 wrapper
├── settings.gradle · build.gradle · gradle.properties
├── LICENSE          Apache License 2.0
├── NOTICE           Upstream and third-party notices
├── TRADEMARK.md     Trademark and brand usage
└── CONTRIBUTING.md  Contribution guide
```

## Build

```bash
# JDK 17–21 required; the first build pulls Gradle 8.9 and AGP 8.6.1
./gradlew :spi:selfCheck :host:assembleDebug
adb install -r host/build/outputs/apk/debug/host-debug.apk
adb shell am start -n tv.xytp.receiver/.ReceiverActivity
```

Point `local.properties` at your Android SDK (`sdk.dir=…`); the file is git-ignored and never committed.

**No device needed to verify the contract**: `:spi:selfCheck` runs 14 registration rules on a plain JVM (duplicate id, missing annotation, kind mismatch, minSpi too high, missing no-arg constructor and more). Break any of them and the build fails.

The v0.1.0 host links no engine artifact: `Engine` lives in `host/` and `NoopEngine` exercises the `mount → start` chain and prints its trace. Plugging in QuickTVUI means adding a module that implements `Engine`; `host/` does not change — see [docs/host.md](docs/host.md).

## Roadmap

- [x] Repository created with the open-source scope stated
- [ ] Ownership audit: classify existing modules as open candidate / closed / never open
- [x] Receiver Host skeleton that compiles and runs (v0.1.0)
- [ ] SPI contract frozen, with a semantic-versioning promise (v0.1.0, pending validation by a real plugin)
- [ ] Sample bundle loads end to end (v0.1.0, validation passes; script execution waits for an engine)
- [ ] QR pairing protocol spec published (v0.2.0)
- [ ] Move from private to public

## Licence and contribution

- Code: [Apache License 2.0](LICENSE). Commercial closed-source integration is allowed; keep `LICENSE` and `NOTICE` and mark your changes.
- Trademarks: "小柚投屏", "xycast" and "xytp" belong to `huan-tv`. The licence does not cover them; see [TRADEMARK.md](TRADEMARK.md).
- Contribution: a CLA is required; **no external PRs are merged before the CLA is published**. Protocol-implementation PRs and GPL / AGPL dependencies are not accepted; see [CONTRIBUTING.md](CONTRIBUTING.md).

---

Product site: <https://xytp.tv> · Contact: the `huan-tv` organisation
