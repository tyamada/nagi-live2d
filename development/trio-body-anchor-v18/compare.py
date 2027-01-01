from pathlib import Path
import csv, subprocess as sp,sys
old=Path(sys.argv[2])
for v in ['left90','right90']:
 for i,p in enumerate([old,Path('.')],1):
  sp.run(['ffmpeg','-v','error','-y','-i',str(p/(v+'.mp4')),'-vf',"select='eq(n,183)+eq(n,195)+eq(n,207)+eq(n,223)+eq(n,231)'",'-fps_mode','vfr',v+'-'+str(i)+'-%d.png'],check=True)
sp.run(['java','Side',sys.argv[1]],check=True)
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
out=[]
for a,b in zip(read(old/'poses.csv'),read('poses.csv'),strict=True):
 assert (a['pose'],a['view'])==(b['pose'],b['view'])
 if not (a['view'].endswith('90') and a['pose'].startswith('bow-')):
  assert all(a[k]==b[k] for k in list(a)[18:]),(a['view'],a['pose'])
 else:
  if a['pose'] in ['bow-000','bow-080']:assert all(a[k]==b[k] for k in list(a)[18:])
  if b['kind']=='key':
   z=dict(view=a['view'],pose=a['pose'])
   for k in ['iou','midDx','hairIOU','headDx','hairSuit','suitBody']:
    z[k+'17']=a[k];z[k+'18']=b[k]
   out.append(z);print(*list(z.values())[:10])
assert len(out)==10
with open('change.csv','w',newline='') as f:
 w=csv.DictWriter(f,out[0]);w.writeheader();w.writerows(out)
for p in [old,Path('.')]:
 z=[r for r in read(p/'steps.csv') if r['view'].endswith('90') and r['start'].startswith('bow-')]
 for k in ['rgb','hairSuitDelta','T1Delta','T2Delta']:
  u=max(z,key=lambda r:abs(float(r[k])));print(k,u['view'],u['start'],u[k])
