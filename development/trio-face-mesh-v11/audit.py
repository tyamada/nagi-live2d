import csv,sys
from pathlib import Path
def data(path):return list(csv.DictReader(open(path)))
for pre in ('','free/'):
 a=data(Path(sys.argv[1])/'trio-face-mesh-v10'/pre/'frames.csv')
 b=data(pre+'frames.csv')
 fields=['eyeMAE','noseMAE','mouthMAE','maxVertexStep','faceChange']
 with open(pre+'compare.csv','w',newline='') as f:
  w=csv.writer(f,lineterminator='\n')
  w.writerow(list(a[0])[:5]+[k+t for k in fields for t in ['_v10','_v11','_delta']])
  assert len(a)==len(b)==160
  for x,y in zip(a,b):
   assert list(x.values())[:5]==list(y.values())[:5]
   w.writerow(list(x.values())[:5]+[z for k in fields for z in (x[k],y[k],round(float(y[k])-float(x[k]),5) if x[k] else '')])
 for motion in ['turn','mouth']:
  for k in fields:
   print(pre,motion,k,*[round(sum(r)/len(r),3) for src in [a,b] for r in [[float(x[k]) for x in src if x['motion']==motion and x[k] and ('MAE' not in k or x['matched']=='true')]]])
 with open(pre+'intervals.csv','w',newline='') as out:
  w=csv.writer(out,lineterminator='\n')
  w.writerow(['motion','start','end','refA','refB','referenceChanged','step_v10','step_v11','change_v10','change_v11','eyeDelta','noseDelta','mouthDelta'])
  for i,r in enumerate(b):
   if not r['maxVertexStep']:continue
   prev=b[i-1]
   w.writerow([r['motion'],prev['frame'],r['frame'],prev['reference'],r['reference'],prev['reference']!=r['reference'],a[i]['maxVertexStep'],r['maxVertexStep'],a[i]['faceChange'],r['faceChange']]+[round(float(r[k])-float(prev[k]),4) for k in fields[:3]])
