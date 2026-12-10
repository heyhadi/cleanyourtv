# CleanYourTV — Sharingan Eye-Tracking & Custom Theme Edition

A custom fork of [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) featuring **real-time focus-tracking Itachi Uchiha Sharingan eyes**, **6 completely distinct visual UI themes** (each with its own card/orb geometry, clock layout, dock style, and top-bar shape), **custom dark-mode vector app logos**, and an **instant on-TV theme switcher** — built in plain Java/Android Canvas with zero-allocation 60fps rendering (~64 MB PSS on Android TV).

---

## Live TV Screenshots

| Itachi: Tsukuyomi *(Sharp Obsidian Cards)* | Itachi: Crimson Moon *(Circular Medallion Orbs)* |
|---|---|
| ![Tsukuyomi on TV](docs/showcase/tsukuyomi.jpg) | ![Crimson Moon on TV](docs/showcase/crimson_moon.jpg) |

| Autumn Mirror *(Centered Clock & Gold Orbs)* | On-TV Launcher Settings |
|---|---|
| ![Autumn Mirror on TV](docs/showcase/autumn_mirror.jpg) | ![Launcher Settings on TV](docs/showcase/settings.jpg) |

---

## Key Features

### 1. Real-Time Sharingan Eye-Tracking (`SharinganEyeView`)
- **Smooth Focus Tracking:** Both Sharingan irises track whichever app tile or top-bar button (`Inputs`, `Wi-Fi`, `Theme`, `Settings`) currently has D-pad focus.
- **3 Eye Modes:**
  - `3-Tomoe` — Classic 3-tomoe Sharingan with subtle spin impulse on focus shifts.
  - `Mangekyou` — Itachi's 3-blade curved Mangekyou Sharingan.
  - `Auto (OK)` — 3-Tomoe while browsing, smoothly morphing + spinning into Mangekyou Sharingan when launching an app.
- **Natural Idle Blink:** Subtle eyelid blink animation when idle on Home.
- **Zero Per-Frame Allocations:** Cached radial gradients and hardware-friendly Canvas drawing; automatically stops animation callbacks when settled or when a non-Itachi theme is selected (`0%` idle CPU).

### 2. 6 Distinct Visual Themes (Not Just Wallpaper Swaps)

Switch instantly from the TV remote via the **Sharingan Theme button** in the top-right corner:

| Theme | Card / Icon Geometry | Layout & Header | Top-Bar Buttons |
|---|---|---|---|
| **Itachi: Tsukuyomi** | Sharp obsidian cards (`10dp`), horizontal logo + label, Akatsuki cloud watermark | 5 columns, dockless, `UCHIHA` crimson header & divider | Thin obsidian circles |
| **Itachi: Crimson Moon** | **6 circular medallion orbs** with double silver-crimson ring & circular moon-halo focus | 6 columns, **row-following frosted glass dock**, date stacked under clock | Frosted crimson circles |
| **Itachi: Akatsuki Editorial** | Matte charcoal cards (`16dp`) with left crimson magazine spine & crimson focus tint | 5 columns, dockless, **large left Hero Title** with crimson vertical bar | Rounded-square **squircles** |
| **Abisko Aurora** | Frosted glacier glass cards (`20dp`) with emerald aurora glow halo | 5 columns, dockless, real Abisko Northern Lights photography | Frosted emerald circles |
| **Golden Dusk** | Dark-espresso cards (`12dp`) with brushed champagne-gold hairline & bottom accent bar | 5 columns, **large left Hero Title** with gold vertical bar, Stockholm dusk photography | Gold-rimmed **squircles** |
| **Autumn Mirror** | **6 circular amber-gold glass orbs** with golden circular focus halo | 6 columns, **row-following frosted glass dock**, **centered giant clock**, autumn lake reflection | **Unified frosted glass capsule** |

### 3. Custom Dark-Mode Vector App Logos & On-TV Controls
- **No jarring white banners:** `ItachiAppLogo` draws crisp, dark-mode-native vector icons directly onto obsidian cards/orbs for popular TV apps (Netflix, YouTube, SmartTube/TizenTube, iQIYI, Viu, Button Mapper, CastPlayTV, Downloader, File Manager+, Play Store, Send Files to TV, Ludo King, LeanKey Keyboard, etc.), with cached rounded square icons as fallback for any other app.
- **Top-Right Sharingan Theme Button:** Press **OK** to open the instant 6-theme switcher; hold **OK** to jump straight into **Launcher Settings**.
- **Floating Focus Tooltip Overlay:** Clean obsidian-crimson label appears only beneath the currently focused top-bar icon button.

---

## Build & Install to Android TV

Requires **JDK 17**, **Android SDK (API 34)**, and **ADB** (wireless debugging enabled on the TV):

```bash
# 1. Connect to your TV over wireless debugging
adb connect <TV_IP>:5555

# 2. Build the release APK
cd launcher
./gradlew --no-daemon assembleRelease

# 3. Install over existing CleanYourTV launcher
adb -s <TV_IP>:5555 install -r app/build/outputs/apk/release/app-release.apk
```

> **Tip:** To configure Eye Style (`3-Tomoe` / `Mangekyou` / `Auto`), toggle **Eye Tracking**, **Crimson Focus Glow**, or **Akatsuki Dark App Tiles**, navigate to the top-right **Theme** (Sharingan) button → **Theme & Eye Settings...** (or long-press **Settings** → **Launcher settings**).

---

## Upstream & License

Based on [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) — all debloat lists, tools (`tools/`), add-ons (`addons/`), and safety documentation from upstream remain intact. Released under the [MIT License](LICENSE).
