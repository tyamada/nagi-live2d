from pathlib import Path
import statistics as st, csv, sys, math, struct, hashlib
d=Path(sys.argv[1])
def read(p):
 with open(p,encoding='utf-8-sig') as f:return list(csv.DictReader(f))
def write(p,rows):
 with open(p,'w',newline='',encoding='utf8') as f:
  w=csv.DictWriter(f,rows[0]);w.writeheader();w.writerows(rows)
r=read(d/'trio-body-anchor-v28/landmarks.csv')
samples=[]
for i in range(0,len(r),4):
 q=r[i:i+4]
 if not q[0]['err28pct']:continue
 for p in q[1:]:
  if not p['err28pct']:continue
  def relative(k,c):return int(p[k+c])-int(q[0][k+c])
  def gap(c):return relative('a',c)-int(p[c+'28'])+int(q[0][c+'28'])
  samples.append(dict(pose=p['pose'],view=p['view'],part=p['part'],angle=p['view'][-2:],dx=gap('x')*(1 if p['view'].startswith('right') else -1),dy=gap('y')))
for t in samples:
 other=[p for p in samples if p['part']==t['part'] and p['pose']!=t['pose']]
 for method,s in [('base',[]),('fixed',other),('angle',[p for p in other if p['angle']==t['angle']]),('sameTime',[p for p in samples if p['pose']==t['pose'] and p['view']!=t['view'] and p['part']==t['part']])]:
  for k in ['dx','dy']:
   t[method+k]=abs(t[k]-(st.median(p[k] for p in s) if s else 0))
write('test.csv',samples)
for part in ['nose','mouth','chin','all']:
 z=[t for t in samples if t['part']==part or part=='all']
 for k in ['dx','dy']:
  print(part,len(z),k,*[round(st.mean(t[m+k] for t in z),2) for m in ['base','fixed','angle','sameTime']])
rows=[]
for a in read(d/'trio-key-art-v6/mapping.csv'):
 p=d/'trio-key-art-v6'/a['file']
 b=p.read_bytes();w,h=struct.unpack('>II',b[16:24])
 assert hashlib.sha256(b).hexdigest()==a['sha256']
 rows.append(dict(pose=p.stem.rsplit('-',1)[0],view=a['view'],width=w,height=h,guide=a['referenceFrontFrame'],hash=a['sha256']))
assert len(rows)==768
write('sources.csv',rows)
from collections import Counter
for v in ['front','left45','right90']:
 subset=[a for a in rows if a['view']==v]
 print(v,Counter((a['width'],a['height']) for a in subset).most_common(5),len(set(a['hash'] for a in subset)))
print(len(set(a['hash'] for a in rows)))
