import csv,math,sys,statistics
from pathlib import Path
prev=Path(sys.argv[1])
def rows(p):return list(csv.DictReader(p.open()))
def table(p):return {(r['pose'],r['view']):r for r in rows(p)}
s,t=table(prev/'sleeve.csv'),table(Path('sleeve.csv'))
assert s.keys()==t.keys() and len(t)==248
with open('cloth-change.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow('pose view bend11 bend12 wristAnchor11 wristAnchor12'.split())
 for k,r in t.items():w.writerow([*k,s[k]['bend11'],r['bend12'],s[k]['cuffAnchor11'],r['cuffAnchor12']])
for field in ('bend11','bend12','wristAnchor11','wristAnchor12'):
 a=[float(r[field]) for r in rows(Path('cloth-change.csv'))]
 print(field,statistics.mean(a),max(a))
for key in ['wave','explain','bow','shift','turn','mouth']:
 for folder in [prev,Path('.')]:
  a=[r for r in rows(folder/'steps.csv') if r['pose'].startswith(key)]
  for v in set(r['view'] for r in a):
   b=[r for r in a if r['view']==v]
   assert max(float(r['maxIdleOffset']) for r in [b[0],b[-1]])<.0001
  x=[float(r['deltaStep3D']) for r in a]
  if key in ('explain','bow'):print(key,max(x),math.sqrt(statistics.mean(y*y for y in x)))
for c in ('deltaShift','secondDifference'):
 print(c,max(float(r[c]) for r in rows(Path('fabric.csv'))))
