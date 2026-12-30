import json,math,csv,gzip,sys,re
from pathlib import Path
from math import sin,cos,pi,hypot
d=Path(sys.argv[1]);b=d/'base-body-v1/motion-v5'
a=json.load(open(b/'frames.json'));src=(b/'Draw.java').read_text()
def profile(key):
 line=next(l for l in src.splitlines() if key in l)
 for r in re.findall(r'[{]([^{}]+)[}]',line):
  h,x,z,_,*o=r.split(',')
  yield float(h.split('-.31')[0]),float(x),float(z),float(o[0]) if o else 0
skull=list(profile('tube(h,h.add(hz)'));trunk=list(profile('tube(base,c,X,'))
def add(p,q,u=1):return tuple(x+y*u for x,y in zip(p,q))
def dot(p,q):return sum(x*y for x,y in zip(p,q))
def unit(p):return tuple(x/hypot(*p) for x in p)
def P(n):
 j=11+3*a['names'].index(n);x,y,z=f[j:j+3];return x,-z,-y
def station(v,k):
 return data[i,v,k]
data={}
with gzip.open(sys.argv[2],'rt') as g:
 for r in csv.DictReader(g):
  i=int(r['pose'][-3:])
  if i in range(81) and r['art'][0] in 'SL':
   data.setdefault((i,r['view'],r['art']),[]).append(tuple(float(r[k])*169/1442 for k in ('x','y','z','width')))
assert len(data)==5184
with open('skull.txt','w') as shape, open('planes.txt','w') as out:
 for i in range(81):
  f=a['out']['bow'][i];C=P('Head');A=P('Pelvis');B=P('Collar')
  N=add(B,A,-1);D=unit((0,N[2],-N[1]));U=(0,-f[10],-f[9]);V=(0,-f[7],-f[6])
  groups=[[(add(add(C,U,h),V,o),x,z,V,0) for h,x,z,o in skull]]
  for p,x,z,v,_ in groups[0]:print(*p,x,z,*v,file=shape)
  def balls(l):return [(p,0,0,D,r) for p,r in l]
  for s in ['.R','.L']:
   E=P('Ear'+s);groups.append(balls([(add(add(E,U,h),V,o),r) for h,o,r in [(-1.45,0,1.16),(1.4,0,1.44),(0,-1.03,.5),(.97,-1.04,.57)]]))
  groups.append(balls([(C,3.75),(B,5.23)]))
  for s in ['.R','.L']:
   Q=P('Shoulder'+s);R=add(P('Elbow'+s),Q,-1)
   groups.append(balls([(add(Q,R,t),r+.65) for t,r in [(-.19,0),(-.16,2.5),(-.09,3.8),(.04,4.45),(.46,4.28),(.54,4.25),(.544,3.6),(.94,3.05),(1.07,2.53),(1.13,0)]]))
  for lo,hi in [(.36,2),(-1,.36)]:
   groups.append([(add(add(A,N,h),D,o),x,z,D,.65 if h<=.32 or h>=.91 else .35) for h,x,z,o in trunk if lo<=h<=hi])
  for l in range(1280):
   y=1-2*(l+.5)/1280;r=math.sqrt(1-y*y);t=l*2.39996323;n=(cos(t)*r,y,sin(t)*r)
   print(*n,*[max(dot(n,p)+hypot(n[0]*x,dot(n,v)*z)+extra for p,x,z,v,extra in g)+.2 for g in groups],file=out)
  for l in range(6144):
   y=1-2*(l+.5)/6144;r=math.sqrt(1-y*y);t=l*2.39996323;n=(cos(t)*r,y,sin(t)*r)
   print(*n,max(dot(n,p)+hypot(n[0]*x,dot(n,v)*z)+extra for p,x,z,v,extra in groups[0])+.2,file=out)
  for l in range(10000):
   y=1-2*(l+.5)/10000;r=math.sqrt(1-y*y);t=l*2.39996323;n=(cos(t)*r,y,sin(t)*r)
   print(*n,max(dot(n,p)+hypot(n[0]*x,dot(n,v)*z)+extra for p,x,z,v,extra in groups[0])+.2,file=out)
  for (frame,v,k),q in data.items():
   if frame!=i:continue
   print(i,v,k,file=out);assert len(q)==17
   prev=None
   for x,y,z,w in q:
    p=(x,y-1529*169/1442,z)
    a1=add(p,C,-1);r=dot(a1,V);t=unit(add(tuple(-x*u for u in V),(r,0,0)))
    if prev and dot(t,prev)<0:t=tuple(-u for u in t)
    prev=t
    print(*add(p,t,-w/2),*add(p,t,w/2),file=out)
