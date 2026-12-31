import csv
from pathlib import Path
motions=dict(wave=82,explain=85,bow=81,shift=103,turn=97,mouth=63)
ids=[f'{m}-{i:03}' for m,n in motions.items() for i in range(n)]
with open('audit.csv','w',newline='') as out:
 w=csv.writer(out,lineterminator='\n')
 w.writerow(['view','motion','frames','maxBoneError','maxJointGap','hem','maxStep','at','joint','maxSecondDiff','atFrame','atJoint','idleEndpointError'])
 for view in 'left45 front right45 left135 right90 right135'.split():
  rows=list(csv.reader(open(view+'-steps.csv')))
  assert [r[0] for r in rows]==ids
  for r in rows:
   assert r[1]==view and float(r[2])<1e-6 and float(r[3])<1e-5 and float(r[4])==140
   assert Path(view,r[0]+'.png').stat().st_size>0
  for m,n in motions.items():
   a=[r for r in rows if r[0].startswith(m+'-')]
   b,c=[max(a,key=lambda r:float(r[i])) for i in (5,7)]
   e=max(float(a[i][9]) for i in (0,-1))
   w.writerow([view,m,n,max(float(r[2]) for r in a),max(float(r[3]) for r in a),140,b[5],b[0],b[6],c[7],c[0],c[8],e])
print('verified',6*len(ids))
