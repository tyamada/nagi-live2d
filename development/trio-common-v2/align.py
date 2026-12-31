from pathlib import Path
import sys,json,csv,math,shutil,subprocess,tempfile
class V(tuple):
 def __add__(a,b):return V(map(float.__add__,a,b))
 def __sub__(a,b):return V(map(float.__sub__,a,b))
 def __mul__(a,b):return V(x*b for x in a)
 def __matmul__(a,b):return sum(x*y for x,y in zip(a,b))
def cross(a,b):return V(a[i-2]*b[i-1]-a[i-1]*b[i-2] for i in range(3))
sys.dont_write_bytecode=True
d=Path(sys.argv[1]).resolve()
v=d/'trio-common-v1'
sys.path.insert(0,str(v))
from tracks import load
g=json.loads((v/'graph.json').read_text())
body='Head Neck Collar Shoulder.R Shoulder.L Eye.R Eye.L Ear.R Ear.L Chin Crown'.split()
cloth=['knot']+[s+n for s in 'RL' for n in ['loop','fold','tail','lapel']]
def attach(q,rest):
 def axis(q):
  a=q['B/Collar']-q['B/Lumbar']
  return a*(1/math.hypot(*a))
 a,b=axis(rest),axis(q)
 h=cross(a,b)
 def rotate(t):
  u=cross(h,t)
  return V(t)+u+cross(h,u)*(1/(1+a@b))
 p={n:q['B/'+n] for n in body}
 p['neckline']=p['Neck']+rotate([0.,-1.5,-1.3])
 t=p['neckline']+rotate([0.,-13.,-7.1])-q['U/knot']
 for n in cloth:p[n]=q['U/'+n]+t
 for s in 'RL':
  offset=p['Shoulder.'+s]-q['U/'+s+'shoulder']
  for name in ('sleeve','yoke'):
   p[s+name]=q['U/'+s+name]+offset
 return p
def poses(view):
 for k,data in load(view,v):
  q={n:V(x) for n,x in data.items() if not n.startswith('H/')}
  if k=='idle':rest=q
  p=attach(q,rest)
  pitch=g['motionChannels']['wave-000' if k=='idle' else k][7]
  p['faceShift']=V((0.,0.,-7.2*pitch*pitch))
  yield k,q,p
if __name__=='__main__':
 with open('fit.csv','w',newline='') as f:
  w=csv.writer(f,lineterminator='\n')
  w.writerow(['view','pose','anchor','x','y','z'])
  for view in g['views']:
   for k,q,p in poses(view):
    for n,x in p.items():w.writerow([view,k,n,*map(lambda z:f'{z:.10f}',x)])
