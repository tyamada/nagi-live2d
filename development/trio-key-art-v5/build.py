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
 r.update(v4SHA256=r['sha256'],v4Source=r['source'],source='kept',sheet='',cell='')
 a=None
 if m=='wave' and v=='right45':a={34:('balance',6),50:('rise',7)}.get(f)
 if m=='explain' and v=='right45':a={28:('flow',3),29:('flow',4),30:('match',6)}.get(f)
 if m=='turn' and f==84 and v=='left45':a='look',0
 if m=='mouth' and f in [28,36] and v in vs[1:3]+vs[6:]:a='vowel',4+(vs[1:3]+vs[6:]).index(v)
 if a:
  n,i=a;src=Path('art')/(n+'-'+vs[i]+'.png');r.update(source='alternate' if n=='rise' else 'redrawn',sheet=n,cell=i+1)
 assert v!='front' or f!=int(r['referenceFrontFrame']) or r['source']=='kept'
 shutil.copyfile(src,p);r.update(sha256=sha(p))
with open('mapping.csv','w',newline='') as out:
 w=csv.DictWriter(out,fieldnames=rows[0]);w.writeheader();w.writerows(rows)
