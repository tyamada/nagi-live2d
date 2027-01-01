from pathlib import Path
import json,sys,csv,math
source=Path('../../ModelAudit/Mesh21')
data=json.loads((source/'motion.json').read_text())
skeleton=json.loads((Path(sys.argv[1])/'base-body-v1/skeleton-v5/skeleton.json').read_text())['j']
names=Path('names.txt').read_text().split()
assert names==data['names']
front=(source/'project.txt').read_text().splitlines()[1:]
out=[];links=[];frames=[];last=None
for line,ref in zip(Path('../Trio19/input.txt').read_text().splitlines(),front,strict=True):
 a=line.split();id=a[0];m,t=id.split('-');f=data['out'][m][int(t)]
 assert id==ref.split()[0] and len(f)==len(a)-2
 xyz={k:f[11+3*i:14+3*i] for i,k in enumerate(names)}
 er=0;diff=0
 for i,k in enumerate(names):
  parent=skeleton[k]['parent']
  if parent:
   d=math.dist(xyz[k],xyz[parent]);L=math.dist(skeleton[k]['p'],skeleton[parent]['p'])
   er=max(er,abs(d-L))
   if not out:links.append([parent,k,L])
  x,y,z=xyz[k]
  p=ref.split()[2*i+1:2*i+3]
  diff=max(diff,math.hypot(592+x*1442/169-2*float(p[0]),1529-z*1442/169-2*float(p[1])))
 if int(t) in (0,len(data['out'][m])-1):
  assert max(abs(float(v)-w) for v,w in zip(a[13:],f[11:],strict=True))<1e-6
 step=max(math.dist(last[k],v) for k,v in xyz.items()) if int(t) else ''
 frames.append([id,er,diff,step,max(abs(float(v)-w) for v,w in zip(a[2:13],f[:11]))])
 last=xyz
 out.append(' '.join(a[:13]+[str(v) for v in f[11:]]))
assert len(out)==511
print('bone,px,controls',*[max(r[i] for r in frames) for i in (1,2,4)])
assert max(r[1] for r in frames)<1e-6 and max(r[2] for r in frames)<1
Path('input.txt').write_text('\n'.join(out)+'\n')
for name,head,rows in [('chains','parent,child,cm',links),('common','pose,maxBoneErrorCm,maxFrontErrorPx,maxStepCm,controlDiff',frames)]:
 with open(name+'.csv','w',newline='') as fp:
  w=csv.writer(fp);w.writerow(head.split(','));w.writerows(rows)
