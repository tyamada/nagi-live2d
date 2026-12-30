import math,csv,collections
from pathlib import Path
z=collections.defaultdict(dict)
for r in csv.DictReader(open('xyz.csv')):
 z[r['pose'],r['view']][r['point']]=tuple(float(r[x]) for x in ['x','y','z','imageX','imageY','depth'])
groups=['shirt','skirt','socks','shoes']
import sys
links=list(csv.DictReader(open(Path(sys.argv[1])/'bones.csv')))
with open('segments.csv','w',newline='') as fp:
 w=csv.writer(fp,lineterminator='\n')
 w.writerow(['pose','view','part','child','length3D','projectedPx','depthDelta','screenAngleDeg','guideWidth','guideDepth'])
 for (pose,v),p in z.items():
  assert len(p)==149
  for a in links:
   q=p[a['parent']];r=p[a['child']]
   length=math.dist(q[:3],r[:3]);assert abs(length-float(a['length']))<.00003
   w.writerow([pose,v,a['group'],a['child'],round(length,5),round(math.dist(q[3:5],r[3:5]),3),round(r[5]-q[5],3),round(math.degrees(math.atan2(r[4]-q[4],r[3]-q[3])),2),a['widthGuide'],a['depthGuide']])
diff=collections.defaultdict(float)
for (k,v),ps in z.items():
 for j,q in ps.items():diff[j]=max(diff[j],math.dist(q[:3],z[k,'front'][j][:3]))
print({k:round(v,3) for k,v in diff.items() if v>.001})
with open('directions.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['point','max3dDeltaFromFront']);w.writerows(diff.items())
for m in groups:
 rows=[r for r in csv.DictReader(open('parts.csv')) if r['part']==m]
 print(m,[(min(int(r[k]) for r in rows),max(int(r[k]) for r in rows)) for k in ['width','height']],min(int(r['visible'])/int(r['area']) for r in rows))
