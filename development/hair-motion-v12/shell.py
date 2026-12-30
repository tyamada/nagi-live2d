from base import *
# Support planes in pelvis coordinates x, height, posterior. Each h(x,y)=b-u*x-v*y.
from itertools import product
from collections import defaultdict
def support(i):
 f=seq[i]
 def point(n):return coords(i,[joint(f,n)])[0]
 C=point('Head')
 a,c,s,_=tor(i)
 def axis(y,z):return -z*c-y*s,-y*c+z*s
 hy,dy=axis(*f[6:8]);hz,dz=axis(*f[9:11])
 def on(p,z,r=0):return (p[0],p[1]+z*hz+r*hy,p[2]+z*dz+r*dy)
 # Draw.java head sections
 rows=next(l for l in (b/'Draw.java').read_text().splitlines() if 'tube(h,h.add(hz)' in l)
 import re
 skull=[]
 for row in re.findall(r'[{]([^{}]+)[}]',rows):
  z,x,y,_,*r=row.split(',')
  skull.append((on(C,float(z.split('-.31')[0]),float(r[0]) if r else 0),float(x),float(y)))
 def planes(part):
  for u,v in product((0,-.35,.35,-.8,.8,-1.5,1.5,-3,3,-7,7),(0,.35,-.35,.8,-.8,1.6,-1.6,3.5,-3.5,9,-9,25,-25)):
   length=hypot(u,v,1)
   def dot(p):return u*p[0]+v*p[1]+p[2]
   if part=='head':
    val=max(dot(o)+hypot(u*rx,(hy*v+dy)*ry) for o,rx,ry in skull)
   else:
    val=max(dot(o)+r*length for o,r in parts[part])
   yield (u,v,val)
 parts={'head':None,'neck':[(point('Collar'),4.58+.65),(C,3.75)]}
 for side in ['.R','.L']:
  e=point('Ear'+side)
  parts['ear'+side]=[(on(e,-1.45),1.16),(on(e,1.4),1.44),(on(e,0,-1.03),.50),(on(e,.97,-1.04),.57)]
  sh,el,wr=[point(n+side) for n in ('Shoulder','Elbow','Wrist')]
  for name,p,q,sec in [('upper',sh,el,[(-.19,0),(-.16,2.5),(-.09,3.8),(.04,4.45),(.46,4.28),(.54,4.25),(.544,3.6),(.94,3.05),(1.07,2.53),(1.13,0)]),('lower',el,wr,[(-.11,0),(0,3),(.19,3.39),(.36,3.26),(.78,2.31),(1,1.95),(1.07,0)])]:
   parts[name+side]=[(tuple(x+t*(y-x) for x,y in zip(p,q)),r+.65) for t,r in sec]
 return {n:list(planes(n)) for n in parts}
planes=[support(i) for i in range(81)]
# Each strip edge must be outside one common supporting plane throughout the interval.
def required(A,B,part,i,l):
 best=1e6
 for (u,v,m),(_,_,n) in zip(planes[i][part],planes[l][part]):
  e=max(m-A[0]*u-A[1]*v-A[2]+abs(u)*A[3],m-A[4]*u-A[5]*v-A[6]+abs(u)*A[7],
        n-B[0]*u-B[1]*v-B[2]+abs(u)*B[3],n-B[4]*u-B[5]*v-B[6]+abs(u)*B[7])+.2+.011*hypot(u,v,1)
  if e<best:best=e
  if best<-.15:break
 return best
def widths(k,j):return half(k,0) if j==0 else (half(k,0)+half(k,1))/2 if j==1 else half(k,j-1)
def cell(a,k,j):
 return (*a[j],widths(k,j),*a[j+1],widths(k,j+1))
def run(v,k):
 pts=[coords(i,cloth(i,k,v)) for i in range(81)]
 # Keep the crown root attached. Round the surface over the top of the skull.
 for chain in pts:
  for j,up in enumerate([0,2.3,1.0]):
   x,h,r=chain[j];chain[j]=(x,h+up,r)
  x,h,r=chain[0];X,U,R=chain[1]
  chain.insert(1,((x+X)/2,h-.04,(r+R)/2))
 offs=[0.]*18;measures=[]
 for i in range(81):
  for l in range(i,min(81,i+2)):
   row={}
   for part in planes[i]:
    values=[]
    for j in range(17):
     val=required(cell(pts[i],k,j),cell(pts[l],k,j),part,i,l)
     values.append(val)
     if val>-.05:
      offs[j]=max(offs[j],val+.06);offs[j+1]=max(offs[j+1],val+.06)
    row[part]=values
   measures.append((i,l,row))
 return offs,measures,pts
if __name__=='__main__':
 out=writer('wrap','frame next view bone '+' '.join(planes[0]))
 guide=writer('offsets','view bone index rearCm')
 worst=0
 with gzip.open('wrap.csv.gz','wt',newline='') as file:
  mesh=csv.writer(file,lineterminator=chr(10))
  mesh.writerow('frame view bone index xCm heightCm posteriorCm halfWidthCm halfDepthCm'.split())
  for v in views:
   for k in keys[14:]:
    off,rows,pts=run(v,k)
    assert off[0]==0 and not any(off[15:])
    # Fill shallow valleys in the displacement field without reducing clearance
    for _ in range(2):
     off=[0]+[max(off[j],.25*(off[j-1]+2*off[j]+off[j+1])) for j in range(1,17)]+[0]
    for j,z in enumerate(off):guide.writerow([v,k,j,z])
    for i,chain in enumerate(pts):
     for j,(x,h,r) in enumerate(chain):
      mesh.writerow([i,v,k,j,x,h,r+off[j],widths(k,j),.2])
    for i,l,row in rows:
     # Every plane gains at least the smaller of the two posterior offsets.
     gaps=[min(min(off[j],off[j+1])-z for j,z in enumerate(vals)) for vals in row.values()]
     assert min(gaps)>0
     out.writerow([i,l,v,k,*gaps])
    worst=max(worst,max(off))
   print(v,worst,flush=True)
