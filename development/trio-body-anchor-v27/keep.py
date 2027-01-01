import csv,hashlib
from pathlib import Path
def sha(p):return hashlib.sha256(p.read_bytes()).digest()
old=Path('../Trio26')
for p in ['front.mp4','input.txt','names.txt','bindings.csv','fit.csv','Wardrobe.java','Scene.java','Bow.java','Draw.java','common.csv','chains.csv','anchors.csv']:
 assert sha(Path(p))==sha(old/p),p
for v in 'left45 left90 left135 back right135 right90 right45'.split():
 for ext in ['-bones.csv','-attach.csv']:
  p=Path(v+ext)
  assert sha(p)==sha(old/p),p
 for p in Path(v).glob('*.png'):
  if not p.name.startswith(('mouth','turn')):
   assert sha(p)==sha(old/p),p
 def read(p):return list(csv.DictReader(open(p)))
 now=read(v+'.csv')
 for a,b in zip(now,read(old/(v+'.csv')),strict=True):
  if not a['pose'].startswith(('turn','mouth')):assert a==b
  if v not in ('left90','right90') or not a['pose'].startswith('turn'):assert a['hairSuit']==b['hairSuit']
  for key in ['pose','waistX','waistY','headX','headY','boneError','tuck','suitBody']:assert a[key]==b[key],(v,a['pose'],key)
 print(v,len(now))
