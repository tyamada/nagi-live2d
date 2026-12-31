import csv,sys,hashlib
from pathlib import Path
D=Path(sys.argv[1])
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
rows=read(D/'hair-imagegen-v21/manifest.csv')
for a in rows:
 if not a['file'].startswith('../'):a['file']='../hair-imagegen-v21/'+a['file']
 a['v21']=a['file']
for r in read('delta.csv'):
 a=rows[int(r['id'])-1];p=Path(r['id']+'.png')
 assert a['pose']==r['pose'] and a['part']==r['part'] and a['view']==r['view']
 a.update(file=p.name,sha256=hashlib.sha256(p.read_bytes()).hexdigest())
 for k in ['top','bottom','left','right','pixels']:a[k]=r[k]
with open('manifest.csv','w',newline='',encoding='utf8') as f:
 w=csv.DictWriter(f,rows[0].keys(),lineterminator='\n');w.writeheader();w.writerows(rows)
