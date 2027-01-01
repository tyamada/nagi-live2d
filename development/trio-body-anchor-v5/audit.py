import csv,sys
from pathlib import Path
base=Path(sys.argv[1])/'trio-body-anchor-v4'
def read(name,d=Path('.')):
 with (d/(name+'.csv')).open(encoding='utf-8-sig') as f:return list(csv.DictReader(f))
for name in ['bindings','surface','probe','review','matches']:
 a,b=read(name,base),read(name)
 assert len(a)==len(b)==511
 changes={k for x,y in zip(a,b) for k in x if x[k]!=y[k]}
 print(name,changes)
 for x,y in zip(a,b):
  if not x['pose'].startswith('turn-'):assert x==y,(name,x['pose'])
 assert changes<=dict(probe={'skinLeft','skinRight','overRear'},review={'visibleHair','hairHead','hairUniform','hairXor','meanRGBChange'}).get(name,set())
r=read('roots')
assert len(r)==97
for x in r:
 assert all(int(x[k])==0 for k in x if k.endswith('Changes'))
for v in ['V4','V5']:
 counts=[int(x['left'+v])+int(x['right'+v]) for x in r]
 print(v,sum(n>0 for n in counts),sum(counts),max(counts),[(i,n) for i,n in enumerate(counts) if n and v=='V5'][:20])
print('v4 count differences',sum(int(x['leftV4'])!=int(y['skinLeft']) or int(x['rightV4'])!=int(y['skinRight']) for x,y in zip(r,read('probe',base)[351:448])))
for x in read('transitions'):
 if x['from'] in ['turn-021','turn-082','turn-047','turn-048']:print(x['from'],x['v4Luma'],x['v5Luma'])
assert len(read('transitions'))==505 and len(read('reference-steps'))==90
