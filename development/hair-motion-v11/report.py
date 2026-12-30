import csv,gzip,math,hashlib
from pathlib import Path
def read(n):return list(csv.DictReader(open(n+'.csv')))
c=read('contact');a=read('continuity')
assert len(c)==len(a)==6480
for k in list(a[0])[3:]:
 print(k,max(float(r[k]) for r in a if r[k]))
for i in [0,16,28,40,45,56,64,80]:
 print(i,[round(min(float(r[k]) for r in c if int(r['frame'])==i),4) for k in ['oldSampleCm','controlSampleCm','newSampleCm']])
print('post',max(float(r['surfaceTipAcc']) for r in a if r['surfaceTipAcc'] and int(r['frame'])>=55))
print('control',sorted(set(int(r['frame']) for r in c if float(r['controlSampleCm'])<=0)))
assert all(float(r['frameLowerCm'])>0 and (not r['nextIntervalLowerCm'] or float(r['nextIntervalLowerCm'])>0) for r in c)
assert len(read('shape'))==960
print('missing',sum(int(r['missingRows']) for r in read('shape')))
assert len(read('lengths'))==81*8*24
print('length',max(float(r['maxErrorPx']) for r in read('lengths')))
with gzip.open('bones.csv.gz','rt') as f:
 bones={(int(r['pose'][-3:]),r['view'],r['bone'],int(r['node'])):tuple(float(r[k]) for k in 'xyz') for r in csv.DictReader(f)}
assert len(bones)==81*8*24*17
with gzip.open('ribbons.csv.gz','rt') as f:
 ribbons={(int(r['frame']),r['view'],r['bone'],int(r['node'])):tuple(float(r[k+'Px']) for k in 'xyz') for r in csv.DictReader(f)}
assert len(ribbons)==81*8*10*17
print('max delta',max(math.dist(bones[k],p) for k,p in ribbons.items() if 14<=k[0]<=66))
with open('manifest.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator=chr(10));w.writerow(['path','sha256'])
 for folder in ['art','bones']:
  files=sorted(Path(folder).glob('*.png'))
  assert len(files)==40
  for p in files:w.writerow([p.as_posix(),hashlib.sha256(p.read_bytes()).hexdigest()])
