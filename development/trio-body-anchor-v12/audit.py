import csv,sys
from pathlib import Path
base=Path(sys.argv[1])/'trio-body-anchor-v11'
def read(name,d=Path('.')):
 with (d/(name+'.csv')).open(encoding='utf-8-sig') as f:return list(csv.DictReader(f))
for name in ['bindings','surface','probe','review','matches']:
 a,b=read(name,base),read(name)
 assert len(a)==len(b)==511
 changes={k for x,y in zip(a,b) for k in x if x[k]!=y[k]}
 print(name,changes)
 for x,y in zip(a,b):
  if not x['pose'].startswith('turn-'):assert x==y,(name,x['pose'])
 assert changes<=dict(review={'visibleHair','meanRGBChange','bodyXor','hairXor','hairHead','hairUniform'}).get(name,set())
r=read('crown')
assert len(r)==81 and len(read('jaw'))==97
assert all(x['topV5']==x['topV6'] and int(x['outlineChanges'])==0 for x in r)
assert len(read('roots'))==97 and all(int(x['leftV5'])+int(x['rightV5'])==0 for x in read('roots'))
for folder in [base,Path('.')]:
 a=[int(x['crown']) for x in read('probe',folder)[167:248]]
 print(folder,sum(a),max(a),a[59],sum(x>5 for x in a))
assert max(a)<=5 and not any(a[8:76])
assert len(read('transitions'))==505 and len(read('reference-steps'))==90
for k in ['bodyGapPx','largestVerticalGap','exposedRearPx','doubleLineColumns','visibleDoubleColumns']:
 v=[int(x[k]) for x in read('jaw')]
 print(k,max(v),v.index(max(v)),sum(x>0 for x in v),[v[i] for i in (0,12,24,36,48,60,72,84)])

j=read('joint')
assert len(j)==len(read('profiles'))==97
assert all(int(x[k])==0 for x in j for k in ['fillInkV12'])
assert all(int(x['holesV12'])==0 for x in j[1:-1])
assert all(int(j[i]['bodyChanges'])==0 for i in (0,96))
assert all(int(x['S%dVisible'%k])>0 for x in read('profiles') for k in range(1,5))
assert all(int(x['hiddenPixels'])==0 for x in read('surface'))
