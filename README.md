# CleanYourTV — Sharingan Eye-Tracking & 12-Theme Anime Edition

A custom fork of [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) featuring **real-time focus-tracking Itachi Uchiha Sharingan eyes**, **12 completely distinct visual UI themes** (9 anime + 3 scenic, each with its own card/orb geometry, clock layout, dock style, and top-bar shape), **custom dark-mode vector app logos**, an **on-TV Keep-as-Home helper**, and an **instant on-TV theme switcher** — built in plain Java/Android Canvas with zero-allocation 60fps rendering (~64 MB PSS on Android TV).

---

## Live TV Screenshots

| Itachi: Tsukuyomi *(Sharp Obsidian Cards)* | Itachi: Crimson Moon *(Circular Medallion Orbs)* |
|---|---|
| ![Tsukuyomi on TV](docs/showcase/tsukuyomi.jpg) | ![Crimson Moon on TV](docs/showcase/crimson_moon.jpg) |

| Gojo: Six Eyes *(Ice-Cyan Frosted Glass)* | Sukuna: Cursed Train *(Ember Sharp Cards)* |
|---|---|
| ![Gojo on TV](docs/showcase/gojo.jpg) | ![Sukuna on TV](docs/showcase/sukuna.jpg) |

| Solo Leveling: Shadow *(Centered Clock & Violet Orbs)* | Edgerunners: Moon *(Centered Clock & Cyber Orbs)* |
|---|---|
| ![Solo Leveling on TV](docs/showcase/shadow_monarch.jpg) | ![Edgerunners on TV](docs/showcase/edgerunners.jpg) |

| Hashira: Dawn *(Editorial Amber Left-Spine)* | Midnight Bridge *(Anime Lo-Fi)* |
|---|---|
| ![Hashira on TV](docs/showcase/hashira.jpg) | ![Midnight Bridge on TV](docs/showcase/midnight.jpg) |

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

### 2. 12 Distinct Visual Themes (Not Just Wallpaper Swaps)

Switch instantly from the TV remote via the **Sharingan Theme button** in the top-right corner (or **Launcher Settings → Theme**):

| Theme | Card / Icon Geometry | Layout & Header | Top-Bar Buttons |
|---|---|---|---|
| **Itachi: Tsukuyomi** | Sharp obsidian cards (`10dp`), horizontal logo + label, Akatsuki cloud watermark | 5 columns, dockless, `UCHIHA` crimson header & divider | Thin obsidian circles |
| **Itachi: Crimson Moon** | **6 circular medallion orbs** with double silver-crimson ring & circular moon-halo focus | 6 columns, **row-following frosted glass dock**, date stacked under clock | Frosted crimson circles |
| **Itachi: Akatsuki Editorial** | Matte charcoal cards (`16dp`) with left crimson magazine spine & crimson focus tint | 5 columns, dockless, **large left Hero Title** with crimson vertical bar | Rounded-square **squircles** |
| **Gojo: Six Eyes** | Frosted glacier glass cards (`20dp`) with ice-cyan glow halo | 5 columns, dockless, `JUJUTSU KAISEN` cyan header & divider | Frosted cyan circles |
| **Sukuna: Cursed Train** | Sharp obsidian cards (`10dp`), horizontal logo + label, ember-coral top bar | 5 columns, dockless, `KING OF CURSES` coral header & divider | Thin ember circles |
| **Solo Leveling: Shadow** | **6 circular violet-blue medallion orbs** with glowing orbital halo | 6 columns, **row-following frosted dock**, **centered giant clock**, `ARISE` | **Unified frosted violet capsule** |
| **Hashira: Dawn** | Matte charcoal cards (`16dp`) with amber-gold left spine & focus tint | 5 columns, dockless, **large left Hero Title**, `DEMON SLAYER` | Gold-amber **squircles** |
| **Edgerunners: Moon** | **6 circular neon-yellow medallion orbs** with cyber halo | 6 columns, **row-following frosted dock**, **centered giant clock**, `NIGHT CITY` | **Unified frosted neon capsule** |
| **Midnight Bridge** | Dark indigo cards (`12dp`) with bottom periwinkle-blue accent bar | 5 columns, **large left Hero Title**, `MIDNIGHT LO-FI`, anime bridge art | Periwinkle **squircles** |
| **Abisko Aurora** | Frosted glacier glass cards (`20dp`) with emerald aurora glow halo | 5 columns, dockless, real Abisko Northern Lights photography | Frosted emerald circles |
| **Golden Dusk** | Dark-espresso cards (`12dp`) with brushed champagne-gold hairline & bottom accent bar | 5 columns, **large left Hero Title** with gold vertical bar, Stockholm dusk photography | Gold-rimmed **squircles** |
| **Autumn Mirror** | **6 circular amber-gold glass orbs** with golden circular focus halo | 6 columns, **row-following frosted glass dock**, **centered giant clock**, autumn lake reflection | **Unified frosted glass capsule** |

### 3. Custom Dark-Mode Vector App Logos & On-TV Controls
- **No jarring white banners:** `ItachiAppLogo` draws crisp, dark-mode-native vector icons directly onto obsidian cards/orbs for popular TV apps (Netflix, YouTube, SmartTube/TizenTube, iQIYI, Viu, Button Mapper, CastPlayTV, Downloader, File Manager+, Play Store, Send Files to TV, Ludo King, LeanKey Keyboard, etc.), with cached rounded square icons as fallback for any other app.
- **Top-Right Sharingan Theme Button:** Press **OK** to open the instant 6-theme switcher; hold **OK** to jump straight into **Launcher Settings**.
- **Floating Focus Tooltip Overlay:** Clean obsidian-crimson label appears only beneath the currently focused top-bar icon button.

