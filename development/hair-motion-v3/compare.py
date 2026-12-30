import csv,sys
from pathlib import Path
base=Path(sys.argv[1])/'hair-motion-v2'
def read(p):return list(csv.DictReader(p.open(encoding='utf8')))
def key(r):return (r['pose'],r['view'],r['lock'])
old={key(r):r for r in read(base/'shape.csv')}
cols='boneInside sections meanCenterError meanWidthError projectedLength area visible overlap depthConflictPairs'.split()
with open('comparison.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['pose','view','lock']+[c+'_'+v for c in cols for v in ['v2','v3']])
 for r in read(Path('shape.csv')):
  p=old.pop(key(r));w.writerow([*key(r)]+[a[c] for c in cols for a in (p,r)])
  if int(p['boneInside'])==0:print(*key(r),p['meanCenterError'],r['meanCenterError'],r['boneInside'],r['sections'])
  assert int(r['boneInside']) and not int(r['missingRows'])
assert not old
before={r['path']:r['sha256'] for r in read(base/'manifest.csv')}
changed=[r for r in read(Path('manifest.csv')) if before[r['path']]!=r['sha256']]
print(len(changed),set(r['pose'] for r in changed))
assert all(r['pose'].startswith(('bow','turn')) for r in changed)
