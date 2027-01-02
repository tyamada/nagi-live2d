import csv,statistics as stats
from pathlib import Path
def read(p):
 return list(csv.DictReader(open(p+'.csv')))
for name in ['frames','intervals']:
 r=read(name)
 for m,n in [('turn',97),('mouth',63)]:
  a=[v for v in r if v['motion']==m]
  k='frame' if name=='frames' else 'endFrame'
  assert [int(v[k]) for v in a]==list(range(int(k=='endFrame'),n))
  print(name,m,len(a))
  for key in ['face','eyes','ears','band']:
   pairs=[(float(v[key+'MAE']),int(v[k])) for v in a]
   print(key,round(stats.mean(t[0] for t in pairs),4),max(pairs))
g=read('gap')
assert len(g)==294
for scale in sorted({v['scale'] for v in g}):
 a=[v for v in g if v['scale']==scale]
 assert len({(v['x'],v['y']) for v in a})==98
 for col in ['original','render','viewerBilinear']:
  assert {(int(v['x']),int(v['y'])) for v in a if v[col]=='true'}=={(254,346),(253,352)}|{(x,351) for x in range(249,255)}
 print(scale,sum(v['nearest']=='true' for v in a))
print(stats.mean(float(read('frames')[i]['bandMAE']) for i in [9,40,56,87]))
