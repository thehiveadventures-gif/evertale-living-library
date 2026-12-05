#!/usr/bin/env bash
set -euo pipefail
mkdir -p tests/output
# Always retain diagnostics, including when an instrumentation process stalls.
trap 'adb logcat -d -v threadtime > tests/output/native-logcat.txt 2>/dev/null || true; adb exec-out run-as com.evertale.library cat files/verification/verification.json > tests/output/verification.json 2>/dev/null || true' EXIT
adb install -r build/previous-release/dist/EverTale-0.4.3.apk
adb shell am start -W -n com.evertale.library/.MainActivity
# The previous release commits this flag only after its welcome library is fully seeded.
# A fixed sleep can stop it halfway through first-run publication and invalidate the fixture.
previous_ready=0
for attempt in $(seq 1 60); do
 if adb exec-out run-as com.evertale.library cat shared_prefs/app.xml 2>/dev/null | grep -q 'name="welcomeAdded" value="true"'; then previous_ready=1; break; fi
 sleep 2
done
if [[ "$previous_ready" != 1 ]]; then echo 'Previous release did not finish initializing its library'; exit 1; fi
adb shell am force-stop com.evertale.library
adb exec-out run-as com.evertale.library cat files/library/library.json > tests/output/upgrade-seeded.json
python3 - <<'PYUPGRADE'
import json
from pathlib import Path
p=Path('tests/output/upgrade-seeded.json');d=json.loads(p.read_text())
import copy
shared=copy.deepcopy(d['books'][0]);shared['id']='upgrade-shared-story';shared['collaboration']={'projectId':'11111111-1111-4111-8111-111111111111','label':'Shared before upgrading','contributors':[{'id':'upgrade-peer','name':'Upgrade storyteller'}]};shared['writingStyle']=json.loads(Path('app/src/main/assets/writing-styles.json').read_text())[0];d['books'].append(shared)
# Reproduce a 0.4 recording-only draft. The update must expose it without rewriting the manifest.
audio=copy.deepcopy(d['books'][0]);audio['id']='upgrade-audio-ready';audio['title']='Recorded before upgrading';audio['chapters'][0]['status']='draft';audio['chapters'][0]['phase']='Narration saved · add illustrations';audio['chapters'][0]['error']='The online service declined this scene. Adjust its direction or choose another provider.'
for i,scene in enumerate(audio['chapters'][0]['scenes']):
 if i:scene['image']=''
audio['chapters'][0]['scenes'][1]['artTask']={'failed':True};d['books'].append(audio)
d['position']={'book':'welcome-lanterns','chapter':'welcome-chapter-one','ms':2357}
d['bookmarks'].append({'id':'upgrade-bookmark','book':'welcome-lanterns','chapter':'welcome-chapter-one','ms':1400,'label':'Before upgrading'})
p.write_text(json.dumps(d))
PYUPGRADE
adb push tests/output/upgrade-seeded.json /data/local/tmp/evertale-upgrade.json
adb shell chmod 644 /data/local/tmp/evertale-upgrade.json
adb shell run-as com.evertale.library cp /data/local/tmp/evertale-upgrade.json files/library/library.json
adb install -r dist/EverTale-0.4.4.apk
adb shell am start -W -n com.evertale.library/.MainActivity
sleep 4
adb shell am force-stop com.evertale.library
adb exec-out run-as com.evertale.library cat files/library/library.json > tests/output/upgrade-after.json
python3 - <<'PYUPGRADE'
import json
from pathlib import Path
before=json.loads(Path('tests/output/upgrade-seeded.json').read_text());after=json.loads(Path('tests/output/upgrade-after.json').read_text())
if {k:v for k,v in before.items() if k!='genres'}!={k:v for k,v in after.items() if k!='genres'}:
 def differences(a,b,path='library'):
  if type(a)!=type(b):return [path+': type changed']
  if isinstance(a,dict):return [x for k in sorted(set(a)|set(b)) for x in differences(a.get(k),b.get(k),path+'.'+k)]
  if isinstance(a,list):return ([path+': length '+str(len(a))+' -> '+str(len(b))] if len(a)!=len(b) else [x for i,(v,w) in enumerate(zip(a,b)) for x in differences(v,w,path+'['+str(i)+']')])
  return [] if a==b else [path+': '+repr(a)[:180]+' -> '+repr(b)[:180]]
 print('UPGRADE DIFFERENCES:',json.dumps(differences(before,after),indent=2))
