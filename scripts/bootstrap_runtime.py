#!/usr/bin/env python3
"""Reproduce Lilt from verified upstream releases and the exact preserved voice delta."""
from pathlib import Path
import hashlib,json,os,shutil,subprocess,tarfile,urllib.request,zipfile,zlib
ROOT=Path(__file__).resolve().parents[1];runtime=ROOT/'runtime';cache=ROOT/'build/dependencies';cache.mkdir(parents=True,exist_ok=True)
meta=json.loads((ROOT/'vendor/lilt-runtime.json').read_text())
def download(url,sha,name):
 p=cache/name
 if not p.exists():urllib.request.urlretrieve(url,p)
 if hashlib.sha256(p.read_bytes()).hexdigest()!=sha:raise RuntimeError('Upstream checksum mismatch for '+name)
 return p
archive=download(meta['source_model_url'],meta['model_archive_sha256'],'kitten.tar.bz2')
aar=download(meta['sherpa_url'],meta['sherpa_sha256'],'sherpa.aar')
kotlin=download(meta['kotlin_url'],meta['kotlin_sha256'],'kotlin.jar')
d8=download(meta['d8_url'],meta['d8_sha256'],'r8.jar')
with tarfile.open(archive) as tar:
 members=tar.getmembers();prefix=next(m.name[:-len('/model.int8.onnx')] for m in members if m.name.endswith('/model.int8.onnx'))
 for item in members:
  if not item.isfile() or not item.name.startswith(prefix+'/'):continue
  relative=Path(item.name[len(prefix)+1:])
  if '..' in relative.parts:raise RuntimeError('Unsafe upstream archive')
  if relative.parts[0] not in ['model.int8.onnx','tokens.txt','voices.bin','espeak-ng-data']:continue
  p=runtime/'assets/lilt'/relative;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(tar.extractfile(item).read())
voice=runtime/'assets/lilt/voices.bin';base=voice.read_bytes();patch=(ROOT/'vendor/lilt-voice-patch.zlib').read_bytes()
if hashlib.sha256(base).hexdigest()!=meta['source_voices_sha256'] or hashlib.sha256(patch).hexdigest()!=meta['patch_sha256']:raise RuntimeError('Voice source or patch checksum mismatch')
delta=zlib.decompress(patch)
if len(base)!=len(delta):raise RuntimeError('Voice delta length mismatch')
voice.write_bytes(bytes(a^b for a,b in zip(base,delta)))
if hashlib.sha256(voice.read_bytes()).hexdigest()!=meta['lilt_voices_sha256']:raise RuntimeError('Recreated Lilt voice differs from original')
with zipfile.ZipFile(aar) as z:
 (cache/'sherpa.jar').write_bytes(z.read('classes.jar'))
 for item in z.namelist():
  if item.startswith(('jni/arm64-v8a/','jni/x86_64/')) and item.endswith('.so'):
   p=runtime/'lib'/item[4:];p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(z.read(item))
licenses=runtime/'assets/licenses';licenses.mkdir(parents=True,exist_ok=True)
for p in (ROOT/'licenses').glob('*.txt'):shutil.copy(p,licenses/p.name)
sdk=Path(os.environ.get('ANDROID_HOME','/workspace/scratch/ceeb3ffee69f/tools/sdk'));bt=next((sdk/'build-tools').glob('*/d8')).parent;platform=next((sdk/'platforms').glob('*/android.jar'));dex=cache/'runtime-dex';dex.mkdir(exist_ok=True)
subprocess.run(['java','-Xmx2g','-cp',str(d8),'com.android.tools.r8.D8','--lib',str(platform),'--min-api','31','--output',str(dex),str(cache/'sherpa.jar'),str(kotlin)],check=True)
shutil.copy(dex/'classes.dex',runtime/'classes.dex');print('Lilt runtime recreated from verified upstream bytes; custom voice matches original SHA256')
