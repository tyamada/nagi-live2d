from pathlib import Path
import csv,math,sys
old=Path(sys.argv[1])
names=Path('names.txt').read_text().split()
raw={a[0]:list(map(float,a[13:])) for a in map(str.split,open('input.txt'))}
def xyz(key,point):
 i=names.index(point)*3
 return raw[key][i:i+3]
def pose(key,j):
 return [x-y for x,y in zip(xyz(key,j),xyz('wave-000',j))]
rest={r['point']:[float(r['x']),-float(r['z']),1525-float(r['y'])] for r in csv.DictReader(open('xyz.csv')) if r['pose']=='mouth-009' and r['view']=='front'}
def target(key,j,point):
 return [x+9*y for x,y in zip(rest[j],pose(key,point))]
def steps(folder):
 return {(r['pose'],r['view']):r for r in csv.DictReader(open(folder/'steps.csv'))}
a,b=steps(old),steps(Path('.'))
assert a.keys()==b.keys() and len(a)==4088
length=math.dist(rest['Relbow'],rest['Rwrist'])
with open('continuity.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow('pose view speed15 speed16 delta15 delta16 targetForearm length16 minCombined3DError'.split())
 for (key,v),row in b.items():
  first=a[key,v]
  d=math.dist(target(key,'Relbow','Elbow.R'),target(key,'Rwrist','Wrist.R'))
  w.writerow([key,v,first['step3D'],row['step3D'],first['deltaStep3D'],row['deltaStep3D'],round(d,4),round(length,4),round(abs(d-length),4)])
  if v=='front' and key in ('wave-047','explain-037','wave-028','explain-011'):print(key,d,length,first['deltaStep3D'],row['deltaStep3D'])
for motion in ('wave','explain','bow'):
 for p in (a,b):
  t=[float(r['deltaStep3D']) for (k,v),r in p.items() if k.startswith(motion)]
  print(motion,max(t),sum(x*x for x in t)/len(t))
