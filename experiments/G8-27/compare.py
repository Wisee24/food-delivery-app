"""Windows + Excel. Run python compare.py path_to_completed_review.xlsx"""
import json,sys,csv
from pathlib import Path
import win32com.client as com
here=Path(__file__).resolve().parent
ref=json.loads((here/'reference.json').read_text('utf8'))
catalog=json.loads((here/'catalog.json').read_text('utf8'))
p=Path(sys.argv[1]).resolve()
if p.suffix.lower()!='.xlsx':raise ValueError('Use .xlsx')
app=com.DispatchEx('Excel.Application')
app.Visible=False
app.AutomationSecurity=3
try:
 b=app.Workbooks.Open(str(p),UpdateLinks=0,ReadOnly=True)
 s=b.Sheets('Gan_nhan')
 info=s.Range('B4:C4').Value[0]
 rows=s.Range('A6:F55').Value
 b.Close(False)
finally:app.Quit()
if not all(info):sys.exit('Điền người duyệt và ngày tại B4 và C4.')
out=[]
for key,title,expected,a,b,note in rows:
 ids=[str(x).strip().upper() for x in (a,b) if x]
 if key not in ref or not ids or len(set(ids))!=len(ids) or set(ids)-catalog.keys() or not note:sys.exit(f'{key} • Kiểm tra mã ca, ID yêu cầu và lý do.')
 gold=set(ref[key]);got=set(ids)
 out.append([key,', '.join(sorted(gold)),', '.join(ids),', '.join(sorted(got-gold)),', '.join(sorted(gold-got)),int(gold==got),note,*info])
if {r[0] for r in out}!=ref.keys():sys.exit('Kiểm tra mã ca trùng hoặc thiếu.')
file=p.with_name(p.stem+'_doi_chieu.csv')
with file.open('x',encoding='utf-8-sig',newline='') as f:
 w=csv.writer(f);w.writerow(['Ca','RTM','Người duyệt chọn','Ngoài RTM','Bỏ sót','Khớp bộ','Lý do','Người duyệt','Ngày'])
 w.writerows(out)
print(sum(r[5] for r in out),'/ 50',file)
