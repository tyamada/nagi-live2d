import csv,sys,math
from pathlib import Path
def read(d):
 return {(r['pose'],r['view'],r['point']):[float(r[k]) for k in 'xyz'] for r in csv.DictReader(open(d/'xyz.csv'))}
a,b=read(Path(sys.argv[1])),read(Path('.'))
assert len(a)==114432 and a.keys()==b.keys()
with open('shift3d.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('pose view point dx dy dz distance'.split())
 for key,p in a.items():
  pose,v,j=key
  if not pose.startswith(('explain','bow')):assert p==b[key]
  if pose.startswith('explain') and j=='Rwrist':assert p==b[key]
  if j not in ('Rshoulder','Relbow','Rwrist','Rhand','neck','head'):continue
  w.writerow([*key,*[round(y-x,6) for x,y in zip(p,b[key])],round(math.dist(p,b[key]),6)])
for m in ('explain','bow'):
 for j in ('Rshoulder','Relbow','Rwrist','Rhand','neck','head'):
  print(m,j,max(math.dist(a[k],b[k]) for k in a if k[0].startswith(m) and k[2]==j))
