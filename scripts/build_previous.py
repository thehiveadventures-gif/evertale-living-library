#!/usr/bin/env python3
"""Build pinned 0.3.0 with the same ephemeral CI key for an actual install-over test."""
import io,os,shutil,subprocess,tarfile
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
BASE='e4e7a5235bb31ba2588f26a6258bd6a3d8fe6441'
if os.environ.get('EVERTALE_CI_TEST_SIGNING')!='1':
    raise RuntimeError('Previous-release rebuild is for CI test signing only')
previous=ROOT/'build/previous-release'
if previous.exists(): shutil.rmtree(previous)
previous.mkdir(parents=True)
archive=subprocess.check_output(['git','archive','--format=tar',BASE],cwd=ROOT)
with tarfile.open(fileobj=io.BytesIO(archive)) as source:
    for member in source:
        target=previous/member.name
        if not target.resolve().is_relative_to(previous.resolve()): raise RuntimeError('Invalid archived path')
        if member.isdir(): target.mkdir(parents=True,exist_ok=True)
        elif member.isfile():
            target.parent.mkdir(parents=True,exist_ok=True)
            with source.extractfile(member) as src,target.open('wb') as dest: shutil.copyfileobj(src,dest)
(previous/'runtime').symlink_to(ROOT/'runtime',target_is_directory=True)
(previous/'build').mkdir(exist_ok=True)
for name in ('ci-test.p12','ci-test-pass'): shutil.copy2(ROOT/'build'/name,previous/'build'/name)
subprocess.run(['python3','scripts/build.py'],cwd=previous,check=True)
print('PREVIOUS RELEASE APK='+str(previous/'dist/EverTale-0.3.0.apk'))
