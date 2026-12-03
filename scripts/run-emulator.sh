#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
export ANDROID_HOME=/workspace/scratch/ceeb3ffee69f/tools/sdk
export ANDROID_AVD_HOME=/workspace/scratch/122cfc1f5f5b/tools/avd
export ANDROID_I_WANT_MY_TCG=yes
export PATH="$ANDROID_HOME/platform-tools:$PATH"
mkdir -p tests/output
"$ANDROID_HOME/emulator/emulator" -avd EverTale35 -read-only -accel off -no-window -no-snapshot -no-audio -no-metrics -gpu swiftshader_indirect -memory 3072 -cores 4 > tests/output/emulator.log 2>&1 &
EMULATOR_PID=$!
trap 'kill "$EMULATOR_PID" 2>/dev/null || true' EXIT
adb start-server
for attempt in $(seq 1 240); do
 if adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' | rg -q '^1$'; then break; fi
 if ! kill -0 "$EMULATOR_PID" 2>/dev/null; then tail -30 tests/output/emulator.log; exit 1; fi
 sleep 2
done
adb shell getprop sys.boot_completed
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb install -r dist/EverTale-0.1.0.apk
adb install -r dist/EverTale-Tests.apk
adb shell pm grant com.evertale.library android.permission.POST_NOTIFICATIONS
adb shell cmd connectivity airplane-mode enable
adb shell svc wifi disable
adb shell svc data disable
adb shell am instrument -w -r com.evertale.tests/com.evertale.library.EverTaleTests | tee tests/output/instrumentation.txt
adb exec-out run-as com.evertale.library cat /sdcard/Android/data/com.evertale.library/files/verification.json > tests/output/verification.json
adb exec-out run-as com.evertale.library cat /sdcard/Android/data/com.evertale.library/files/verified-lilt.wav > tests/output/verified-lilt.wav
adb exec-out run-as com.evertale.library cat /sdcard/Android/data/com.evertale.library/files/native-library.png > tests/output/native-library.png
for index in 0 1 2; do adb pull "/sdcard/Android/data/com.evertale.library/files/welcome-$index.wav" "tests/output/welcome-$index.wav"; done
adb shell am force-stop com.evertale.library
adb shell am start -W -n com.evertale.library/.MainActivity
sleep 3
adb shell run-as com.evertale.library cat files/library/library.json > tests/output/process-restart-library.json
adb logcat -d -s AndroidRuntime:E > tests/output/android-crashes.txt
python3 - <<'PY'
import json
from pathlib import Path
r=json.loads(Path('tests/output/verification.json').read_text());d=json.loads(Path('tests/output/process-restart-library.json').read_text())
assert r['failures']==0,r
assert d['position']['ms']>0,'Process restart lost reading position'
assert any(c['status']=='published' for b in d['books'] for c in b['chapters'])
print('NATIVE VERIFICATION PASSED; saved chapter and position survive force-stop/reopen')
PY
