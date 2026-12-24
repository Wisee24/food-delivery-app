"""Offline inference and scoring. Python 3.10+. The saved run is never overwritten."""
import csv, json, hashlib, sys, datetime, urllib.request, argparse, time
from pathlib import Path
HERE=Path(__file__).resolve().parent
def read(file):return json.loads((HERE/file).read_text(encoding='utf8'))
def sha(data):return hashlib.sha256(data).hexdigest()
def write(path,obj):path.write_text(json.dumps(obj,indent=2,ensure_ascii=False)+'\n',encoding='utf8')
def verify():
 for f,h in read('sources.json')['input_hashes'].items():
  if sha((HERE/f).read_bytes())!=h:raise ValueError('Input changed: '+f)
def api(route,body=None):
 data=None if body is None else json.dumps(body,ensure_ascii=False).encode('utf8')
 req=urllib.request.Request('http://127.0.0.1:11434/api/'+route,data=data,headers={'Content-Type':'application/json'})
 with urllib.request.urlopen(req,timeout=180) as r:return json.load(r)
def run(path):
 catalog=read('catalog.json');cases=read('cases.json');config=read('settings.json')
 name=config['model']
 models=api('tags')['models']
 selected=next((m for m in models if m['name']==name),None)
 if not selected:raise RuntimeError('Local model missing. Run ollama pull '+name)
 path.mkdir(exist_ok=False)
 prefix=(HERE/'prompt.txt').read_text(encoding='utf8').strip()+'\n'+'\n'.join(k+' | '+v for k,v in catalog.items())+'\n'
 schema={'type':'object','properties':{'links':{'type':'array','items':{'type':'string','enum':list(catalog)},'minItems':0,'maxItems':2}},'required':['links'],'additionalProperties':False}
 write(path/'metadata.json',dict(model=selected,version=api('version'),parameters=config,schema=schema,prefix=prefix,started=datetime.datetime.now().astimezone().isoformat(),script_sha256=sha(Path(__file__).read_bytes())))
 with open(path/'predictions.jsonl','x',encoding='utf8') as out:
  for arm in ['A','B']:
   for j,(k,t) in enumerate(cases.items(),1):
    text='Test title: '+t['title']
    if arm=='B':text+='\nExpected outcome: '+t['expected']
    msg=prefix+text
    res=api('chat',dict(**config,format=schema,messages=[{'role':'user','content':msg}]))
    raw=res['message']['content']
    values=json.loads(raw)['links']
    assert set(values)<=catalog.keys() and len(values)<=2
    obj=dict(arm=arm,case=k,text=text,raw=raw,links=sorted(set(values)),timestamp=res['created_at'],tokens=res.get('eval_count'),duration_ns=res.get('total_duration'))
    out.write(json.dumps(obj,ensure_ascii=False)+'\n');out.flush()
    if j%10==0:print(arm,j,flush=True)
def score(path):
 ref=read('reference.json')
 preds=[json.loads(s) for s in (path/'predictions.jsonl').read_text(encoding='utf8').splitlines()]
 assert len(preds)==100 and {(r['arm'],r['case']) for r in preds}=={(a,k) for a in ['A','B'] for k in ref}
 totals={}
 with open(path/'details.csv','w',encoding='utf-8-sig',newline='') as f:
  wr=csv.writer(f);wr.writerow(['Variant','Case','Reference','Model','TP','FP','FN','Exact'])
  for arm in ['A','B']:
   tp=fp=fn=exact=0
   for r in preds:
    if r['arm']!=arm:continue
    k=r['case'];gold=set(ref[k]);got=set(json.loads(r['raw'])['links']);assert got==set(r['links'])
    t=got&gold;p=got-gold;n=gold-got
    tp+=len(t);fp+=len(p);fn+=len(n);exact+=int(got==gold)
    wr.writerow([arm,k]+[', '.join(sorted(v)) for v in (gold,got,t,p,n)]+[int(got==gold)])
   totals[arm]=dict(TP=tp,FP=fp,FN=fn,precision=tp/(tp+fp) if tp+fp else None,recall=tp/(tp+fn),F1=2*tp/(2*tp+fp+fn),exact=exact,total=len(ref))
 write(path/'scores.json',totals)
 print(json.dumps(totals,indent=2))
if __name__=='__main__':
 a=argparse.ArgumentParser();a.add_argument('--run',action='store_true');args=a.parse_args()
 verify()
 if args.run:
  path=HERE/('replay_'+datetime.datetime.now().strftime('%Y%m%d_%H%M%S'))
  run(path);score(path)
 else:score(HERE/'recorded')

