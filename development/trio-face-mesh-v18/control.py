import csv,sys
from pathlib import Path
src=Path(sys.argv[1])/'trio-face-mesh-v17'
rows=list(csv.reader(open(src/'controls.csv')))
def speeds(sub):return [float(r['faceChange'] or 0) for r in csv.DictReader(open(src/sub/'frames.csv')) if r['motion']=='turn']
s=[.5*x+.5*y for x,y in zip(speeds(''),speeds('free'))]
for i in range(49,68):
 if i==60:continue
 delta=.10*(s[i+1]-s[i])+.025*(s[i+2]-s[i-1])
 r=rows[i+1];angle=float(r[1])+max(-.05,min(.05,delta))
 r[1]=str(round(angle,5));r[5]=str(round(angle/65,5))
for folder in ('','free'):
 with open(Path(folder)/'controls.csv','w',newline='') as f:csv.writer(f,lineterminator='\n').writerows(rows)
