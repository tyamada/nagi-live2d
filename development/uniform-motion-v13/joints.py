import csv,math,sys
from pathlib import Path
from collections import defaultdict
def read(path):return list(csv.DictReader(path.open()))
names=Path('names.txt').read_text().split()
mapping={'waist':'Lumbar','chest':'Chest','neck':'Neck','head':'Head'}
for s in 'RL':
 for j,p in zip('shoulder elbow wrist hand hip knee ankle toe'.split(),'Shoulder Elbow Wrist Palm Hip Knee Ankle Toe'.split()):
  mapping[s+j]=p+'.'+s
raw={a[0]:list(map(float,a[13:])) for a in map(str.split,open('input.txt'))}
def load(d):
 return {(r['pose'],r['view'],r['point']):tuple(float(r[k]) for k in ['imageX','imageY']) for r in read(d/'xyz.csv') if r['point'] in mapping}
a,b=load(Path(sys.argv[1])),load(Path('.'))
assert a.keys()==b.keys() and len(b)==15360
views='front left45 left90 left135 back right135 right90 right45'.split()
with open('joints.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow('pose view joint bodyPoint targetX targetY v12px v13px'.split())
 for (k,v,j),p in b.items():
  ref='Pelvis' if j=='waist' and not k.startswith('bow') else mapping[j]
  i=names.index(ref)*3
  x,y,z=[(raw[k][h]-raw['wave-000'][h])*1442/169 for h in range(i,i+3)]
  t=-views.index(v)*math.pi/4
  ox,oy=b['mouth-009',v,j]
  assert (ox,oy)==a['mouth-009',v,j]
  target=ox+x*math.cos(t)-y*math.sin(t),oy-z
  w.writerow([k,v,j,ref,*[round(c,4) for c in (*target,math.dist(a[k,v,j],target),math.dist(p,target))]])
for m in ['explain','bow']:
 rows=[r for r in read(Path('joints.csv')) if r['pose'].startswith(m)]
 print(m,[(k,sum(float(r[k]) for r in rows)/len(rows),max(float(r[k]) for r in rows)) for k in ('v12px','v13px')])
