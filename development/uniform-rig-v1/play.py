import json,pathlib
params=json.load(open('rig.json'))['parameters']
with open('play.txt','w') as f:
 for path in sorted(pathlib.Path('motions').glob('*.motion3.json')):
  m=json.load(path.open())
  n=round(m['Meta']['Duration']*30)+1
  seq={}
  for c in m['Curves']:
   k=c['Id'].removeprefix('ParamU_')
   a=c['Segments']
   assert k in params and a[2::3]==[0]*(n-1) and all(abs(t-i/30)<1e-8 for i,t in enumerate(a[::3]))
   seq[k]=a[1::3]
  for i in range(n):print(path.name.split('.')[0]+'-%03d'%i,*(seq[k][i] if k in seq else 0 for k in params),file=f)