---

## Quick Install Using a Coding Agent (Antigravity / Claude Code / Cursor)

You don't have to run Gradle or ADB commands manually — any coding agent with terminal access (**Google Antigravity**, **Claude Code**, **Cursor**, **Codex**, etc.) can connect to your TV, build the APK, install it, and verify the result for you.

### Step 1 — Enable Wireless Debugging on Your Android TV
1. On your TV, go to **Settings → Device Preferences → About** and click **Build** 7 times until *Developer options* is enabled.
2. Open **Settings → Device Preferences → Developer options** and turn on **USB debugging** (and **Network / Wireless debugging** if listed).
3. Note your TV's IP address (**Settings → Network & Internet → your Wi-Fi → IP address**, e.g. `192.168.1.26`).

### Step 2 — Clone & Open This Repo in Your Agent
```bash
git clone -b itachi-themes https://github.com/heyhadi/cleanyourtv.git
cd cleanyourtv
```

### Step 3 — Paste This Prompt into Antigravity / Claude Code

```text
Connect to my Android TV at <TV_IP>:5555 via ADB (pause if the TV shows an "Allow debugging?" popup so I can approve it with the remote).
Then build the release APK in launcher/ (`./gradlew --no-daemon assembleRelease`), install it onto the TV (`adb -s <TV_IP>:5555 install -r launcher/app/build/outputs/apk/release/app-release.apk`), press Home, and take a screenshot to verify the launcher is running cleanly.
```

> **Want to debloat your TV too?** If you haven't cleaned stock bloatware/ads yet, tell your agent: *"Follow PROMPT.md first to safely back up and debloat my TV, then build and install the launcher from `launcher/`."*

### Step 4 — Customize Further with Your Agent
Once installed, you can ask Antigravity or Claude Code directly to:
- **Add custom dark-mode vector logos** for any new apps you install (edit `launcher/app/src/main/java/com/gathin/tvhome/ItachiAppLogo.java`).
- **Tweak theme presets, eye styles, or colors** (`ItachiTheme.java`, `SharinganEyeView.java`, `ItachiTileDrawable.java`) and re-install in one turn.
- **Close ADB when finished:** turn off Developer options / Wireless debugging on the TV after you're happy with the setup (port `5555` is plaintext on your local network).

---

## Manual Build & Install to Android TV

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

## Keep It as Your Permanent Home Launcher (Fix Home Button Returning to Stock)

Simply installing an APK on Android TV / Google TV does **not** automatically make it the default Home app — pressing the remote's **Home** button will still return to your TV's stock launcher unless you set it once. Use whichever option fits your TV:

### Option A — Directly on the TV (No PC / No ADB, if your TV exposes Home Picker or Accessibility)
1. Open **Launcher Settings** (top-right **Theme** button → **Theme & Eye Settings...**, or long-press **Settings** → **Launcher settings**).
2. Scroll down and select **`Choose default home`** → pick **Clean Your TV** (works on TVs that expose Android's Home picker).
3. If your TV hides the Home picker or still jumps back to the stock launcher:
   - Turn on **`Keep as Home (Home Key Redirect): On`**, then open **`Home Key Accessibility Service`** and enable **Clean Your TV** in Android's **Accessibility** settings.
   - *(On TVs that lock Accessibility settings in the UI, use Option B once over ADB, or remap the Home button with **Button Mapper**).*

### Option B — Permanent & Cleanest via ADB (Recommended for Google TV / Android TV)
1. **Set this launcher as the default Home activity:**
   ```bash
   adb connect <TV_IP>:5555
   adb -s <TV_IP>:5555 shell cmd package set-home-activity --user 0 com.gathin.tvhome/.MainActivity
   ```
2. **If pressing Home still opens the stock launcher**, find its package name and disable (never uninstall!) it:
   ```bash
   # Check which package currently handles HOME
   adb -s <TV_IP>:5555 shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME

   # Disable the stock launcher (common examples: com.google.android.apps.tv.launcherx or com.google.android.tvlauncher)
   adb -s <TV_IP>:5555 shell pm disable-user --user 0 <STOCK_LAUNCHER_PACKAGE>
   ```
   > **Safety notes:** Always verify `com.gathin.tvhome` opens cleanly before disabling the stock launcher. On **CVTE boards** (`com.cvte.*`), run `set-home-activity` and reboot first before disabling anything. On **Xiaomi / Mi TV** remotes where Home sends `KEYCODE_ALL_APPS`, also enable the built-in helper:
   > ```bash
   > adb -s <TV_IP>:5555 shell settings put secure enabled_accessibility_services com.gathin.tvhome/.HomeKeyService
   > adb -s <TV_IP>:5555 shell settings put secure accessibility_enabled 1
   > ```

---

## Upstream & License

Based on [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) — all debloat lists, tools (`tools/`), add-ons (`addons/`), and safety documentation from upstream remain intact. This branch merged upstream `main` on 16 December 2026 (upstream head `e48b613`, 8 December 2026); for the full upstream debloat guide, see the [upstream README](https://github.com/Gathin23/cleanyourtv#readme). Released under the [MIT License](LICENSE).
