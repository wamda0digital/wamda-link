# Wamda Link: Phase 0 research

Date: 2026-12-18. Source examined: DiPlay `main` at commit `bf1238ee` (v0.2.22 plus 385 commits), and xcertplay 1.4.2 (`1298fb3`).

## 1. Headline finding

**DiPlay already contains most of the Phase 2 rewrite the brief asks for, but most of it is switched off by default.**
The brief assumes DiPlay copies frames on the CPU and draws through a slow path. The current code does not. It decodes in hardware straight to a `Surface`, it can use a `SurfaceView`, it sets `KEY_LOW_LATENCY` and Qualcomm/MediaTek vendor low-latency keys, and its frame rate and resolution are configurable. The defaults, however, are tuned for fast BYD head units (60 fps, `TextureView`, no pacing). On a weaker SoC those defaults are the most likely cause of the lag.

So the plan changes:

1. First measure DiPlay with its existing settings tuned for a weak SoC. This needs no new code and no build.
2. Only then change code, and only where the measurements show a real bottleneck that settings cannot fix.

This follows the brief's own rule: measure, don't guess.

## 2. Repositories and licences

| Repo | Licence | Role |
|---|---|---|
| [shihabal3amri/DiPlay](https://github.com/shihabal3amri/DiPlay) | GPL-3.0. Its home/settings UI is adapted from DiAuto, which is AGPL-3.0 | The fork base. Package `com.shihab.diplay` |
| [shilapi/xcertplay](https://github.com/shilapi/xcertplay) | GPL-3.0 | DiPlay's upstream. DiPlay is a superset, with the same `com.shilapi.xcertplay` packages |

What this means for us:
- Wamda Link must stay GPL-3.0 (and AGPL-3.0 for any DiAuto-derived UI). Keep the notices in `docs/THIRD_PARTY_NOTICES.md` and `docs/licenses/`.
- If we ever share the APK, the full source must go with it.
- We work from DiPlay only, because it already includes xcertplay. xcertplay is reference material.

**Identity (legal flag, as in the brief):** the source code does **not** contain the CarPlay accessory identity (`offline-mfi/identity.pk8` and `certificate.p7b`). A source build cannot connect to an iPhone until those two files are supplied at build time through `DIPLAY_AUTH_ASSETS_DIR`. They ship inside the public DiPlay release APK. For personal use on your own car, we take them from the official 0.2.22 APK. Do not distribute an APK that contains them.

## 3. How the CarPlay receiver works (DiPlay/xcertplay)

- **Transport:** wired USB (iAP2 over USB, then the CarPlay/AirPlay session over USB networking), or wireless. Wireless uses Bluetooth plus iAP2 to hand over Wi-Fi credentials. The Wi-Fi link can be Wi-Fi Direct, the car's own hotspot, or an existing Wi-Fi network (`transport/Iap2WirelessControlClient.kt`).
- **Session:** an AirPlay-style server on port 7000 (`airplay/AirPlaySession.kt`). It authenticates locally with the bundled identity.
- **Display advertisement:** `/info` sends one `AirPlayDisplayConfig` per screen: width and height in pixels, physical size in mm, fps, view and safe areas, and features (`airplay/AirPlayConfig.kt`, `AirPlayInfoPlist.kt`). The iPhone encodes at exactly the size and frame rate that the receiver advertises.
- **Video:** H.264 by default, with HEVC optional. Frames arrive length-prefixed, are converted to Annex-B, and go to a `MediaCodec` decoder (`media/AndroidMediaSink.kt`, `MediaCodecSupport.kt`).
- **Audio:** separate streams for main/buffered music, alerts and calls. PCM, AAC or Opus, each on its own `AudioTrack` and thread (`carplay-audio`). Buffered audio over TCP absorbs Wi-Fi gaps.
- **Touch:** Android `MotionEvent`s go to `CarPlayTouchMapper`, then to HID touch reports over the event socket (`AirPlaySession.sendTouch`, with `TCP_NODELAY` on). A `TouchLatencyProbe` already exists.

## 4. Where resolution and fps are decided (the video path)

`common/.../CarPlayHostActivity.kt`, `createAirPlayConfig()` (around line 5017):

1. **Base size = the size of DiPlay's window surface**, rounded to even numbers. This is the panel's native size when the app runs full screen. It is not hard-capped.
2. Multiplied by the **Resolution %** setting (30–160 %, default 100 %).
3. Changed by the **icon/text size** setting (`CarPlayUiScale`). A smaller UI means a *larger* canvas, which is then scaled down on screen. That costs extra decode work for nothing on a weak SoC.
4. If **screen rotation** is on, the canvas becomes a square (1920² by default). On a landscape screen that wastes pixels.
5. **fps:** 30–60 in steps of 5. **Default 60** (`AirPlayDisplaySettings.DEFAULT_FPS`).
6. An enlarged canvas is checked against the *first* H.264 decoder in `MediaCodecList` (`isSizeSupported`, `areSizeAndRateSupported`). The panel's own size is not checked.

**Likely problems on a weak SoC:** decoding 60 fps at panel size, an enlarged canvas from a smaller-icons setting, or a rotation square. Each of these increases decode load beyond what the screen needs.

## 5. Decode and display path as it exists now

| Brief's Phase 2 item | Status in DiPlay | Where |
|---|---|---|
| Zero-copy `MediaCodec` to `Surface` | **Done.** `codec.configure(format, surface, …)`. No CPU copy or Canvas | `AndroidMediaSink.kt` ~1425 |
| `SurfaceView` (own layer) instead of `TextureView` | **Exists, off by default.** Default is `TextureView`. Turned on by **Direct video output** or **Smooth video** | `CarPlayVideoSurface.kt` |
| Panel-native resolution | **Default** when the window is full screen and the resolution and icon settings are at 100 % / Default | §4 |
| Steady 30 fps, configurable | **Configurable**, but defaults to 60 | Settings, then Display and performance |
| `KEY_LOW_LATENCY` | **Done** when the decoder advertises the `low-latency` feature (API 30+) | ~1418 |
| Vendor low-latency | **Done** for Qualcomm (`vendor.qti-ext-dec-low-latency.enable`, picture-order) and MediaTek (opt-in "MTK decoder tuning") | ~950, `MtkDecoderTuning.kt` |
| `KEY_PRIORITY` 0 (realtime), `KEY_OPERATING_RATE` | **Done** | ~1381 |
| Explicit hardware decoder selection | **Partial.** Uses `createDecoderByType` unless a low-latency decoder is picked. The capability check only uses the first decoder | ~1409, ~1500 |
| Dedicated decode threads | **Done.** `carplay-video` (input) and `carplay-video-output` | ~1065 |
| Frame pacing | **Exists, off by default.** "Smooth video" uses `releaseOutputBuffer(index, ts)` with an adaptive delay. Smoother, but adds 30–200 ms of delay | `docs/SMOOTH_WIRELESS.md` |
| Low-latency audio (AAudio/Oboe) | Not used. `AudioTrack` on its own thread. Audio does not block the render thread, so this is low priority | ~2170 |
| Built-in measurements | **Yes.** Per-5 s `video stats`: rx fps, shown fps, maxGap, kbps, decode p50/p90, late. Also an on-screen FPS counter and a diagnostic report | `media/VideoStats.kt` |

## 6. Android low-latency video: what works

- Decode straight to a `Surface` and show it with a **`SurfaceView`**. SurfaceFlinger then composites the frame directly, which can be a hardware overlay. `TextureView` adds a GPU copy and usually one more frame of delay. ([Android graphics: SurfaceView and GLSurfaceView](https://source.android.com/docs/core/graphics/arch-sv-glsv), [TextureView](https://source.android.com/docs/core/graphics/arch-tv))
- `MediaFormat.KEY_LOW_LATENCY = 1` on API 30+ when `CodecCapabilities.FEATURE_LowLatency` is supported ([MediaFormat](https://developer.android.com/reference/android/media/MediaFormat#KEY_LOW_LATENCY)).
- `KEY_PRIORITY = 0` (realtime) and a matching `KEY_OPERATING_RATE` ([MediaFormat](https://developer.android.com/reference/android/media/MediaFormat#KEY_PRIORITY)).
- The iPhone's stream has no B-frames (`max_num_reorder_frames` 0, measured by DiPlay). A decoder that still holds two frames is a vendor buffering choice. Fix it with vendor keys, or by using a different decoder.
- Ask for no more pixels than the panel has. Decode cost scales roughly with pixels × fps. On a weak SoC, a steady 30 fps at native size beats 60 fps that drops frames.
- Release each frame promptly with `releaseOutputBuffer(index, true)` for the lowest delay. Use the timestamp version only when you want smoothness and accept added delay.

## 7. Profiling without ADB

You have no ADB from the PC, so we use what DiPlay records on the car:
- **Settings, then Diagnostics, then FPS counter:** shows live received and shown fps.
- **Settings, then Diagnostics, then Save diagnostic report.** This saves a `.txt` to `Downloads/DiPlay`. It contains the head unit model, board and hardware (`Build.HARDWARE`), the Android build, the last display negotiation (canvas size, decoder name, decoder capabilities), and the `video stats` lines (decode p50/p90, late, maxGap).
- Perfetto can record on the device without a PC through the on-device "System Tracing" app (Developer options, then System Tracing) if Flyme exposes it ([Perfetto: recording traces on Android](https://perfetto.dev/docs/quickstart/android-tracing)). It is optional. We only need it if the report numbers can't explain the lag.
- Glass-to-glass latency without equipment: film the iPhone (with a stopwatch app on screen) next to the car screen at 240 fps slow motion on another phone, and count the frames between them.

## 8. ECARX E02 and the Coolray L: what is public

- ECARX's E01 and E02 are earlier "core modules", before its first in-house SoC (E04, Antora 1000, 7 nm). Public reports give only shipment numbers for E02 (over 700,000 units, 26 models). They give no CPU, GPU or codec details ([xchuxing](https://www.xchuxing.com/article/75786)). I found no public datasheet.
- So the exact SoC, GPU, H.264 decoder, panel resolution and Android version **must come from the car**. The diagnostic report in §7 answers all of these in one go, and Settings, then About on the head unit gives the Android version.
- Flyme Auto items to check later (Phase 3): whether autostart on boot is allowed for sideloaded apps, steering-wheel key events, and the audio-focus policy.

## 9. Building

- Needs JDK 25, Android SDK Platform 37, Build-Tools 36.0.0 and NDK 28.2.13676358, with the Gradle wrapper (`docs/BUILD.md`). Command: `gradlew :mobile:assembleStandaloneDebug` with `DIPLAY_AUTH_ASSETS_DIR` set.
- All caches and SDKs go inside the project folder (`_build\gradle-home`, `_build\android-sdk`), as the brief requires.
- The debug app ID `com.shihab.diplay.hudtest` installs *alongside* your current DiPlay, so the baseline app is kept.
