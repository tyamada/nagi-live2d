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
 r.update(v2SHA256=r['sha256'],v2Source=r['source'],source='kept',sheet='',cell='')
 a=None
 if m=='wave' and v=='right45' and f in [39,40,49,69]:a=('hand',7) if f==69 else ('bridge',{39:1,40:2,49:5}[f])
 if m=='explain' and v=='right45':a={30:('offer',0)}.get(f)
 if m=='turn' and f in [60,84]:a='yaw'+str(f),vs.index(v)
 if m=='mouth' and f==20 and v in vs[1:3]+vs[6:]:a='soft',4+(vs[1:3]+vs[6:]).index(v)
 if m=='mouth' and f==28 and v in ['left135','right135']:
  src=base/'full'/('mouth-036-'+v+'.png');r.update(source='hold',sheet='mouth-036',cell=vs.index(v)+1)
 if a:
  n,i=a;src=Path('art')/(n+'-'+vs[i]+'.png');r.update(source='redrawn',sheet=n,cell=i+1)
 assert v!='front' or f!=int(r['referenceFrontFrame']) or r['source']=='kept'
 shutil.copyfile(src,p);r.update(sha256=sha(p))
with open('mapping.csv','w',newline='') as out:
 w=csv.DictWriter(out,fieldnames=rows[0]);w.writeheader();w.writerows(rows)
