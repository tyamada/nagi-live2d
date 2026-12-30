import csv,math
from pathlib import Path
names=Path('names.txt').read_text().split()
raw={a[0]:list(map(float,a[13:])) for a in map(str.split,open('input.txt'))}
def target(k,p,j):
 i=3*names.index(j)
 return [x+(raw[k][i+h]-raw['wave-000'][i+h])*9 for h,x in enumerate(rest[p])]
rest={r['point']:[float(r['x']),-float(r['z']),1525-float(r['y'])] for r in csv.DictReader(open('xyz.csv')) if r['pose']=='mouth-009' and r['view']=='front'}
dirs='front right45 right90 right135 back left135 left90 left45'.split()
rows={(r['pose'],r['view'],r['point']):float(r['v11px']) for r in csv.DictReader(open('alignment.csv'))}
with open('reach.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow('pose view targetProjectedPx maximumProjectedPx lowerBoundCombinedPx measuredCombinedPx'.split())
 for k,v,p in rows:
  if p!='Relbow':continue
  a,b=target(k,p,'Elbow.R'),target(k,'Rwrist','Wrist.R')
  x,y,z=(u-t for u,t in zip(a,b))
  angle=dirs.index(v)*math.pi/4
  scale=1442/169/9
  dist=math.hypot(x*math.cos(angle)-y*math.sin(angle),z)*scale
  limit=math.dist(rest[p],rest['Rwrist'])*scale
  actual=rows[k,v,p]+rows[k,v,'Rwrist']
  assert actual+.004>=dist-limit
  w.writerow([k,v,round(dist,4),round(limit,4),round(max(0,dist-limit),4),round(actual,4)])
