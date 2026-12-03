#!/usr/bin/env python3
"""Repeatable native SDK build. No Gradle or app framework downloads required."""
from pathlib import Path
import argparse,hashlib,json,os,secrets,shutil,subprocess,urllib.request,zipfile
ROOT=Path(__file__).resolve().parents[1]
CACHE=Path(os.environ.get('EVERTALE_BUILD_TOOLS','/workspace/scratch/ceeb3ffee69f/tools'))
SDK=Path(os.environ.get('ANDROID_HOME',CACHE/'sdk'))
BT=(SDK/'build-tools/35.0.0') if (SDK/'build-tools/35.0.0/aapt2').is_file() else next((SDK/'build-tools').glob('*/aapt2')).parent if (SDK/'build-tools').exists() else None
PLATFORM=SDK/'platforms/android-35/android.jar' if (SDK/'platforms/android-35/android.jar').is_file() else None

def run(*args):subprocess.run([str(x) for x in args],check=True,cwd=ROOT)
def identity():
 if os.environ.get('EVERTALE_CI_TEST_SIGNING')=='1':
  key=ROOT/'build/ci-test.p12';password=ROOT/'build/ci-test-pass';password.parent.mkdir(parents=True,exist_ok=True);password.write_text('evertale-ci-test-only')
  if not key.exists():run('keytool','-genkeypair','-keystore',key,'-storetype','PKCS12','-storepass:file',password,'-alias','evertale','-keyalg','RSA','-keysize','2048','-validity','10','-dname','CN=EverTale CI TEST ONLY')
  print('CI TEST SIGNING ONLY: this APK is not the owner release identity',flush=True)
  return key,password
 key=ROOT/'private/evertale.p12';password=ROOT/'private/signing-pass';record=ROOT/'signing-identity.json'
 if not key.exists():
  if record.exists():raise RuntimeError('Restore the private EverTale signing kit; refusing to rotate signing identity')
  key.parent.mkdir(exist_ok=True);password.write_text(secrets.token_urlsafe(40));password.chmod(0o600)
  run('keytool','-genkeypair','-keystore',key,'-storetype','PKCS12','-storepass:file',password,'-alias','evertale','-keyalg','RSA','-keysize','3072','-validity','10000','-dname','CN=EverTale Living Library, O=ConQuest')
 cert=subprocess.check_output(['keytool','-exportcert','-keystore',str(key),'-storepass:file',str(password),'-alias','evertale'],stderr=subprocess.DEVNULL)
 sha=hashlib.sha256(cert).hexdigest()
 if record.exists() and json.loads(record.read_text())['certificate_sha256']!=sha:raise RuntimeError('EverTale signing certificate mismatch')
 record.write_text(json.dumps({'alias':'evertale','certificate_sha256':sha,'key_recovery':'EverTale-Signing-Recovery.zip (private; never commit signing material)'},indent=2)+'\n');return key,password

def build(name,src,manifest,assets,res,classpath=None):
 out=ROOT/'build'/name
 if out.exists():shutil.rmtree(out)
 out.mkdir(parents=True);(out/'gen').mkdir();(out/'classes').mkdir();(out/'dex').mkdir()
 command=[BT/'aapt2','link','-I',PLATFORM,'--manifest',manifest,'--min-sdk-version','31','--target-sdk-version','35','--debug-mode','--java',out/'gen','-o',out/'base.apk']
 if assets:command+=['-A',assets]
 if res:run(BT/'aapt2','compile','--dir',res,'-o',out/'resources.zip');command+=[out/'resources.zip']
 run(*command)
 sources=list(src.rglob('*.java'))+list((out/'gen').rglob('*.java'));(out/'sources.txt').write_text('\n'.join(str(p) for p in sources))
 command=['java','-jar',CACHE/'ecj.jar','-8','-encoding','UTF-8','-proc:none','-nowarn','-bootclasspath',str(PLATFORM)+os.pathsep+str(BT/'core-lambda-stubs.jar'),'-d',out/'classes']
 if classpath:command+=['-classpath',classpath]
 run(*command,'@'+str(out/'sources.txt'))
 with zipfile.ZipFile(out/'classes.jar','w') as z:
  for p in (out/'classes').rglob('*.class'):z.write(p,p.relative_to(out/'classes'))
 run(BT/'d8','--lib',PLATFORM,'--min-api','31','--output',out/'dex',out/'classes.jar')
 with zipfile.ZipFile(out/'base.apk','a',zipfile.ZIP_DEFLATED) as z:
  for p in (out/'dex').glob('*.dex'):z.write(p,p.name)
  if name=='app':
   z.write(ROOT/'runtime/classes.dex','classes2.dex')
   for folder in ['lib','assets']:
    for p in (ROOT/'runtime'/folder).rglob('*'):
     if p.is_file():z.write(p,p.relative_to(ROOT/'runtime'))
 run(BT/'zipalign','-f','-P','16','4',out/'base.apk',out/'aligned.apk')
 key,password=identity();destination=ROOT/'dist'/('EverTale-0.2.0.apk' if name=='app' else 'EverTale-Tests.apk');destination.parent.mkdir(exist_ok=True)
 run(BT/'apksigner','sign','--ks',key,'--ks-key-alias','evertale','--ks-pass','file:'+str(password),'--out',destination,out/'aligned.apk')
 run(BT/'apksigner','verify','--verbose',destination);run(BT/'zipalign','-c','-P','16','4',destination)
 (destination.parent/(destination.name+'.sha256')).write_text(hashlib.sha256(destination.read_bytes()).hexdigest()+'  '+destination.name+'\n')
 print('APK='+str(destination),flush=True)
 return out/'classes'
if __name__=='__main__':
 parser=argparse.ArgumentParser();parser.add_argument('--tests',action='store_true');args=parser.parse_args()
 if BT is None or PLATFORM is None:raise RuntimeError('Install SDK API35/build-tools35 and set ANDROID_HOME and EVERTALE_BUILD_TOOLS (ecj.jar)')
 if not (ROOT/'runtime/classes.dex').exists():raise RuntimeError('Run scripts/restore_lilt.py with the recovered Lilt APK first')
 classes=build('app',ROOT/'app/src/main/java',ROOT/'app/src/main/AndroidManifest.xml',ROOT/'app/src/main/assets',ROOT/'app/src/main/res')
 if args.tests:build('tests',ROOT/'tests/android/java',ROOT/'tests/android/AndroidManifest.xml',None,None,str(classes))
