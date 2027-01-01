from pathlib import Path
import csv,sys,statistics as st
d=Path(sys.argv[1])
def rows(p):return list(csv.DictReader(open(p,encoding="utf-8-sig")))
old=rows(d/'trio-body-anchor-audit-v1/matches.csv')
new=rows('matches.csv')
bind=rows('bindings.csv')
rev=rows('review.csv')
prior=rows(d/'trio-body-anchor-v2/review.csv')
data=rows('probe.csv')
original=rows(d/'trio-body-anchor-audit-v1/probe.csv')
for a in [old,new,bind,rev,prior,data,original]:
 assert len(a)==511 and [r['pose'] for r in a]==[r['pose'] for r in old]
assert all(x[k]==y[k] for x,y in zip(data,original) for k in ['headX','headY','pelvisX','pelvisY','collarX','collarY','skinLeft','skinRight','crown','bodyWaistX','bodyWaistY'])
for k in ['bandRuns','bandContact','collarContact','shoulderRdx','shoulderLdx','shoulderRdy','shoulderLdy','beltDx','knotDy']:
 v=[float(r[k]) for r in bind]
 print(k,min(v),max(v))
for k in ['elbowV2','wristV2']:
 print(k,sum(int(r[k]) for r in prior),sum(int(r[k]) for r in rev))
for k in ['beltBodyDx','beltBodyDy','knotCollarDy']:
 for a in [old,new]:
  x=max(a,key=lambda y:abs(float(y[k])))
  print(k,x['pose'],x[k])
for i in [263,276,316,333,207]:
 print(old[i]['pose'],[(old[i][k],new[i][k]) for k in ['beltBodyDx','beltBodyDy','knotCollarDy']])
keys='beltTop hem torsoHeight skirtHeight skirtWidth waistX'.split()
def avg(v):return round(st.mean(abs(float(x)) for x in v),3)
steps=[]
with open('summary.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow(['motion','frames','exact','links']+[k+v for k in keys for v in ('V2','V3')])
 for mo in [x['motion'] for x in rows('motions.csv')]+['all']:
  frames=[i for i,x in enumerate(old) if mo=='all' or x['pose'].startswith(mo+'-')]
  exact=[i for i in frames if old[i]['frameOffset']=='0']
  w.writerow([mo,len(frames),len(exact),len(frames)-(6 if mo=='all' else 1)]+[avg(a[i]['delta_'+k] for i in exact) for k in keys for a in (old,new)])
  if mo=='all':break
  for i,j in zip(exact,exact[1:]):
   steps.append([old[i]['pose'],old[j]['pose'],j-i]+[round(float(a[j]['delta_'+k])-float(a[i]['delta_'+k]),3) for k in keys for a in (old,new)])
assert len(steps)==90
with open('reference-steps.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow(['from','to','frames']+[k+v for k in keys for v in ('V2','V3')]);w.writerows(steps)
print('reference steps',*[avg(x[i] for x in steps) for i in range(3,15)])
print(Path('summary.csv').read_text())
