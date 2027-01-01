import csv,sys
from pathlib import Path
src=Path(sys.argv[1])/'trio-face-mesh-v18'
rows=list(csv.reader(open(src/'controls.csv')))
def speeds(sub):return [float(r['faceChange'] or 0) for r in csv.DictReader(open(src/sub/'frames.csv')) if r['motion']=='turn']
s=[.5*x+.5*y for x,y in zip(speeds(''),speeds('free'))]
# Relax the phases adjoining the two extrema, preserving all reference poses.
for i in list(range(18,23))+list(range(25,31))+list(range(68,72))+list(range(73,79))+list(range(90,96)):
 sign=-1 if i<24 or i>72 else 1
 delta=sign*(.055*(s[i+1]-s[i])+.018*(s[i+2]-s[i-1]) if i<95 else .05*(s[i+1]-s[i]))
 if i==22:delta=.098
 if i==21:delta=.135
 if i==25:delta=.088
 if i==26:delta=.08
 if i==93:delta=.175
 r=rows[i+1];angle=float(r[1])+delta
 r[1]=str(round(angle,5));r[5]=str(round(angle/65,5))
for folder in ('','free'):
 with open(Path(folder)/'controls.csv','w',newline='') as f:csv.writer(f,lineterminator='\n').writerows(rows)
