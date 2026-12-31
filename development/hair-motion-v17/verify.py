import sys,gzip,csv,math,json,itertools
from pathlib import Path
D=Path(sys.argv[1])
def rows(p):return csv.DictReader(open(p,encoding='utf-8-sig'))
def bones(p):return csv.DictReader(gzip.open(p,'rt'))
def key(r):return r['pose'],r['view'],r['bone']
def xyz(r):return tuple(float(r[a]) for a in 'xyz')
A=D/'hair-imagegen-v22'
old={}
ids={r['pose'] for r in rows(A/'manifest.csv')}
for r in bones(D/'hair-motion-v16/bones.csv.gz'):
 if r['pose'] in ids:old.setdefault(key(r),[]).append(xyz(r))
assert len(old)==18624
l={r['bone']:float(r['rest_mm']) for r in rows(D/'hair-skeleton-v24/length-check.csv')}
masks={}
for r in rows(A/'images.csv'):
 if r['part']=='back':
  masks[r['pose'],r['view']]={int(y):[tuple(map(int,p.split(':'))) for p in z.split('/')] for line in r['scan'].split('|') if line for y,z in [line.split('=')]}
assert len(masks)==776
def hits(p,c,t):
 a,b=anchor
 h=n=0
 for x,y,z in p:
  row=mask.get(round((y-b)*320/1432))
  if not row:continue
  n+=1;u=round((x*c-z*t-a)*320/1432)
  h+=any(j<=u<j+w for j,w in row)
 return h,n
views='front left45 left90 left135 back right135 right90 right45'.split()
angles=[j*math.pi/4 for j in range(8)]
err=0;changes=0;count=0;tags=set()
with open('reference.csv','w',newline='') as f,open('bind.csv','w',newline='') as g:
 w=csv.writer(f,lineterminator='\n');w.writerow('pose view bone oldInside oldRows newInside newRows'.split())
 b=csv.writer(g,lineterminator='\n');b.writerow('pose view bone node dx dy dz'.split())
 for tag,group in itertools.groupby(bones('bones.csv.gz'),key):
  if tag not in old:continue
  assert tag not in tags;tags.add(tag)
  p,v,k=tag;src=old[tag];q=list(map(xyz,group));assert len(q)==len(src)==17
  assert math.dist(src[0],q[0])<1e-6
  for j,(x,y) in enumerate(zip(q,q[1:]),1):
   err=max(err,abs(math.dist(x,y)*1690/1432-l[f'{k}_{j:02}']))
  change=max(map(math.dist,q,src))
  if change>1e-6:
   assert k in ['B6','B2'] and p.startswith(('turn','bow'))
   changes+=1
   for j,(x,y) in enumerate(zip(src,q)):b.writerow([p,v,k,j,*[round(a-u,7) for a,u in zip(x,y)]])
  if k in ['B6','B2']:
   c=math.cos(angles[views.index(v)]);t=math.sin(angles[views.index(v)])
   roots=[old[p,v,h][0] for h in ['B5','B6','F3','F4']]
   anchor=sum(x*c-z*t for x,y,z in roots)/4,min(y for x,y,z in roots)
   mask=masks[p,v]
   w.writerow([p,v,k,*hits(src,c,t),*hits(q,c,t)])
assert len(tags)==len(old) and err<.00001
print('changed',changes,'mm',err)
for k in ['B2','B6']:
 a=[r for r in rows('reference.csv') if r['bone']==k and r['pose'].startswith(('turn','bow'))]
 print(k,[sum(int(r[h]) for r in a) for h in ['oldInside','oldRows','newInside','newRows']],sum(int(r['oldInside'])>int(r['newInside']) for r in a))
for p,k,j,v,u in [('turn-024','B2',9,'left45','back'),('bow-028','B6',6,'back','right90'),('turn-072','B6',16,'back','right90')]:
 a={r['view']:xyz(r) for r in bones('bones.csv.gz') if r['pose']==p and r['bone']==k and int(r['node'])==j}
 print(p,math.dist(old[p,v,k][j],old[p,u,k][j]),math.dist(a[v],a[u]))
