from motion import pt
from pathlib import Path
import csv,json,sys,hashlib,subprocess as sp
d=Path(sys.argv[1]);b=d/'base-body-v1';v=b/'imagegen-keys-v47'
def read(p):
 with open(p) as o:return list(csv.DictReader(o))
keys={r['pose']:r for r in read(v/'manifest.csv') if r['view']=='front'}
assert len(keys)==97
for k,r in keys.items():assert hashlib.sha256((v/r['file']).read_bytes()).hexdigest()==r['sha256']
rig=json.loads((b/'rig-v1/points.js').read_text().split('=',1)[1].strip().rstrip(';'))
dots={r['pose']:r['dots'] for r in read(v/'raw.csv') if r['view']=='front'}
with open('sources.txt','w') as o:
 for i,r in enumerate(read(b/'mesh-v17/frames.csv')[1:]):
  m=r['motion'];f=int(r['frame']);id=m+'-%03d'%f
  pts=rig['preview'][m][f]
  k=min([k for k in keys if k.startswith(m)]+[m+'-000',m+'-%03d'%(len(rig['preview'][m])-1)],key=lambda k:abs(int(k[-3:])-f))
  src=k if k in keys else 'idle'
  points=[]
  for n in 'Head Neck Shoulder.R Shoulder.L Elbow.R Elbow.L Wrist.R Wrist.L Hip.R Hip.L Knee.R Knee.L Ankle.R Ankle.L Chin Palm.R Palm.L'.split():
   j=rig['names'].index(n)*2;pts[j:j+2]=pt[id][n]
   points.append(n+':'+str(pts[j])+':'+str(pts[j+1]))
  print(id,k,src,(v/keys[src]['file']).resolve(),','.join(points),dots[src],sep=';',file=o)
assert i==510
sp.run(['ffmpeg','-loglevel','error','-y','-i','all.mp4','-pix_fmt','bgr24','-f','rawvideo','old.bgr'],check=True)
assert Path('old.bgr').stat().st_size==511*592*794*3
