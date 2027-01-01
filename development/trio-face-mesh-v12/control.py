import csv,sys
from pathlib import Path
src=Path(sys.argv[1])/'trio-face-mesh-v11'
rows=list(csv.reader(open(src/'controls.csv')))
def speeds(sub):
 return [float(r['faceChange'] or 0) for r in csv.DictReader(open(src/sub/'frames.csv')) if r['motion']=='turn']
a,b=speeds(''),speeds('free')
s=[.55*x+.45*y for x,y in zip(a,b)]
for i in range(4,93):
 if i%12==0 or 19<=i<=29 or 67<=i<=84:continue
 sign=-1 if i<24 or i>72 else 1
 adjust=(s[i+1]-s[i])*.102+(s[i+2]-s[i-1])*.024
 r=rows[i+1]
 angle=float(r[1])+sign*min(.045,max(-.045,adjust))
 r[1]=str(round(angle,5));r[5]=str(round(angle/65,5))
def pilot(sub):
 return [float(r['faceChange'] or 0) for r in csv.DictReader(open(sub+'pilot.csv')) if r['motion']=='turn']
s=[.35*x+.65*y for x,y in zip(pilot(''),pilot('free/'))]
for i in range(5,91):
 if i%12==0 or 19<=i<=29 or 67<=i<=84:continue
 sign=-1 if i<24 or i>72 else 1
 adjust=(s[i+1]-s[i])*.105+(s[i+2]-s[i-1])*.025
 if 32<=i<=59:adjust*=.62
 r=rows[i+1]
 angle=float(r[1])+sign*min(.055,max(-.055,adjust))
 r[1]=str(round(angle,5));r[5]=str(round(angle/65,5))
for i,delta in [(26,.066),(27,-.022),(22,.022),(74,-.007),(1,-.04),(2,-.345),(3,-.22),(4,-.08),(92,.08),(93,.22),(94,.39),(95,.025)]:
 r=rows[i+1]
 angle=float(r[1])+delta
 r[1]=str(round(angle,5));r[5]=str(round(angle/65,5))
for sub in ['','free/']:
 with open(sub+'controls.csv','w',newline='') as out:csv.writer(out,lineterminator='\n').writerows(rows)
