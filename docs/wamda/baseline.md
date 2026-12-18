# Wamda Link: baseline test kit (no PC or ADB needed)

Use the **DiPlay 0.2.22 you already have installed** on the car. Don't change anything else between runs.
Each run takes about 5 minutes. Park the car with the engine or ignition on, the iPhone connected **the way you normally use it** (USB or wireless), and the same iPhone every time.

## Before the first run (once)

1. Car: Settings, then About (or System info). Write down the **Android version** and the **screen resolution** if they are shown.
2. DiPlay: Settings, then **Diagnostics**, then turn on **FPS counter**.

## The test (repeat for each run)

1. Connect CarPlay and wait 10 seconds.
2. Open **Apple Music**, then Library, then Songs. Scroll up and down continuously for **30 seconds**. Watch the counter in the top-right corner (top number = frames shown per second, RX = frames received, then decode time).
3. Open **Maps**, start a route, and pan or zoom the map for 30 seconds.
4. Tap the Home button and 3–4 app icons quickly. Note whether taps feel instant, slight or slow.
5. DiPlay: Settings, then Diagnostics, then **Save diagnostic report**. The file goes to `Downloads/DiPlay` on the car.
6. Send me the `.txt` file (or a photo of the counter and of the report's "Last display negotiation" section). Also send the four values below.

| Note for each run | |
|---|---|
| Typical shown FPS while scrolling | |
| Lowest shown FPS you saw | |
| Decode time (ms) | |
| Taps feel: instant, slight or slow | |
| Picture looks: sharp, OK or blurry | |

## Runs

**Run A: as you use it today.** Don't change any settings. This is the true baseline.

**Run B: settings tuned for a weak SoC** (Settings, then Display and performance; reconnect CarPlay after changing):
- Frame rate: **30 fps**
- Resolution: **100 %**
- Icon and text size: **Default**
- Turn CarPlay with the screen without reconnecting: **Off**
- Direct video output (experimental): **On**
- Smooth video (experimental): **Off**

**Run C: same as B, plus Smooth video On.** Smooth video may look more even, but taps respond a little later. Tell me which you prefer.

## Results table (I fill this in from your reports)

| Run | Settings | Canvas WxH @ fps | Decoder | Shown fps (scroll) | Decode p50/p90 ms | Late frames | Touch feel | Sharpness |
|---|---|---|---|---|---|---|---|---|
| A | as is | | | | | | | |
| B | 30 fps, direct output | | | | | | | |
| C | B + smooth video | | | | | | | |

## Findings from the first car report (2026-12-18, DiPlay 0.2.22, wireless)

Report: `reports/2026-12-18-diplay-0.2.22-report.txt`.

**Hardware (now confirmed):** Geely head unit `IHU624G`, `hardware=xecarx`, Android 9 (PQ2A.190405.003). The screen is 1920×1080 (300×169 mm). The H.264 decoder is **`OMX.MTK.VIDEO.DECODER.AVC`**, so the chip is MediaTek-based. The iPhone is an iPhone 13 Pro Max (iPhone14,3), iOS 27.2.1.

| Measure (1080p, 60 fps setting) | Value | Verdict |
|---|---|---|
| Decode time per frame | p50 11 ms, p90 14–25 ms | Fast enough for 60 fps (16.7 ms budget) |
| Frames shown vs received | shown = rx in every 5 s window | The car displays every frame it receives |
| Touch → next frame | median ~50 ms | Good |
| Frames received (rx), Wi-Fi Direct 2.4 GHz ch 4 | avg ~33 fps, bursts to 54 | Limited by the link |
| Frames received (rx), car hotspot | avg ~29 fps, 14 of 20 windows had a gap > 300 ms, worst 1.6 s | Worse than Wi-Fi Direct here |
| Wi-Fi search pause | `scans paused=true` | Already working |
| Wi-Fi Direct 5 GHz | Worked earlier (ch 36), but later sessions fell back to 2.4 GHz ch 4 | Worth fixing |

**Conclusion:** the car's chip, decoder and display are *not* the bottleneck. The lag comes from frames arriving late and in bursts over Wi-Fi, with gaps of 0.3–1.6 s. Rewriting the decode or render path would not fix this.

## Test log: what each test taught us (2026-12-18, wireless, iPhone 13 Pro Max)

| # | Test | Result | Lesson for Wamda Link |
|---|---|---|---|
| 1 | DiPlay 0.2.13, any resolution (even 30% = 576×324) | Laggy | Picture size isn't the bottleneck |
| 2 | Updated to 0.2.22, 30 fps, direct video output | Smoother; avg 16–24 fps, dips to 10, brief 0 fps stalls | Old version was part of the problem |
| 3 | 0.2.22 at **60 fps** | 34–60 fps | **Default 60 fps**: the MTK decoder handles 1080p60 (11 ms/frame) |
| 4 | Car hotspot instead of Wi-Fi Direct | Worse: long gaps (up to 1.6 s) | **Default Wi-Fi Direct** |
| 5 | Diagnostic report | shown = received, decode 11 ms, touch→frame ~50 ms | **Don't rewrite decode/render.** The bottleneck is the Wi-Fi link |
| 6 | Smooth video on | Better; low-res first then sharp; occasional lag | **Default smooth video on**. Blur-then-sharp is the iPhone's encoder adapting to the link |
| 7 | Wi-Fi Direct 5 GHz | Much worse (0–24 fps) | Don't force 5 GHz |
| 8 | Fixed 2.4 GHz ch 11, then ch 1 | Worse than Auto, sound cuts | **Keep channel Auto.** The car picks ch 4, likely matching its own radio |

**Still open:** a USB cable test, the only way to see the car's ceiling without Wi-Fi.

## Wamda Link 0.1.0, first car test (2026-12-18)
Report: `reports/2026-12-18-wamda-0.1.0-report.txt`.

| Session | rx (received) fps | shown fps | Worst gap | Notes |
|---|---|---|---|---|
| First connect (DiPlay probably still running) | 7–24 | same | 0.6 s | The user saw 16–26 fps on the counter |
| After closing DiPlay (17:01–17:05) | **avg ~40, peaks 54–59** | = rx | 0.5–1.7 s | On par with or better than DiPlay tuned (34–60) |

- Wi-Fi Direct 2.4 GHz ch 4, Wi-Fi search pause works, SurfaceView with smooth video, smooth-video delay 64–174 ms, few late frames.
- **Lesson:** never run DiPlay and Wamda at the same time. Both try to own Wi-Fi Direct.
- **Remaining problem:** Wi-Fi stalls of 0.5–1.7 s, several per minute. This is the target for build 0.2.
