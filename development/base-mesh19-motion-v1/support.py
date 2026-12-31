from pathlib import Path
import json,csv,math,subprocess
doc=json.load(open('motion.json'))
with open('project.txt','w') as o:
 print('pose',*doc['names'],'secondArea',sep=',',file=o)
 for m,frames in doc['out'].items():
  for i,f in enumerate(frames):
   print(m+'-%03d'%i,*[v for k in range(11,len(f),3) for v in (296+f[k]*721/169,764.5-f[k+2]*721/169)],file=o)
subprocess.run(['java','Support'],check=True)
r=list(csv.DictReader(open('support.csv')))
assert len(r)==511
print(sorted((int(t['secondArea']),t['pose']) for t in r)[-6:])
print([(n,max(int(t[n]) for t in r)) for n in doc['names'] if any(int(t[n])>4 or int(t[n])<0 for t in r)])
