import csv,statistics as st
from pathlib import Path
import sys
for sub in ('','free'):
 with open(Path(sub)/'variation.csv','w',newline='') as out:
  w=csv.writer(out,lineterminator='\n')
  w.writerow(['version','motion','intervals','mean','stdev','meanAbsDelta','peakAbsDelta','peakAtEndFrame','change71to72'])
  for label,root in [('v6',Path(sys.argv[1])/'trio-face-mesh-v6'),('v7',Path('.'))]:
   for m,count in [('turn',96),('mouth',62)]:
    d=[float(r['faceChange']) for r in csv.DictReader(open(root/sub/'frames.csv')) if r['motion']==m and r['faceChange']]
    assert len(d)==count
    a=[abs(x-y) for x,y in zip(d,d[1:])]
    w.writerow([label,m,len(d),round(st.mean(d),6),round(st.pstdev(d),6),round(st.mean(a),6),round(max(a),6),2+a.index(max(a)),d[71] if m=='turn' else ''])
