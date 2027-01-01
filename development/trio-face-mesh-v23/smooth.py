import csv
from pathlib import Path
for prefix in ('','free/'):
 cols=['motion','version','maxStep','peakChange','meanChange','meanAbsChangeDifference','peakAbsChangeDifference']
 with open(prefix+'smooth.csv','w',newline='') as out:
  w=csv.writer(out,lineterminator='\n');w.writerow(cols)
  for motion in ['turn','mouth']:
   for ver,root in [('v22',Path(__import__('sys').argv[1])/'trio-face-mesh-v22'),('v23',Path('.'))]:
    rows=[r for r in csv.DictReader(open(root/prefix/'frames.csv')) if r['motion']==motion and r['faceChange']]
    d=[float(r['faceChange']) for r in rows]
    delta=[abs(x-y) for x,y in zip(d,d[1:])]
    w.writerow([motion,ver,max(float(r['maxVertexStep']) for r in rows),max(d),round(sum(d)/len(d),5),round(sum(delta)/len(delta),5),max(delta)])
