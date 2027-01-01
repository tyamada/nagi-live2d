import csv,sys
from pathlib import Path
src=Path(sys.argv[1])/'trio-face-mesh-v23'
rows=list(csv.reader(open(src/'controls.csv')))
# Ease through the front lock crossing. Keep the F72 and F84 keys fixed.
for f,offset in enumerate((-.015,-.045,0,0,0,-.06,-.095,-.055,-.03),75):
 if offset==0:continue
 r=rows[f+1]
 assert r[0]==f'turn-{f:03d}'
 r[1]=str(round(float(r[1])+offset,5))
 r[5]=str(round(float(r[1])/65,5))
for folder in ('','free'):
 with open(Path(folder)/'controls.csv','w',newline='') as f:csv.writer(f,lineterminator='\n').writerows(rows)
