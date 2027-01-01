import csv
from pathlib import Path
for folder in (Path('.'),Path('free')):
 with (folder/'detail.csv').open() as f:rows=list(csv.DictReader(f))
 with (folder/'luma.csv').open('w',newline='') as out:
  w=csv.writer(out,lineterminator='\n')
  w.writerow(['model','frame','region','meanSignedLumaDelta'])
  for row in rows:
   luma=sum(float(row[c+'Delta'])*v for c,v in zip(['red','green','blue'],[.2126,.7152,.0722]))
   w.writerow([row['model'],row['frame'],row['region'],round(luma,5)])