expected=json.loads(json.dumps(before));expected['genres'].append("Children's Books")
assert after==expected,'Upgrade must only append the Children\'s Books shelf'

Path('tests/output/upgrade-verification.json').write_text(json.dumps({'passed':True,'from':'0.4.3','to':'0.4.4','books':len(after['books']),'positionMs':after['position']['ms'],'bookmarks':len(after['bookmarks']),'signing':'Same ephemeral CI identity; owner certificate checked separately'},indent=2))
print('UPGRADE VERIFICATION PASSED; books, chapters, media references, bookmarks and reading position preserved')
PYUPGRADE
adb install -r dist/EverTale-Tests.apk
adb shell pm grant com.evertale.library android.permission.POST_NOTIFICATIONS
adb shell cmd connectivity airplane-mode enable
adb shell svc wifi disable
adb shell svc data disable
set +e
timeout 600 adb shell am instrument -w -r com.evertale.tests/com.evertale.library.EverTaleTests | tee tests/output/instrumentation.txt
native_status=${PIPESTATUS[0]}
set -e
if [[ "$native_status" != 0 ]]; then
 echo "Native instrumentation stopped with status $native_status; preserving logs and partial checkpoints"
 exit "$native_status"
fi
adb exec-out run-as com.evertale.library cat files/verification/verification.json > tests/output/verification.json
adb exec-out run-as com.evertale.library cat files/verification/genre-speech.json > tests/output/genre-speech.json
adb exec-out run-as com.evertale.library cat files/verification/verified-lilt.wav > tests/output/verified-lilt.wav
adb exec-out run-as com.evertale.library cat files/verification/verified-male.wav > tests/output/verified-male.wav
adb exec-out run-as com.evertale.library cat files/verification/native-library.png > tests/output/native-library.png
adb shell am force-stop com.evertale.library
adb shell am start -W -n com.evertale.library/.MainActivity
sleep 3
adb shell run-as com.evertale.library cat files/library/library.json > tests/output/process-restart-library.json
adb logcat -d -s AndroidRuntime:E > tests/output/android-crashes.txt
python3 - <<'PY'
import json
from pathlib import Path
r=json.loads(Path('tests/output/verification.json').read_text());d=json.loads(Path('tests/output/process-restart-library.json').read_text())
assert r['completed'] and r['failures']==0,r
assert d['genres'].count("Children's Books")==1,'Children shelf missing or duplicated after cold reopen'
assert d['position']['ms']>0,'Process restart lost reading position'
assert any(c['status']=='published' for b in d['books'] for c in b['chapters'])
print('NATIVE VERIFICATION PASSED; saved chapter and position survive force-stop/reopen')
PY

# The release hotfix is gated on native regressions. Live community capacity is a separate opt-in check.
if [[ "${EVERTALE_RUN_LIVE:-0}" != 1 ]]; then
 echo 'OFFLINE REGRESSIONS COMPLETE. Optional live community generation was not requested for this run.'
 exit 0
fi

# Real anonymous default pipeline, after the connectivity-disabled regression suite.
adb shell cmd connectivity airplane-mode disable
adb shell svc wifi enable
adb shell svc data enable
sleep 5
adb shell am instrument -w -r com.evertale.tests/com.evertale.library.EverTaleOnlineTests | tee tests/output/online-instrumentation.txt
adb exec-out run-as com.evertale.library cat files/verification/online-verification.json > tests/output/online-verification.json
adb exec-out run-as com.evertale.library cat files/verification/online-book.json > tests/output/online-book.json || true
adb exec-out run-as com.evertale.library cat files/verification/online-scene.webp > tests/output/online-scene.webp || true
adb exec-out run-as com.evertale.library cat files/verification/online-book-screen.png > tests/output/online-book-screen.png || true
python3 - <<'PYONLINE'
import json
from pathlib import Path
r=json.loads(Path('tests/output/online-verification.json').read_text())
assert r['passed'],r
assert r['offlinePlayback'] and r['allMediaVerified'] and r['published']
print('LIVE DEFAULT PIPELINE VERIFIED on Android without local configuration or private keys')
PYONLINE
