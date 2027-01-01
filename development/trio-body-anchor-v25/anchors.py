from pathlib import Path
import csv,math,statistics
a=Path('../../ModelAudit/Mesh21/project.txt').read_text().splitlines()
n=a.pop(0).strip().split(',')[1:]
m=Path('names.txt').read_text().split()
out=[]
for l,r in zip(a,Path('input.txt').read_text().splitlines(),strict=True):
 l=l.split();r=r.split()
 assert l[0]==r[0]
 z=dict(pose=l[0],open=r[2],blink=r[3])
 for k in ['Head','Crown','Chin','Ear.R','Ear.L','Eye.R','Eye.L','Shoulder.R','Shoulder.L']:
  i=1+2*n.index(k);j=13+3*m.index(k)
  dx=float(l[i])*2-592-1442/169*float(r[j])
  dy=float(l[i+1])*2-1529+1442/169*float(r[j+2])
  z[k]=round(math.hypot(dx,dy),7)
 out.append(z)
assert len(out)==511
for k in list(out[0])[3:]:print(k,statistics.median(z[k] for z in out),max(z[k] for z in out))
with open('anchors.csv','w',newline='') as f:
 w=csv.DictWriter(f,out[0]);w.writeheader();w.writerows(out)
