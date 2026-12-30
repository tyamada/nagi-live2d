import csv,sys
from pathlib import Path
def data(folder):
 return {(r['pose'],r['view'],r['joint']):r for r in csv.DictReader(open(folder/'trajectory.csv')) if (r['pose'].startswith('bow') and r['joint'] in ('head','neck')) or (r['pose'].startswith('explain') and r['joint'] in ('Rhand','Relbow','Rwrist','Rshoulder'))}
a,b=data(Path(sys.argv[1])),data(Path('.'))
assert len(a)==len(b)==4016 and a.keys()==b.keys()
with open('residuals.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow(['pose','seconds','view','joint','major']+[k+s for k in ('position','velocity','acceleration') for s in ('15','16','Change')])
 for p,v,j in sorted(a):
  t=(p,v,j)
  row=[p,round(int(p.split('-')[1])/30,6),v,j,a[t]['keyframe']]
  for k in ('positionErrorPx','velocityErrorPx','accelerationErrorPx'):
   x,y=a[t][k],b[t][k]
   row.extend([x,y,round(float(y)-float(x),5) if x and y else ''])
  w.writerow(row)
