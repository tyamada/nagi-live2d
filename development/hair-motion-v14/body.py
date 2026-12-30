from base import *
from verify import check
from collections import defaultdict
src=d/'hair-motion-v11'
low=defaultdict(float)
curves=defaultdict(list)
for r in read(Path('curve.csv')):
 j=int(r['station']);a=curves[r['view'],r['bone'],j]
 assert len(a)==int(r['column'])
 z=float(r['v14cm'])
 low[r["view"],r["bone"],j]=min(low[r["view"],r["bone"],j],float(r["dhCm"]))
 assert (-2 if j in range(1,7) else 0)<=z<=8 and (j in range(1,7) or float(r['dxCm'])==0)
 if j in (0,17):assert z==0
 a.append(z)
assert len(curves)==1440 and all(len(a)==9 for a in curves.values())
# Height shifts only above the torso. Lower width vertices stay behind the original centre sheet.
with gzip.open(src/'wrap.csv.gz','rt') as f:
 for r in csv.DictReader(f):
  i,v,k,j=int(r['frame']),r['view'],r['bone'],int(r['index'])
  if j<=7:assert float(r['heightCm'])+low[v,k,j]>H*1.02+.02
  if j>=7:
   x,y,z=coords(i,[cloth(i,k,v)[j-1]])[0]
   assert abs(float(r['heightCm'])-y)<1e-8 and abs(float(r['xCm'])-x)<1e-8 and abs(float(r['halfWidthCm'])-half(k,j-1))<1e-8
   assert float(r['posteriorCm'])>=z-1e-8
out=writer('body','frame next view bone torsoLowerCm interpolationBoundCm')
count=0
for v in views:
 for k in keys[14:]:
  P=[coords(i,cloth(i,k,v)) for i in range(81)]
  for i,p in enumerate(P):
   for t in range(i,min(i+2,81)):
    g,err=check(p,P[t],k,.1)
    assert g>0 and err<.011
    out.writerow([i,t,v,k,g,err]);count+=1
assert count==12880
