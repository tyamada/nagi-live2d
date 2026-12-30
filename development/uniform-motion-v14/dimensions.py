from pathlib import Path
import csv,sys,math,statistics
def rows(p):return list(csv.DictReader(p.open()))
old=Path(sys.argv[1])
names=Path('names.txt').read_text().split()
data=[list(map(float,l.split()[13:])) for l in open('input.txt')]
def get(a,j):
 i=3*names.index(j)
 return a[i:i+3]
ref={'waist':'Lumbar','chest':'Chest','neck':'Neck','head':'Head'}
for s in 'RL':
 for x,y in zip('shoulder elbow wrist hand hip knee ankle toe'.split(),'Shoulder Elbow Wrist Palm Hip Knee Ankle Toe'.split()):
  ref[s+x]=y+'.'+s
with open('dimensions.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow('parent child bodyParent bodyChild bodyIdle uniformIdle uniformMinusBody bodyMin bodyMax'.split())
 for r in rows(Path(sys.argv[2])/'bones.csv'):
  if r['group']!='support':continue
  a,b=r['parent'],r['child']
  v=[math.dist(get(p,ref[a]),get(p,ref[b]))*9 for p in data]
  d=float(r['length'])
  w.writerow([a,b,ref[a],ref[b],*[round(t,5) for t in (v[0],d,d-v[0],min(v),max(v))]])
def load(p):
 return {(r['pose'],r['view'],r['joint']):r for r in rows(p/'trajectory.csv')}
a,b=load(old),load(Path('.'))
assert len(a)==81760 and a.keys()==b.keys()
keys=rows(Path('joints.csv'))
assert len(keys)==15360 and max(abs(float(b[r['pose'],r['view'],r['joint']]['positionErrorPx'])-float(r['v14px'])) for r in keys)<.002
with open('motion-check.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow('motion point field samples mean13 mean14 max13 max14 worst14'.split())
 for m in ('wave','explain','bow','shift','turn','mouth'):
  for j in ref:
   pts=[k for k in b if k[0].startswith(m) and k[2]==j]
   for field in ('positionErrorPx','velocityErrorPx','accelerationErrorPx'):
    t=[k for k in pts if b[k][field]]
    u,v=[[float(d[k][field]) for k in t] for d in (a,b)]
    w.writerow([m,j,field,len(t),round(statistics.mean(u),5),round(statistics.mean(v),5),max(u),max(v),'/'.join(t[v.index(max(v))][:2])])
