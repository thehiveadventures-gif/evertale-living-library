#!/usr/bin/env python3
"""Recover the exact licensed runtime from the owner's original Lilt APK. Never copy its key."""
from pathlib import Path
import argparse,hashlib,json,zipfile
parser=argparse.ArgumentParser();parser.add_argument('apk',type=Path);args=parser.parse_args();root=Path(__file__).resolve().parents[1];runtime=root/'runtime'
with zipfile.ZipFile(args.apk) as z:
 for name in z.namelist():
  if name.startswith(('assets/lilt/','assets/licenses/','lib/arm64-v8a/','lib/x86_64/')) or name=='classes.dex':
   if not name.endswith('/'):z.extract(name,runtime)
print('Recovered Lilt runtime to',runtime)
print('Source APK SHA256:',hashlib.sha256(args.apk.read_bytes()).hexdigest())
