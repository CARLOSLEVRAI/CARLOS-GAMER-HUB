# CARLOS GAMER HUB

**PLAY SMARTER. TUNE BETTER.**

A native bilingual (English & Arabic / RTL) Android gaming hub combining live public gaming journalism, hardware news, **Crack Watch** DRM reporting, free game giveaways & discounts, an analytical FPS estimator, a PC compatibility builder, a personal setup & upgrade tracker, and a manual benchmark hub — designed with a **Pure OLED Black & Electric Blue** interface.

---

## Key Features

- **Home Dashboard** — Unified overview of featured gaming news, hardware updates, Crack Watch reports, free games & deals, trending free-to-play titles, quick tool shortcuts, recently viewed items, and saved favorites.
- **Gaming News** — Live public RSS feeds from **IGN**, **PC Gamer**, **DSOGaming**, **Eurogamer**, **PlayStation Blog**, **Xbox Wire**, **Nintendo Life**, **Kotaku**, and **Google News**, with category filtering, bookmarking, and full original publisher attribution.
- **Hardware News** — GPU, CPU, motherboard, RAM/SSD, laptop, monitor, and driver updates pulled from **Tom's Hardware**, **TechPowerUp**, **VideoCardz**, **Wccftech**, and **Guru3D**.
- **Crack Watch (DRM Reporting)** — Public journalism covering DRM, Denuvo, anti-piracy, and game preservation from **Google News**, **TorrentFreak**, **DSOGaming**, **PC Gamer**, and **Eurogamer**, with live category counts and clear empty-filter states.
  > *Policy notice: News & public reporting only. Carlos Gamer Hub never hosts pirated downloads, torrents, or DRM bypass instructions.*
- **Free Games & Deals** — Verified giveaways, Steam/PC discounts, and permanent free-to-play titles powered by the **GamerPower**, **CheapShark**, and **FreeToGame** public APIs.
- **Game Library** — Discover PC free-to-play games with genres, publisher/developer metadata, minimum system requirements, favorites, and general optimization tips.
- **FPS Lab** — Analytical PC performance estimator with **60+ CPUs** and **75+ GPUs** inside a searchable brand-filtered picker, RAM/resolution/preset/upscaling selectors, bottleneck & VRAM considerations, side-by-side config comparison, and one-tap loading from your saved setup.
  > *Note: FPS values are analytical estimates based on published hardware tier specs, not measured real-world benchmarks.*
- **PC Builder** — Expanded component catalog (CPU, GPU, Motherboard, RAM, Storage, PSU, Case, Cooling) with socket, RAM generation, form-factor, cooler TDP, and wattage headroom checks, plus saved builds.
- **Benchmark Hub** — Log your own real recorded FPS runs (min/avg/max, hardware, notes) and compare results visually over time.
- **My Setup** — Save personal PC hardware profiles, set an active rig, track component upgrade history, and send specs directly to **FPS Lab**.
- **Global Search & Favorites** — Search across all cached news, hardware, Crack Watch, games, and deals; keep bookmarks, favorite games, saved builds, and recently viewed items offline.
- **Notifications & Settings** — Per-category alert toggles (Android 13+ notification permission aware), live **English (LTR) / العربية (RTL)** language switching, **Pure OLED Black** (`#010205`) & **Crown Gold / Royal Electric Blue** theme toggle, and cache clearing that preserves saved user data.
- **Adaptive Layout & Offline-First** — Uses a bottom navigation bar on phones and a navigation rail on tablets/wide screens (`>= 600dp`), backed by Room caching and an automatic offline indicator banner.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| Language | Kotlin `2.4.21` |
| UI | Jetpack Compose (`compose-bom 2026.06.01`), Material 3, Edge-to-Edge |
| Navigation | Navigation Compose `2.8.9` |
| Architecture | MVVM (`ViewModel`, `StateFlow`, `AppContainer` DI) |
| Local Storage | Room `2.7.0` (KSP), DataStore Preferences `1.1.7` |
| Networking | Retrofit `2.12.0`, OkHttp `4.10.0`, Moshi `1.15.2` (KSP codegen), custom RSS XML parser |
| Images | Coil Compose `2.7.0` |
| Fonts | Rajdhani, Inter, Cairo (Arabic RTL support) |
| Build | Gradle `9.3.1`, AGP `9.1.1` |

---

## Requirements

- **Android:** `minSdk 24` (Android 7.0 Nougat) or higher
- **Compile / Target SDK:** `37`
- **Build Environment:** JDK 11+ (tested with OpenJDK 21) and Android SDK Platform 37

---

## Installation

1. Download the latest APK from the [Releases](../../releases) page.
2. Transfer the APK to your Android device (Android 7.0+).
3. Allow installation from your browser or file manager if prompted (*Install unknown apps*), then install **Carlos Gamer Hub**.

---

## Building from Source

```bash
git clone https://github.com/CARLOSLEVRAI/CARLOS-GAMER-HUB.git
cd CARLOS-GAMER-HUB
```

### Debug APK

Ensure `debug.keystore` exists in the project root (or create one):

```bash
keytool -genkeypair -v \
  -keystore debug.keystore \
  -storepass android \
  -alias androiddebugkey \
  -keypass android \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Android Debug,O=Android,C=US"

./gradlew assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

### Release APK

Provide your upload keystore via environment variables (or place `my-upload-key.jks` at the project root):

```bash
export KEYSTORE_PATH=/path/to/my-upload-key.jks
export STORE_PASSWORD=your_store_password
export KEY_PASSWORD=your_key_password

./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`

> **Note:** No API key is required for the current public RSS and API integrations. A `.env.example` template is included for optional `GEMINI_API_KEY` configuration via the Secrets Gradle Plugin.

---

## Project Structure

```text
app/src/main/java/com/example/
├── CarlosGamerHubApp.kt          # Application class & DI container
├── MainActivity.kt               # Edge-to-edge host, adaptive nav & NavHost
├── data/
│   ├── local/                    # Room database, DAOs, entities & DataStore prefs
│   ├── model/                    # Domain models
│   ├── remote/                   # RSS sources, XML parser & public API interfaces
│   └── repository/               # Content sync, hardware catalog, local tools & network monitor
├── ui/
│   ├── components/               # Reusable Compose UI components
│   ├── navigation/               # Route definitions
│   ├── screens/                  # All feature & detail screens
│   ├── theme/                    # Obsidian Black & Electric Blue theme, typography, colors
│   └── viewmodel/                # MainViewModel & ToolsViewModel
└── util/                         # Formatting & notification channel helpers
```

---

## Privacy & Data Sources

- **Local-First Privacy:** All personal data (saved rigs, PC builds, benchmarks, bookmarks, favorites, and preferences) is stored locally on-device using Room and DataStore. No user account, tracking SDK, or telemetry upload is used. External article and store links open directly in your device browser.
- **Public Data Providers:** IGN, PC Gamer, Eurogamer, PlayStation Blog, Xbox Wire, Nintendo Life, Kotaku, Tom's Hardware, TechPowerUp, VideoCardz, Guru3D, TorrentFreak, [GamerPower API](https://www.gamerpower.com/), [CheapShark API](https://www.cheapshark.com/), and [FreeToGame API](https://www.freetogame.com/).

---

## Disclaimer

- **Crack Watch** aggregates public gaming journalism regarding DRM, Denuvo, anti-piracy, and preservation. It does **not** host or link to pirated software, torrents, cracks, or DRM bypass instructions.
- **FPS Lab** provides analytical performance estimates for comparison purposes only — not guaranteed real-world frame rates.
