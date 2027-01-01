import csv,sys
from pathlib import Path
with open(Path(sys.argv[1])/'trio-face-mesh-v16/controls.csv') as f:rows=list(csv.reader(f))
import math
for frame in range(49,69):
 t=(frame-60)/(12 if frame<60 else 9)
 offset=.45*math.cos(t*math.pi/2)**2
 r=rows[frame+1]
 angle=float(r[1])+offset
 r[1]=str(round(angle,5));r[5]=str(round(angle/65,5))
for folder in ('','free'):
 with open(Path(folder)/'controls.csv','w',newline='') as f:csv.writer(f,lineterminator='\n').writerows(rows)
