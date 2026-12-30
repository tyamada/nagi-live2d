from shell import *
from verify import check
import struct
src=d/'hair-motion-v11'
def pack(*xs):buf.write(struct.pack('>'+str(len(xs))+'d',*xs))
old={(r['view'],r['bone'],int(r['index'])):float(r['rearCm']) for r in read(src/'offsets.csv')}
mesh=defaultdict(list)
with gzip.open(src/'wrap.csv.gz','rt') as f:
 for r in csv.DictReader(f):
  i,v,k,j=int(r['frame']),r['view'],r['bone'],int(r['index'])
  x,y,z,w=(float(r[t]) for t in ('xCm','heightCm','posteriorCm','halfWidthCm'))
  mesh[v,k,i].append((x,y,z-old[v,k,j],w))
with open('input.bin','wb') as buf:
 for i in range(81):
  for part in planes[i].values():
   assert len(part)==143
   for u,z,m in part:pack(u,z,m+.2+.011*hypot(u,z,1))
  pack(*tor(i)[1:3])
 for v in views:
  for k in keys[14:]:
   for j in range(18):pack(old[v,k,j])
   for i in range(81):
    for t in mesh[v,k,i]:pack(*t)
