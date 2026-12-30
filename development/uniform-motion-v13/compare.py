import csv,math,sys
from pathlib import Path
old=Path(sys.argv[1])
names=Path('names.txt').read_text().split()
raw={a[0]:list(map(float,a[13:])) for a in map(str.split,open('input.txt'))}
views='front left45 left90 left135 back right135 right90 right45'.split()
def load(folder):
 return {(r['pose'],r['view'],r['point']):(float(r['imageX']),float(r['imageY'])) for r in csv.DictReader(open(folder/'xyz.csv'))}
a,b=load(old),load(Path('.'))
out=[]
for (k,v,j),p in a.items():
 if j not in ('waist','Rwrist','Relbow','Rhand','neck','Rhip','head','Rshoulder'):continue
 i=3*names.index(dict(head='Head',Rshoulder='Shoulder.R',waist='Lumbar',Rwrist='Wrist.R',Relbow='Elbow.R',Rhand='Palm.R',neck='Neck',Rhip='Hip.R')[j])
 x,y,z=[(raw[k][h]-raw['wave-000'][h])*1442/169 for h in range(i,i+3)]
 t=-views.index(v)*math.pi/4
 ox,oy=a['mouth-009',v,j]
 target=(ox+x*math.cos(t)-y*math.sin(t),oy-z)
 out.append([k,v,j,round(math.dist(p,target),3),round(math.dist(b[k,v,j],target),3)])
with open('alignment.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('pose view point v12px v13px'.split());w.writerows(out)
for m,j in [('wave','Rwrist'),('explain','Rwrist'),('bow','waist'),('wave','Relbow'),('explain','Relbow'),('bow','neck'),('bow','head'),('bow','Rwrist'),('wave','Rshoulder'),('explain','Rshoulder')]:
 rows=[r for r in out if r[0].startswith(m) and r[2]==j]
 print(max(rows,key=lambda r:r[3]),max(rows,key=lambda r:r[4]),[round(sum(r[i] for r in rows)/len(rows),2) for i in (3,4)])
