# Wamda Link · ومضة لينك

Wireless iPhone projection receiver for the **Geely Coolray L (Flyme Auto, head unit IHU624G)**.
You install it on the car's screen, not on the phone. It is based on [DiPlay](https://github.com/shihabal3amri/DiPlay) 0.2.22 and [xcertplay](https://github.com/shilapi/xcertplay), and licensed GPL-3.0.

**Download:** https://wamdalink1.netlify.app

## What's different from DiPlay
Its defaults were chosen from measurements in the car ([docs/wamda/baseline.md](docs/wamda/baseline.md)):

| Setting | DiPlay default | Wamda default | Why |
|---|---|---|---|
| Wireless mode | Car hotspot | Wi-Fi Direct | Fewer long stalls on the Coolray |
| Wi-Fi Direct channel | Auto | Auto | Beat 5 GHz, ch 1 and ch 11 |
| Smooth video | Off | On | Hides Wi-Fi frame bursts |
| Direct video output | Off | On | One refresh less delay |
| Frame rate | 60 | 60 | The MTK decoder does 1080p in ~11 ms |

App ID `com.wamda.link`, so it installs alongside DiPlay. Plan: [docs/wamda/plan.md](docs/wamda/plan.md). Research: [docs/wamda/research.md](docs/wamda/research.md).

## Build
Requirements: JDK 25, Android SDK Platform 37, Build-Tools 36.0.0 and NDK 28.2.13676358 (see [docs/BUILD.md](docs/BUILD.md)).

```sh
# runtime identity: assets/offline-mfi/{identity.pk8,certificate.p7b} from the DiPlay 0.2.22 APK, kept OUTSIDE git
export DIPLAY_AUTH_ASSETS_DIR=/path/to/runtime-assets
export ANDROID_KEYSTORE_PATH=/path/to/wamda-release.jks ANDROID_KEYSTORE_PASSWORD=... ANDROID_KEY_ALIAS=wamda ANDROID_KEY_PASSWORD=...
./gradlew :mobile:assembleRelease   # -> mobile/build/outputs/apk/release/mobile-release.apk
```

The landing page is in `web/` and deploys to Netlify (`netlify.toml`).

## Notice
This is an independent project, not certified or endorsed by Apple, Geely, ECARX or Meizu. The released APK contains an experimental accessory identity recovered from public firmware, which DiPlay also ships. This repository contains no identity or signing keys. CarPlay is a trademark of Apple Inc.
Credits and licences: [docs/THIRD_PARTY_NOTICES.md](docs/THIRD_PARTY_NOTICES.md), [LICENSE](LICENSE) (GPL-3.0). The UI is adapted from DiAuto (AGPL-3.0).
