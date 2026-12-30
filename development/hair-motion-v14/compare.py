import csv,sys,math,statistics
from pathlib import Path
def rows(p):return list(csv.DictReader(open(p)))
d=Path(sys.argv[1])/'hair-motion-v13'
def key(r):return r['pose'],r['view'],r['art']
a={key(r):r for r in rows('outline.csv')}
assert len(a)==400
r0=[]
for r in rows(d/'outline.csv'):
 if float(r['oldCenterPx'])<float(r['newCenterPx']):
  l=a[key(r)]
  r0.append([*key(r),float(r['oldCenterPx']),float(r['newCenterPx']),float(l['oldCenterPx']),float(l['newCenterPx'])])
assert len(r0)==25
with open('regression.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('pose view art published12 published13 paired13 paired14'.split());w.writerows(r0)
print([statistics.mean(c) for c in list(zip(*r0))[3:]],sum(r[-1]<r[3] for r in r0),sum(r[-1]<r[-2] for r in r0))
print([r for r in r0 if r[-1]>=r[3]])
data=rows('curve.csv')
print('left',max(float(r['v14cm']) for r in data if r['view']=='left90' and r['bone']=='B2'),min(float(r['v14cm']) for r in data))
for p in [d,Path('.')]:
 v=rows(p/'verify.csv')
 print([min(float(r[k]) for r in v) for k in list(v[0])[4:12]],*[max(float(r[k]) for r in v if r[k]) for k in list(v[0])[12:]],min(float(r['torsoLowerCm']) for r in rows(p/'body.csv')))
