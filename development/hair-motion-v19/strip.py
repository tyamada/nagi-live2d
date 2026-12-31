"""Read v19 strip edges in skeleton coordinates, without changing bone length."""
import csv,gzip,math,struct,sys,itertools,json
from pathlib import Path
def add(a,b):return tuple(x+y for x,y in zip(a,b))
def scale(a,k):return tuple(x*k for x in a)
def sub(a,b):return add(a,scale(b,-1))
def unit(a):return scale(a,1/math.hypot(*a))
def cross(a,b):
 x,y,z=a;u,v,w=b
 return y*w-z*v,z*u-x*w,x*v-y*u
def mix(a,b,t=.5):return add(scale(a,1-t),scale(b,t))
def key(r):return r['pose'],r['view'],r['bone']
def strips(d,folder):
 views='front left45 left90 left135 back right135 right90 right45'.split()
 frames=json.load(open(d/'base-body-v1/motion-v5/frames.json'))['out']
 fitted={}
 with gzip.open(d/'hair-motion-v18/ribbons.csv.gz','rt') as g:
  for tag,rows in itertools.groupby(csv.DictReader(g),key):
   a=views.index(tag[1])*math.pi/4;c=math.cos(a);s=math.sin(a)
   def point(x,y,z):return ((x-592)*c+z*s,y,z*c-(x-592)*s)
   fitted[tag]=[tuple(point(float(r[k]),float(r['y']),float(r['depth'])) for k in ('left','right')) for r in rows]
 with gzip.open(d/'hair-motion-v17/bones.csv.gz','rt') as g,gzip.open(folder/'offsets.bin.gz') as f,open(folder/'contact.csv') as log:
  for (tag,rows),r in zip(itertools.groupby(csv.DictReader(g),key),csv.DictReader(log),strict=True):
   assert tag==key(r)
   p,v,k=tag;a=views.index(v)*math.pi/4;ray=(math.sin(a),0,math.cos(a))
   shift=struct.unpack('>129f',f.read(516))
   if tag in fitted:edges=fitted[tag]
   else:
    m,i=('wave',0) if p=='idle' else (p.split('-')[0],int(p[-3:]))
    fr=frames[m][i];axis=fr[2:5] if k[0] in 'LS' else fr[5:8]
    q=[tuple(float(row[x]) for x in ('x','y','z','width')) for row in rows]
    edges=[]
    for j in range(65):
     i=min(15,j//4);x,y,z,width=mix(q[i],q[i+1],j/4-i)
     u,h,b=sub(q[i+1][:3],q[i][:3]);vec=unit((u,-b,-h))
     t=cross(vec,axis)
     if math.hypot(*t)<1e-4:t=cross(vec,fr[8:11])
     l,r,s=scale(unit(t),width/2);w=l,-s,-r
     edges.append((sub((x,y,z),w),add((x,y,z),w)))
   def at(j):
    if j%2:return [mix(a,b) for a,b in zip(edges[j//2],edges[j//2+1])]
    return edges[j//2]
   yield tag,[tuple(add(pt,scale(ray,val)) for pt in at(j)) for j,val in enumerate(shift)]
if __name__=='__main__':
 out=csv.writer(sys.stdout,lineterminator='\n');out.writerow('pose view bone station ax ay az bx by bz'.split())
 for tag,strip in strips(Path(sys.argv[1]),Path(__file__).parent):
  if sys.argv[2:] and list(tag[:len(sys.argv)-2])!=sys.argv[2:]:continue
  for j,(a,b) in enumerate(strip):out.writerow([*tag,j,*a,*b])
  if len(sys.argv)==5:break
