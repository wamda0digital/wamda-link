# Wamda Link: plan

## Why the plan changed
The brief assumed DiPlay was slow because of its video pipeline. The tests showed otherwise (see `baseline.md`). The car decodes and shows every frame quickly. The lag comes from the iPhone→car **Wi-Fi link**. So Wamda Link will:
1. Ship with the settings that won on this car, so no tuning is needed.
2. Put code work where the measurements point: the wireless link and how frame gaps are hidden. Decode and render stay as they are.

## Build 0.1 (now): Wamda Link = DiPlay 0.2.22 + Coolray defaults
- Own app: name **Wamda Link**, app ID `com.wamda.link`. It installs **alongside** DiPlay, so DiPlay stays as a fallback.
- Defaults: Wi-Fi Direct, channel Auto, 60 fps, smooth video on, direct video output on, Wi-Fi search pause on. All are still changeable in Settings.
- Needs the CarPlay identity files from the official DiPlay 0.2.22 APK (personal use only).

## Build 0.2: make wireless smoother (code)
Each change is measured with the in-app diagnostic report against build 0.1.
- **Smarter smooth-video buffer.** Size the delay from the measured Wi-Fi gaps on this car, so short stalls never reach the screen, while keeping touch delay low.
- **Audio during stalls.** Add a slightly larger buffer for music only, so sound stops cutting out when Wi-Fi drops briefly.
- **Wi-Fi Direct tuning for Android 9.** Investigate why Auto (ch 4) beats fixed channels, then lock in that behaviour reliably.
- **Wamda diagnostics screen.** One button that shows rx fps, gaps and decode time in plain words.

## Build 0.3+: Wamda shell (from the brief)
Arabic and French UI, prayer times with adhan (ducks music), Quran and Algerian radio, a fuel and maintenance log, start on boot, steering-wheel keys, and dark mode tied to the headlights.

## Rules
- GPL-3.0. Keep the DiPlay/xcertplay/DiAuto notices. Personal use only while it carries DiPlay's identity.
- Every performance claim is backed by a report number.
