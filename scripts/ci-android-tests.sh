#!/usr/bin/env bash
set -euo pipefail
mkdir -p tests/output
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
