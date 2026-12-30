from pathlib import Path
import csv,sys,hashlib,shutil
base=Path(sys.argv[1])
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
rows=list(csv.DictReader(open(base/'mapping.csv')))
vs=[r['view'] for r in rows[:8]]
for r in rows:
 m,f,v=r['motion'],int(r['frame']),r['view']
 p=Path(r['file']);src=base/p
 assert sha(src)==r['sha256']
 r.update(v5SHA256=r['sha256'],v5Source=r['source'],source='kept',sheet='',cell='')
 a=None
 side=vs[1:3]+vs[6:]
 if m=='wave' and v=='left135':a={45:('armfix',1),46:('armfix',2)}.get(f)
 if m=='explain' and v=='right45' and f==29:a='flow',5
 if m=='turn' and v in side and f in [23,72]:
  j=side.index(v)
  a=('tleft',vs.index(v)) if f==23 and j in [0,1,3] else ('rotate',j+4*(f==72))
 if m=='mouth' and f in [45,48,53] and v in side:a={45:'quiet',48:'closed',53:'shut'}[f],4+side.index(v)
 if a:
  n,i=a;src=Path('art')/(n+'-'+vs[i]+'.png');r.update(source='alternate' if n in ['flow','tleft'] else 'redrawn',sheet=n,cell=i+1)
 assert v!='front' or f!=int(r['referenceFrontFrame']) or r['source']=='kept'
 shutil.copyfile(src,p);r.update(sha256=sha(p))
with open('mapping.csv','w',newline='') as out:
 w=csv.DictWriter(out,fieldnames=rows[0]);w.writeheader();w.writerows(rows)
