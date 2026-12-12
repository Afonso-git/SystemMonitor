#!/usr/bin/env bash
# Installs the debug APK on a running emulator and saves one screenshot per screen
# in docs/screenshots/. Used by .github/workflows/screenshots.yml.
set -euo pipefail

APK=app/build/outputs/apk/debug/app-debug.apk
PKG=$(grep -m1 'applicationId' app/build.gradle.kts | sed -E 's/.*"(.*)".*/\1/')
OUT=docs/screenshots
mkdir -p "$OUT"

adb install -r "$APK"
# Light theme, English, no animations: stable screenshots
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb shell cmd uimode night no || true
adb shell am start -W -n "$PKG/.MainActivity"
# Let the one-minute graphs collect some points
sleep 20

# Taps the bottom navigation item whose content-desc is $1
tap_tab() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null
  adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null
  python3 - "$1" <<'PY'
import re, subprocess, sys, xml.etree.ElementTree as ET
label = sys.argv[1]
for node in ET.parse("/tmp/ui.xml").iter("node"):
    if node.get("content-desc") == label or (node.get("text") == label and node.get("clickable") == "true"):
        x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds")))
        subprocess.run(["adb", "shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2)], check=True)
        sys.exit(0)
sys.exit(f"tab {label!r} not found")
PY
  sleep 4
}

shot() { adb exec-out screencap -p > "$OUT/$1.png"; }

shot cpu
tap_tab "Memory";  sleep 16; shot memory
tap_tab "Battery"; shot battery
tap_tab "Network"; shot network
tap_tab "Device";  shot device
ls -l "$OUT"
