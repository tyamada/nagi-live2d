import csv,gzip,sys,itertools,math
from pathlib import Path
d=Path(sys.argv[1])
def groups(f):return itertools.groupby(f,lambda r:tuple(r[:3]))
def lines():
 for line in open('spans.txt'):yield line.split()
base={}
with gzip.open(d/'hair-motion-v17/bones.csv.gz','rt') as f:
 for r in csv.DictReader(f):
  if r['bone'] in ('B2','B6'):
   base.setdefault((r['pose'],r['view'],r['bone']),[]).append(tuple(float(r[k]) for k in ['screenX','screenY','depth','width']))
ref={}
for l in open(d/'hair-motion-v15/refscan.txt'):
 p,v,k,y,a,b=l.split()
 if v.endswith('90'):k='B'+str(11-int(k[1:]))
 if k in ('B2','B6'):ref[p,v,k,int(y)]=(int(a),int(b))
with open('grid.txt','w') as f,open('compare.csv','w',newline='') as g:
 w=csv.writer(g,lineterminator='\n');w.writerow('pose view bone centerMAE widthMAE sampledRows v15Rows refEdgeMax'.split())
 for key,rows in groups(lines()):
  p=base.pop(key);r={int(y):(int(a),int(b)) for _,_,_,y,a,b in rows}
  er=[];wd=[];diff=[]
  for y in r:
   if (*key,y) in ref:
    a,b=ref[(*key,y)];diff.append(max(abs(a-r[y][0]),abs(b-r[y][1])))
    r[y]=a,b
  ys=sorted(r)
  for j in range(65):
   i=min(15,j//4);t=j/4-i
   x,y,z,h=[a+(b-a)*t for a,b in zip(p[i],p[i+1])]
   if round(y) in r:
    a,b=r[round(y)];er.append(abs(x-(a+b)/2));wd.append(abs(h-b+a))
   yy=ys[round(j*(len(ys)-1)/64)];l,u=r[yy]
   # Interpolate longitudinal depth at the corresponding drawing height
   a=min(range(16),key=lambda j:abs(yy-(p[j][1]+p[j+1][1])/2))
   t=max(0,min(1,(yy-p[a][1])/(p[a+1][1]-p[a][1] or 1)))
   depth=p[a][2]+t*(p[a+1][2]-p[a][2])
   print(*key,j,yy,l,u,round(depth,5),file=f)
  w.writerow([*key,sum(er)/len(er),sum(wd)/len(wd),len(er),len(diff),max(diff,default=0)])
assert not base
