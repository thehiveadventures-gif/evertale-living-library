#!/usr/bin/env python3
"""Focused host regressions against compiled production classes; optional live model discovery."""
from pathlib import Path
import argparse, hashlib, json, os, subprocess, urllib.request

ROOT=Path(__file__).resolve().parents[1]
TOOLS=Path(os.environ.get('EVERTALE_BUILD_TOOLS','/workspace/scratch/ceeb3ffee69f/tools'))
SDK=Path(os.environ.get('ANDROID_HOME',TOOLS/'sdk'))
parser=argparse.ArgumentParser();parser.add_argument('--live-request',action='store_true');args=parser.parse_args()
jar=ROOT/'build/dependencies/json-20240303.jar';jar.parent.mkdir(parents=True,exist_ok=True)
if not jar.exists():urllib.request.urlretrieve('https://repo.maven.apache.org/maven2/org/json/json/20240303/json-20240303.jar',jar)
if hashlib.sha256(jar.read_bytes()).hexdigest()!='3cf6cd6892e32e2b4c1c39e0f52f5248a2f5b37646fdfbb79a66b46b618414ed':raise RuntimeError('Host JSON dependency checksum mismatch')
platform=SDK/'platforms/android-35/android.jar';classes=ROOT/'build/host-author';classes.mkdir(parents=True,exist_ok=True)
classpath=os.pathsep.join([str(ROOT/'build/app/classes'),str(jar)])
subprocess.run(['java','-jar',str(TOOLS/'ecj.jar'),'-8','-encoding','UTF-8','-proc:none','-nowarn','-bootclasspath',str(platform),'-classpath',classpath,'-d',str(classes),str(ROOT/'tests/host/com/evertale/library/AuthorWorkflowHostChecks.java')],check=True)
out=ROOT/'tests/output';out.mkdir(exist_ok=True)
command=['java','-cp',os.pathsep.join([str(classes),classpath,str(platform)]),'com.evertale.library.AuthorWorkflowHostChecks',str(ROOT/'app/src/main/assets/writing-styles.json'),str(out/'author-host-checks.json'),str(out/('author-live-request.json' if args.live_request else 'author-fixture-request.json'))]
if args.live_request:
    request=urllib.request.Request('https://oai.aihorde.net/v1/models',headers={'apikey':'0000000000','Authorization':'Bearer 0000000000','Client-Agent':'EverTale:0.4.3:https://github.com/thehiveadventures-gif/evertale-living-library','User-Agent':'EverTale/0.4.3'})
    with urllib.request.urlopen(request,timeout=30) as response:cards=json.load(response)
    target=out/'live-model-cards.json';target.write_text(json.dumps(cards));command.append(str(target))
subprocess.run(command,check=True)
