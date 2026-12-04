#!/usr/bin/env python3
"""Opt-in anonymous, text-only opening/continuation trial. Resumable; never an asset/offline test."""
from pathlib import Path
import argparse, json, os, subprocess, time, urllib.error, urllib.request

ROOT=Path(__file__).resolve().parents[1]
TOOLS=Path(os.environ.get('EVERTALE_BUILD_TOOLS','/workspace/scratch/ceeb3ffee69f/tools'))
SDK=Path(os.environ.get('ANDROID_HOME',TOOLS/'sdk'))
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('--output',type=Path,default=ROOT/'tests/output/writing-live')
parser.add_argument('--max-wait',type=int,default=600)
args=parser.parse_args();out=args.output.resolve();out.mkdir(parents=True,exist_ok=True)
classpath=os.pathsep.join(map(str,[ROOT/'build/host-author',ROOT/'build/app/classes',ROOT/'build/dependencies/json-20240303.jar',SDK/'platforms/android-35/android.jar']))
subprocess.run(['java','-jar',str(TOOLS/'ecj.jar'),'-8','-encoding','UTF-8','-proc:none','-nowarn','-bootclasspath',str(SDK/'platforms/android-35/android.jar'),'-classpath',classpath,'-d',str(ROOT/'build/host-author'),str(ROOT/'tests/host/com/evertale/library/WritingLiveFixtures.java')],check=True)
def fixture(*values):subprocess.run(['java','-cp',classpath,'com.evertale.library.WritingLiveFixtures',*map(str,values)],check=True)
def save(path,value):
    temporary=path.with_suffix('.tmp');temporary.write_text(json.dumps(value,indent=2,ensure_ascii=False));temporary.replace(path)
def api(url,body=None):
    data=None if body is None else json.dumps(body).encode()
    req=urllib.request.Request(url,data=data,headers={'Content-Type':'application/json','Accept':'application/json','apikey':'0000000000','User-Agent':'EverTale/0.4.2','Client-Agent':'EverTale:0.4.2:https://github.com/thehiveadventures-gif/evertale-living-library'})
    with urllib.request.urlopen(req,timeout=40) as response:return json.load(response)
cards=out/'model-cards.json'
if not cards.exists():save(cards,api('https://oai.aihorde.net/v1/models'))
reports=[]
for stage in ('opening','continuation'):
    prefix=out/stage;request_path=out/(stage+'-request.json');journal=out/(stage+'-journal.json');result_path=out/(stage+'-generation.json')
    if not request_path.exists():fixture('request',cards,stage,ROOT/'app/src/main/assets/writing-styles.json' if stage=='opening' else out/'opening-context-fixture.json',prefix)
    request=json.loads(request_path.read_text());state=json.loads(journal.read_text()) if journal.exists() else {'stage':stage,'startedAt':time.time(),'models':request['models'],'textOnly':True}
    if not result_path.exists():
        if not state.get('id'):
            if state.get('submitting'):raise RuntimeError('Submission receipt was interrupted; refusing to blindly duplicate an unknown request. Preserve this checkpoint for review.')
            for attempt in range(6):
                state['submitting']=True;save(journal,state)
                try:receipt=api('https://aihorde.net/api/v2/generate/chat/async',request)
                except urllib.error.HTTPError as error:
                    state.pop('submitting',None);state['httpError']=error.code;save(journal,state)
                    if error.code in (429,503) and attempt<5:time.sleep(10);continue
                    raise
                state['id']=receipt['id'];state['receipt']=receipt;state.pop('submitting',None);save(journal,state);break
        print(stage+': request accepted; models='+', '.join(state['models']),flush=True)
        deadline=time.monotonic()+args.max_wait;last_print=0
        while time.monotonic()<deadline:
            try:status=api('https://aihorde.net/api/v2/generate/chat/status/'+state['id'])
            except (urllib.error.URLError,TimeoutError) as error:
                state['pollError']=str(error);save(journal,state);print(stage+': status temporarily unavailable; receipt retained',flush=True);time.sleep(5);continue
            save(out/(stage+'-last-status.json'),status)
            if status.get('faulted'):raise RuntimeError(stage+': provider faulted; checkpoint retained')
            if status.get('done'):
                generations=status.get('generations',[])
                if not generations:raise RuntimeError(stage+': no generation returned')
                generation=generations[0];save(result_path,generation);state['finishedAt']=time.time();save(journal,state)
                if generation.get('censored') or generation.get('state','ok')!='ok':raise RuntimeError(stage+': declined or incomplete generation; retained for review')
                break
            if time.monotonic()-last_print>=25:
                print(stage+': '+json.dumps({k:status.get(k) for k in ('processing','waiting','wait_time','queue_position','is_possible')}),flush=True);last_print=time.monotonic()
            time.sleep(5)
        if not result_path.exists():raise RuntimeError(stage+': queue deadline reached; rerun resumes the same receipt')
    fixture('accept',out/(stage+'-book-before.json'),result_path,prefix)
    accepted=json.loads((out/(stage+'-accepted.json')).read_text());generation=json.loads(result_path.read_text());prose='\n\n'.join(s['text'] for s in accepted['scenes']);(out/(stage+'-prose.txt')).write_text(prose)
    report={'stage':stage,'model':generation.get('model'),'id':state.get('id'),'words':len(prose.split()),'segments':len(accepted['scenes']),'contractVersion':accepted['writingWorkflow']['version'],'handoffSaved':isinstance(accepted.get('continuityAfter'),dict),'productionValidationPassed':True,'elapsedSeconds':round(state.get('finishedAt',time.time())-state['startedAt'],1)};reports.append(report);print(json.dumps(report),flush=True)
save(out/'trial-report.json',{'textOnly':True,'syntheticFixtures':True,'androidPublicationOrAssetVerification':False,'literaryQualityMustBeReviewedSeparately':True,'results':reports})
