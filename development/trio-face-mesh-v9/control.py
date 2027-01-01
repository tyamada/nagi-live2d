from pathlib import Path
import csv,sys
src=Path(sys.argv[1])/'trio-face-mesh-v8'
rows=list(csv.reader(open(src/'controls.csv')))
def speeds(sub):
 return [float(r['faceChange'] or 0) for r in csv.DictReader(open(src/sub/'frames.csv')) if r['motion']=='turn']
speed=[.6*x+.4*y for x,y in zip(speeds(''),speeds('free'))]
for f in range(5,92):
 if f%12==0 or min(abs(f-24),abs(f-72))<=4:continue
 sign=-1 if f<24 or f>72 else 1
 err=(speed[f+1]-speed[f])*.35+(speed[f+2]-speed[f-1])*.11
 a=float(rows[f+1][1])+sign*max(-.075,min(.075,err/3))
 rows[f+1][1]=str(round(a,5))
 rows[f+1][5]=str(round(a/65,5))
for sub in ['','free/']:
 with open(sub+'controls.csv','w',newline='') as out:csv.writer(out,lineterminator='\n').writerows(rows)

# Second pass using the initial v9 render. Keep source poses and F23-24 pinned.
def pilot(sub):
 return [float(r["faceChange"] or 0) for r in csv.DictReader(open(sub+"pilot.csv")) if r["motion"]=="turn"]
measured=[.55*a+.45*b for a,b in zip(pilot(""),pilot("free/"))]
for f in range(3,94):
 if f%12==0 or abs(f-24)<=4 or abs(f-72)<=4:continue
 sign=-1 if f<24 or f>72 else 1
 shift=(measured[f+1]-measured[f])*.097+(measured[f+2]-measured[f-1])*.024
 rows[f+1][1]=str(round(float(rows[f+1][1])+sign*max(-.056,min(.056,shift)),5))
for f,offset in {70:.025,71:-.013,73:-.022,74:.026,75:.029,76:.018}.items():
 rows[f+1][1]=str(round(float(rows[f+1][1])+offset,5))
for f in range(1,96):
 rows[f+1][5]=str(round(float(rows[f+1][1])/65,5))
for sub in ['','free/']:
 with open(sub+'controls.csv','w',newline='') as out:csv.writer(out,lineterminator='\n').writerows(rows)
