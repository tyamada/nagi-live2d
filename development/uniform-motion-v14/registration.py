import csv,sys,math,statistics as st
from pathlib import Path
def load(d):
 return {(r['pose'],r['view'],r['point']):tuple(float(r[c]) for c in 'xyz') for r in csv.DictReader(open(d/'xyz.csv'))}
old=load(Path(sys.argv[1]))
new=load(Path('.'))
def sub(a,b):return tuple(x-y for x,y in zip(a,b))
assert old.keys()==new.keys()
for k in new:
 if k[0]=='mouth-009':assert old[k]==new[k]
keys=[r['point'] for r in csv.DictReader(open('directions.csv')) if float(r['max3dDeltaFromFront'])>.001]
rows=[]
with open('shared.csv','w',newline='') as f,open('offsets.csv','w',newline='') as g:
 w=csv.writer(f,lineterminator='\n');w.writerow('pose point x y z'.split())
 u=csv.writer(g,lineterminator='\n');u.writerow('pose view point offsetX offsetY offsetZ idleDistance delta13 delta14'.split())
 for (p,v,j),a in new.items():
  if v=='front':w.writerow([p,j,*a])
  if j not in keys:continue
  off=sub(a,new[p,'front',j]);idle=sub(new['mouth-009',v,j],new['mouth-009','front',j])
  prev=sub(old[p,v,j],old[p,'front',j])
  row=[p,v,j,*[round(x,5) for x in off],round(math.hypot(*idle),5),round(math.dist(prev,idle),5),round(math.dist(off,idle),5)]
  rows.append(row);u.writerow(row)
  if j!='Rhand':assert row[-1]==0
print(len(keys),len(rows))
for i in [-2,-1]:
 t=[r[i] for r in rows if r[0].startswith('explain') and r[1] in ['left90','right45'] and r[2]=='Rhand']
 print(st.mean(t),max(t))
a=[r for path in sorted(Path('.').glob('*-cloth.csv')) for r in csv.reader(open(path))]
assert len(a)==248
with open('sleeve.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('pose view boneElbow bend14 boneWrist cuffAnchor14 bendShift3D cuffShift3D'.split());w.writerows(a)
for i in range(2,8):
 t=[float(r[i]) for r in a];print(st.mean(t),max(t))
