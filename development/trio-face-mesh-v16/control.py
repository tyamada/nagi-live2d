import csv,sys
from pathlib import Path
with open(Path(sys.argv[1])/'trio-face-mesh-v15/controls.csv') as f:rows=list(csv.reader(f))
for frame,offset in [(69,-.035),(70,-.052),(71,-.032),(73,-.045),(74,-.07),(75,-.036)]:
 r=rows[frame+1]
 angle=float(r[1])+offset
 r[1]=str(round(angle,5));r[5]=str(round(angle/65,5))
for folder in ('','free'):
 with open(Path(folder)/'controls.csv','w',newline='') as f:csv.writer(f,lineterminator='\n').writerows(rows)
