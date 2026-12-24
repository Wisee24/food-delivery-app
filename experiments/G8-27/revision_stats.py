"""Compare two Git snapshots. Run inside the food-delivery-app Git repository."""
import difflib,subprocess,collections
def git(*args):
    return subprocess.check_output(['git',*args]).decode('utf-8-sig')
def files(rev):
    return git('ls-tree','-r','--name-only',rev,'--','food-delivery-backend/src/test/java').splitlines()
def lines(rev,path):
    return [' '.join(s.split()) for s in git('show',rev+':'+path).splitlines() if s.strip()]
a,b='73d591c','f5e7211'
old=files(a)
new=files(b)
for item in ['SRS','TestPlan','TestCases','UnitTestCases','JUnit','TestReport','DefectList']:
    paths=sorted(set(old+new)) if item=='JUnit' else ['food-delivery-backend/docs/'+item+'.md']
    count=collections.Counter()
    for p in paths:
        x=lines(a,p) if item!='JUnit' or p in old else []
        y=lines(b,p) if item!='JUnit' or p in new else []
        for tag,i,j,k,h in difflib.SequenceMatcher(None,x,y,autojunk=False).get_opcodes():
            count[tag]+=j-i
            if tag=='insert': count['new']+=h-k
    total=sum(count[k] for k in ['equal','replace','delete'])
    print(item,total,*(str(count[k])+' ('+format(count[k]*100/total,'.1f')+'%)' for k in ['equal','replace','delete']))
