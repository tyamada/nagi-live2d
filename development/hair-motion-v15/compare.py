import csv,sys,gzip
from pathlib import Path
def read(p):return list(csv.DictReader(open(p)))
d=Path(sys.argv[1])/'hair-motion-v14'
old,new=read('baseline.csv'),read('body.csv')
with open('regression.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('frame next view bone v14cm v15cm'.split())
 for a,b in zip(old,new):
  assert list(a.values())[:4]==list(b.values())[:4]
  if float(a['torsoLowerCm'])<.2:w.writerow(list(a.values())[:5]+[b['torsoLowerCm']])
for r in [old,new]:
 print(min(r,key=lambda a:float(a['torsoLowerCm'])),sum(float(a['torsoLowerCm'])<.15 for a in r))
for p in [d,Path('.')]:
 v=read(p/'verify.csv')
 print(min(float(r[k]) for r in v for k in list(r)[4:12]),*[max(float(r[k]) for r in v if r[k]) for k in list(v[0])[12:]])
for a,b in zip(read(d/'curve.csv'),read('curve.csv')):
 if (a['view'],a['bone']) not in [('left90','B2'),('right90','B9'),('right45','B6')] or int(a['station']) in [0,17]:
  assert [a[k] for k in ('v14cm','dxCm','dhCm')]==[b[k] for k in ('v15cm','dxCm','dhCm')]
assert gzip.open('bones.csv.gz').read()==gzip.open(d.parent/'hair-motion-v11/bones.csv.gz').read()
print(max(float(r['maxErrorPx']) for r in read('lengths.csv')))
