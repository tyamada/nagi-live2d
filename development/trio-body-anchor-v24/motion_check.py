from pathlib import Path
import csv,math
from statistics import median
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
def save(p,rows):
 with open(p,'w',newline='') as f:
  w=csv.DictWriter(f,rows[0]);w.writeheader();w.writerows(rows)
t=read('steps.csv')
u=read('../Trio23B/steps.csv')
d=[]
for i,(a,b) in enumerate(zip(u,t,strict=True)):
 assert all(a[k]==b[k] for k in ('view','start','end'))
 z={k:b[k] for k in ['view','start','end']}
 for k in ['rgb','headMove','T1Delta','T2Delta','suitBodyDelta','hairSuitDelta','hairHeadDelta']:
  z[k+'23']=a[k];z[k+'24']=b[k]
 d.append(z)
save('motion-check.csv',d)
seq=[]
for path in ['../Trio23B/poses.csv','poses.csv']:
 prev=vel=None;rows=[]
 for r in read(path):
  if r['kind']=='idle':continue
  pos=tuple(float(r[k]) for k in ['headX','headY'])
  if r['pose'].endswith('-000'):prev=pos;vel=None;continue
  v=tuple(a-b for a,b in zip(pos,prev))
  rows.append((r['view'],r['pose'],math.dist(v,vel) if vel else None))
  vel=v;prev=pos
 seq.append(rows)
for a,b,z in zip(*seq,d,strict=True):
 assert a[:2]==b[:2]==(z['view'],z['end'])
 z['second23']=a[2];z['second24']=b[2]
save('motion-check.csv',d)
for k in ['headMove','rgb','second','hairSuitDelta','T1Delta','T2Delta']:
 for j in ['23','24']:
  c=k+j;r=max(d,key=lambda r:abs(float(r[c] or 0)))
  print(c,r['view'],r['end'],round(float(r[c]),4))
for v in ['right90','left90']:
 print(v,next((r['rgb23'],r['rgb24'],r['headMove24']) for r in d if r['view']==v and r['start']=='bow-033'))
p=read('registration.csv')
for k in ['waistDrift','neckDrift','shoulderRDrift','shoulderLDrift']:
 z=max(p,key=lambda a:float(a[k] or 0));print(k,z['view'],z['pose'],z[k])
for v in ['left90','right90']:
 for r in read('poses.csv'):
  if r['view']==v and r['pose'] in ['bow-040','bow-056']:print(v,r['pose'],r['headDx'],r['midDx'],r['iou'])
