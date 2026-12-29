from pathlib import Path
import csv,json
from statistics import mean
old=Path('../hair-skeleton-v10')
def read(f):return list(csv.DictReader(open(f)))
locks=read('../hair-model-v60/locks.csv')
order={}
with open('order.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['view','lock','index'])
 for x in locks:
  if x['lock'][0]=='B':
   v=x['view'];k=x['lock'];order.setdefault(v,[]).append(k)
   w.writerow([v,k,len(order[v])])
a=read(old/'fit.csv');b=read('fit.csv')
for v in order:
 print(v,*[round(mean(float(r[col]) for r in b if r['view']==v),2) for col in ('centerMAE','widthMAE','edgeMAE','tipError')])
with open('difference.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');cols=['projectedLength','centerMAE','widthMAE','edgeMAE','tipError','hiddenCenterMAE']
 w.writerow(['view','lock']+[k+v for k in cols for v in ('10','11')])
 for r in b:
  z=next(x for x in a if (x['view'],x['lock'])==(r['view'],r['lock']))
  w.writerow([r['view'],r['lock']]+[t[k] for k in cols for t in (z,r)])
for g in 'FSLB':
 print(g,*[round(mean(float(r[col]) for r in b if r['lock'][0]==g),2) for col in ('centerMAE','widthMAE','edgeMAE','tipError')])
t=read('overlap.csv')
for v in ['left90','right90','all']:
 r=[x for x in t if (v=='all' or x['view']==v) and x['nearer'][0]==x['farther'][0]=='B']
 print(v,sum(int(x['observedPixels']) for x in r),sum(int(x['reversed']) for x in r),sum(int(x['observedPixels']) for x in r if order[x['view']].index(x['nearer'])<order[x['view']].index(x['farther'])))
print('depth reversed',sum(int(x['reversed']) for x in t))