import sys
import csv,statistics as st
from pathlib import Path
def read(p):
 with open(p,encoding='utf8') as f:return list(csv.DictReader(f))
for name,start in [('frames',0),('intervals',1)]:
 rows=read(name+'.csv')
 old=Path(sys.argv[1] if len(sys.argv)>1 else '../trio-face-mesh-v55-check-v2')/(name+'.csv')

 base={(r['motion'],int(r['endFrame' if start else 'frame'])):r for r in read(old)}
 for m,n in [('turn',97),('mouth',63)]:
  for key in ['face','eyes','ears']:
   a=[r for r in rows if r['motion']==m and r['region']==key]
   assert [int(r['endFrame']) for r in a]==list(range(start,n))
   for r in a:
    b=base[m,int(r['endFrame'])]
    assert b[key+'Pixels']==r['pixels'] and b[key+'MAE']==r['v2']
   print(name,m,key,*[round(st.mean(float(r[k]) for r in a),4) for k in ('v2','v3')],sum(float(r['v3'])>float(r['v2']) for r in a),max((float(r['v3']),r['endFrame']) for r in a))
g=read('gap.csv')
assert len(g)==294
for s in ['1.533','2.166','3.066']:
 rows=[r for r in g if r['scale']==s]
 assert len({(r['x'],r['y']) for r in rows})==98
 for key in ['original','viewer','custom']:
  assert {(int(r['x']),int(r['y'])) for r in rows if r[key]=='true'}=={(254,346),(253,352)}|{(x,351) for x in range(249,255)}
 print(s,'8 matches')
