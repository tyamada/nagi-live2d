import csv,sys,gzip,math,hashlib
from pathlib import Path
d=Path(sys.argv[1])/'hair-motion-v10'
def data(p):return list(csv.DictReader(open(p)))
r=data('recheck.csv')
for n in ('maxStepPx','maxAccPx'):
 print(n,max((float(a[n]),a['frame'],a['bone']) for a in r if a[n]))
def spaces(p):return {(a['pose'],a['view']):(a['rearRuns'],a['rearPixels']) for a in data(p/'spaces.csv')}
assert spaces(d)==spaces(Path('.'))
print('art changes',[p.name for p in Path('art').glob('*.png') if p.read_bytes()!=(d/p).read_bytes()])
for folder in [d,Path('.')]:
 a=data(folder/'continuity.csv')
 for col in ['bindMaxPx','controlTipAcc','surfaceTipAcc']:
  print(col,max(float(r[col]) for r in a if r[col] and (col=='bindMaxPx' or int(r['frame'])>=55)))
 with gzip.open(folder/'bones.csv.gz','rt') as f:
  keep=[r for r in csv.DictReader(f) if not r['bone'].startswith('B') or not 48<int(r['pose'][-3:])<66]
 if folder==d:old=keep
 else:assert old==keep
