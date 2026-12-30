from pathlib import Path
import csv,sys
old=Path(sys.argv[1])
def measures(path):
 def rows(name):return list(csv.DictReader((path/(name+'.csv')).open()))
 out={}
 for r in rows('frames'):
  out[r['frame']]=[int(r[k]) for k in ['Rcuff','Relbow','Lelbow','hiddenHem','exposedHem','overlap']]+[0]*8
 for r in rows('holes'):
  s=r['borderLayers'].strip('|').split('|')
  if s in (['shirt_RElbow','shirt_RForearm'],['shirt_LElbow','shirt_LForearm']):out[r['frame']][6]+=int(r['pixels'])
  if s==['socks_RHose','socks_RFoot']:out[r['frame']][7]+=int(r['pixels'])
  if 'skirt' not in r['borderLayers']:
   k=9 if 'shirt_RShoulder' in s else 10 if 'shirt_RUpperArm' in s else 11 if 'shirt_RWrist' in s else 12
   out[r['frame']][k]+=int(r['pixels'])
   out[r['frame']][13]+=int(r['pixels'])
 for r in rows('layers-per-frame'):
  if r['layer']=='shirt_RCuff':out[r['frame']][8]=int(r['visible'])
 return out
for n in ['uniform.png','shirt.png','skirt.png','socks.png','shoes.png']:
 assert (old/n).read_bytes()==Path(n).read_bytes()
a,b=measures(old),measures(Path('.'))
assert a.keys()==b.keys() and len(b)==511
with open('delta.csv','w',newline='') as f:
 w=csv.writer(f)
 w.writerow(['frame']+[k+v for k in 'cuffJoin rightElbow leftElbow hiddenHem exposedHem overlap elbowVoid ankleVoid cuffVisible shoulderVoid upperArmVoid wristVoid otherVoid nonSkirtVoid'.split() for v in ['V3','V4']])
 for key in b:w.writerow([key]+[n for pair in zip(a[key],b[key]) for n in pair])
for d in [a,b]:
 print('elbow and ankle',[(sum(r[i]>0 for r in d.values()),sum(r[i] for r in d.values())) for i in (6,7)])
 print('wave-027',d['wave-027'],'min',min(r[8] for key,r in d.items() if key.startswith('wave')))
assert all(r[4]==r[6]==r[7]==0 for r in b.values())

for d in [a,b]:
 print([(sum(r[i]>0 for r in d.values()),sum(r[i] for r in d.values())) for i in range(9,14)])
assert all(a[k][1:5]==b[k][1:5] and a[k][0]<=b[k][0] and a[k][8]==b[k][8] for k in a)
