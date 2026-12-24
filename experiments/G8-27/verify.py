"""Check recorded inputs, reconstruct prompts and score from raw responses without overwriting evidence."""
import collections
import hashlib
import json
from pathlib import Path
from tempfile import TemporaryDirectory
import run

def check(ok, message):
    if not ok:
        raise ValueError(message)

def main():
    run.verify()
    catalog=run.read('catalog.json')
    cases=run.read('cases.json')
    gold=run.read('reference.json')
    meta=run.read('recorded/metadata.json')
    check(meta['parameters']==run.read('settings.json'),'settings')
    check(meta['script_sha256']==hashlib.sha256((run.HERE/'run.py').read_bytes()).hexdigest(),'script')
    prefix=(run.HERE/'prompt.txt').read_text(encoding='utf8').strip()+'\n'+'\n'.join(k+' | '+v for k,v in catalog.items())+'\n'
    check(prefix==meta['prefix'],'prompt')
    check(len(catalog)==37 and len(cases)==50 and set(cases)==set(gold),'dataset')
    check(sum(map(len,gold.values()))==51 and set(sum(gold.values(),[]))<=set(catalog),'references')
    data=(run.HERE/'recorded/predictions.jsonl').read_bytes()
    got={}
    for line in data.decode().splitlines():
        x=json.loads(line)
        a,k=x['arm'],x['case']
        text='Test title: '+cases[k]['title']
        if a=='B':
            text+='\nExpected outcome: '+cases[k]['expected']
        pred=json.loads(x['raw'])['links']
        check(x['text']==text and set(pred)==set(x['links']) and len(pred)<=2 and set(pred)<=set(catalog),k)
        check((a,k) not in got,'duplicate')
        got[a,k]=set(pred)
    check(set(got)=={(a,k) for a in 'AB' for k in gold},'incomplete')
    with TemporaryDirectory() as tmp:
        folder=Path(tmp)
        (folder/'predictions.jsonl').write_bytes(data)
        run.score(folder)
        check(json.loads((folder/'scores.json').read_text())==run.read('recorded/scores.json'),'scores')
        check((folder/'details.csv').read_text(encoding='utf-8-sig')==(run.HERE/'recorded/details.csv').read_text(encoding='utf-8-sig'),'details')
    for a in 'AB':
        print(a,'exact / extra only / missing only / extra and missing',
              [sum((bool(got[a,k]-set(gold[k])),bool(set(gold[k])-got[a,k]))==flag for k in gold)
               for flag in [(False,False),(True,False),(False,True),(True,True)]])
    print('Paired exact matches (A,B)',collections.Counter(tuple(got[a,k]==set(gold[k]) for a in 'AB') for k in gold))
    print('Verified 100 recorded responses. No new inference.')
if __name__=='__main__':
    main()
