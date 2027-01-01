import csv,sys
from pathlib import Path
src=Path(sys.argv[1])/'trio-face-mesh-v27'
# F72 and F76 are fixed. Keep gaze proportional to the turn.
offsets={73:-.009,74:.006,75:.019}
for folder in ('','free'):
 rows=list(csv.reader(open(src/folder/'controls.csv')))
 if folder=='free':
  for f,offset in offsets.items():
   r=rows[f+1]
   assert r[0]==f'turn-{f:03d}'
   r[1]=str(round(float(r[1])+offset,5))
   r[5]=str(round(float(r[1])/65,5))
 with open(Path(folder)/'controls.csv','w',newline='') as f:csv.writer(f,lineterminator='\n').writerows(rows)
