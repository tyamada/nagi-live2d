from base import *
from collections import defaultdict
old=d/'hair-motion-v11'
prev=read(d/'hair-motion-v12/curve.csv')
grid=defaultdict(list)
for a,r0 in zip(read(Path('curve.csv')),prev):
 grid[a['view'],a['bone'],int(a['station'])].append((float(a['v12cm'])-float(r0['v11cm']),float(a['v13cm'])-float(r0['v11cm']),float(a['dxCm'])))
with gzip.open(old/'wrap.csv.gz','rt') as f,open('sections.txt','w') as output:
 for a in csv.DictReader(f):
  i,v,k,j=int(a['frame']),a['view'],a['bone'],int(a['index'])
  if i not in (16,28,40,56,64):continue
  x,h,z,w=(float(a[t]) for t in ('xCm','heightCm','posteriorCm','halfWidthCm'))
  o,c,s,_=tor(i);ang=views.index(v)*pi/4
  def proj(x,r):
   y=o[1]+K*(h*c-r*s);d1=o[2]+K*(h*s+r*c)
   return [592+x*K*cos(ang)-d1*sin(ang),y,x*K*sin(ang)+d1*cos(ang)]
  print(f'bow-{i:03}',v,art[v,k],j,*[round(val,6) for r,(q,u,dx) in enumerate(grid[v,k,j]) for add,zz in [(0,z+q),(dx,z+u)] for val in proj(x+w*(r/4-1)+add,zz)],file=output)
