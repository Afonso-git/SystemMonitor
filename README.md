# System Monitor

Android app that shows what is happening inside the phone: CPU, memory, battery, network and device details, updated live.
Built to learn how Android exposes system data and what it hides from apps since Android 8.

[![CI](https://github.com/Afonso-git/SystemMonitor/actions/workflows/ci.yml/badge.svg)](https://github.com/Afonso-git/SystemMonitor/actions/workflows/ci.yml)

**Download:** the latest APK is on the [Releases page](https://github.com/Afonso-git/SystemMonitor/releases). It is a debug-signed build, so Android asks to allow installs from unknown sources.

## Screenshots

| CPU | Memory | Battery | Network | Device |
|---|---|---|---|---|
| ![CPU](docs/screenshots/cpu.png) | ![Memory](docs/screenshots/memory.png) | ![Battery](docs/screenshots/battery.png) | ![Network](docs/screenshots/network.png) | ![Device](docs/screenshots/device.png) |

Taken on an Android 14 emulator by the [Screenshots workflow](.github/workflows/screenshots.yml).

## What each screen shows

| Screen | Data | Source |
|---|---|---|
| CPU | Processor name, cores, current and maximum frequency per core, this app's CPU use, temperature, graph of the last minute | `Build.SOC_MODEL`, `/sys/devices/system/cpu/cpuN/cpufreq`, `Process.getElapsedCpuTime()`, `/sys/class/thermal` |
| Memory | RAM used and total, low-memory flag and threshold, graph of the last minute | `ActivityManager.MemoryInfo` |
| Battery | Level, health, temperature, charging state | `ACTION_BATTERY_CHANGED` broadcast |
| Network | Connection type (Wi-Fi, mobile data, Ethernet, VPN), internet access, network name, speed, IPv4 | `ConnectivityManager`, `NetworkCapabilities`, `LinkProperties`, `WifiManager` |
| Device | Manufacturer, model, Android version and API level, ABIs, kernel, uptime, this app's PID and thread count | `Build`, `SystemClock`, `/proc/self/status` |

The app is in English and Portuguese (follows the phone language), and remembers the light or dark theme.

## Android limits it works around

- **Total CPU usage is blocked.** Since Android 8, apps cannot read `/proc/stat`, so no app can show the whole system's CPU %. The app shows its own CPU use and the live frequency of each core instead.
- **Temperature sensors are often locked.** It looks for a readable CPU or SoC thermal zone and falls back to the battery sensor, saying which one it used.
- **The Wi-Fi name needs location permission.** Without it Android returns `<unknown ssid>`; the app says the name is hidden instead of claiming it is not connected.

## How it is built

- Kotlin, XML layouts, Navigation component with a bottom bar (5 screens).
- One ViewModel per screen exposes a `StateFlow`; sampling runs in coroutines off the UI thread, only while the screen is visible (`repeatOnLifecycle` + `WhileSubscribed`), and survives rotation.
- Fragments only render, using ViewBinding.
- Readers live in `app/src/main/java/.../data/` (`CpuReader`, `ThermalReader`, `NetworkReader`, `DeviceInfo`, `SystemFormat`, `History`), apart from the UI.
- The graphs are a small custom `View` drawn on a `Canvas` (`ui/LineGraphView.kt`), no chart library.
- Unit tests for the parsers and formatters with fake `/sys` and `/proc` files (`app/src/test`).
- GitHub Actions: build, Android lint and tests on every push ([ci.yml](.github/workflows/ci.yml)); screenshots on an emulator ([screenshots.yml](.github/workflows/screenshots.yml)); APK attached to a release when a `v*` tag is pushed ([release.yml](.github/workflows/release.yml)).

## Run it

Requirements: Android Studio (or JDK 17 + Android SDK). Min Android 7.0 (API 24), target API 36.

```bash
./gradlew assembleDebug        # APK in app/build/outputs/apk/debug/
./gradlew testDebugUnitTest    # unit tests
./gradlew lintDebug            # Android lint
```
