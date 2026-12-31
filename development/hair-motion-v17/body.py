from pathlib import Path
import sys,csv,gzip,itertools
exec(Path('build.py').read_text(encoding='utf-8-sig').split('files=[]')[0])
names=marks+['Chest','Lumbar','Pelvis']
with open('relations.csv','w',newline='') as f,open('offsets.csv','w',newline='') as g:
 a=csv.writer(f,lineterminator='\n');a.writerow(['pose','view','bone','point','before','after'])
 z=csv.writer(g,lineterminator='\n');z.writerow('pose view bone node dx dy dz'.split())
 for (id,v,k),grp in itertools.groupby(csv.DictReader(gzip.open('bones.csv.gz','rt')),lambda r:(r['pose'],r['view'],r['bone'])):
  if k not in ('B6','B2') or not id.startswith(('bow','turn')):continue
  m,idx=id.split('-');i=int(idx);p=cache[id,k,v]
  q=[tuple(float(r[x]) for x in 'xyz') for r in grp]
  for name in names:
   t=joint(frames['out'][m][i],name)
   a.writerow([id,v,k,name,near(p,t),near(q,t)])
  for j,(u,h) in enumerate(zip(p,q)):z.writerow([id,v,k,j,*map(lambda x:round(x,7),sub(u,h))])
r=read(Path('relations.csv'))
for name in names:
 a=[x for x in r if x['point']==name]
 print(name,*[round(min(float(x[h]) for x in a),3) for h in ('before','after')])
