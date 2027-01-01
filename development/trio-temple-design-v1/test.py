import math,cmath,csv,statistics as st
from pathlib import Path
def smooth(t):
 t=min(1,max(0,t));return t*t*(3-2*t)
def outline(a):
 t=smooth(abs(math.radians(a))/.54)
 inner=70-20*t-10*smooth(a/19) if a>0 else 70-11*t
 edge=88-3*t if a>0 else 88
 p=[45+102j,68+109j,edge+6+138j,edge+184j,edge-1+209j,inner+16+202j,inner-3+229j,inner+1+177j,inner+2+143j,45+102j]
 return [p[i]*(1-t)**3+3*p[i+1]*t*(1-t)**2+3*p[i+2]*t*t*(1-t)+p[i+3]*t**3 for i in (0,3,6) for t in (j/40 for j in range(40))]
rest=outline(0)
origin=rest[0]
def fit(dest):
 c=sum((x-origin).conjugate()*(y-origin) for x,y in zip(rest,dest))
 return c/sum(abs(x-origin)**2 for x in rest)
def rotate(v):return [origin+(p-origin)*v for p in rest]
def solve(m):
 for i in range(len(m)):
  q=m[i][i];m[i]=[x/q for x in m[i]]
  for j in range(len(m)):
   if i!=j:m[j]=[b-m[j][i]*a for a,b in zip(m[i],m[j])]
 return [r[-1] for r in m]
def weight(p):
 x=(p.real-30)*3/70;y=(p.imag-96)*4/140
 return [max(0,1-abs(x-i))*max(0,1-abs(y-j)) for j in range(5) for i in range(4)]
W=list(map(weight,rest));grid=[30+i*70/3+(96+j*35)*1j for j in range(5) for i in range(4)]
def key(a):
 d=outline(a);v=fit(d);v/=abs(v)
 b=[(x-y)/v for x,y in zip(d,rotate(v))]
 m=[[0.0]*21 for i in grid]
 for row,z in zip(W,b):
  for i,w in enumerate(row):
   if w:
    for j,r in enumerate(row):m[i][j]+=r*w
    m[i][-1]+=w*z
 for i in range(20):
  m[i][i]+=.001
  for j in [i+1,i+4]:
   if j>=20 or j==i+1 and i%4==3:continue
   m[i][i]+=.035;m[j][j]+=.035;m[i][j]-=.035;m[j][i]-=.035
 q=solve(m);root=sum(w*z for w,z in zip(W[0],q))
 return cmath.phase(v),[x-root for x in q]
keys={a:key(a) for a in range(-35,36,5)}
def estimate(a,gap):
 k=max(-35,min(30,math.floor(a/gap)*gap))
 l=min(35,(math.floor(a/gap)+1)*gap);t=(a-k)/(l-k)
 v=cmath.exp(1j*((1-t)*keys[k][0]+t*keys[l][0]))
 q=[x+(y-x)*t for x,y in zip(keys[k][1],keys[l][1])]
 z=[x+y for x,y in zip(grid,q)]
 jac=min(((z[i+1]-z[i]).conjugate()*(z[j+4]-z[j])).imag/(35*70/3) for r in range(16) if r%4!=3 for i in (r,r+4) for j in (r,r+1))
 return [x+v*sum(w*y for w,y in zip(row,q)) for x,row in zip(rotate(v),W)],jac
def errors(a,b):
 r=[abs(x-y) for x,y in zip(a,b)]
 return [st.mean(r),max(r)]
angles=list(csv.DictReader(open('angles.csv')))
a=[float(x['hair']) for x in angles]
b=[float(x['face']) for x in angles]
assert len(a)==97 and max(map(abs,a))<=35
rows=[]
for i,yaw in enumerate(a):
 p=outline(yaw);v=fit(p);w,j=estimate(yaw,5);u,k=estimate(yaw,10)
 rows.append([i,yaw,math.degrees(cmath.phase(v)),abs(v),*errors(p,rotate(v/abs(v))),*errors(p,rotate(v)),*errors(p,u),*errors(p,w),k,j])
with open('fit.csv','w',newline='') as f:
 o=csv.writer(f);o.writerow('frame,yaw,localRotation,scale,rotationMean,rotationMax,similarityMean,similarityMax,warp10Mean,warp10Max,warp5Mean,warp5Max,minJac10,minJac5'.split(','))
 for r in rows:o.writerow([round(x,5) for x in r])
for r in (rows[24],rows[72]):print([round(x,3) for x in r])
for i in (4,6,8,10):print(i,st.mean(r[i] for r in rows),max((r[i+1],r[0]) for r in rows))
print(min(r[-2] for r in rows),min(r[-1] for r in rows),min(a),max(a))
def shape(yaw,side):
 a=min(yaw,0) if side>0 else max(yaw,0)
 d=outline(a);v=fit(d)
 return [d,rotate(v/abs(v)),estimate(a,10)[0],estimate(a,5)[0]]
with open('steps.csv','w',newline='') as f:
 o=csv.writer(f);o.writerow('from,to,side,baseStep,rotationStep,warp10Step,warp5Step,rotStepError,warp10StepError,warp5StepError'.split(','))
 for s in [-1,1]:
  prev=shape(a[0],s);res=[]
  for i,yaw in enumerate(a[1:]):
   cur=shape(yaw,s)
   ds=[[x-y for x,y in zip(u,v)] for u,v in zip(cur,prev)]
   line=[max(map(abs,row)) for row in ds]+[errors(row,ds[0])[1] for row in ds[1:]]
   res.append(line)
   o.writerow([i,i+1,s,*[round(x,5) for x in line]])
   prev=cur
  print('step peaks',s,[round(max(x),3) for x in zip(*res)])
with open('keys.csv','w',newline='') as f:
 o=csv.writer(f);o.writerow('hairYaw,screenSide,rotationDeg,index,rootRelativeX,rootRelativeY,warpDx,warpDy'.split(','))
 for side in (-1,1):
  for deg in (0,10,20,30,35):
   phi,q=keys[-side*deg]
   for i,(z,h) in enumerate(zip(grid,q)):
    o.writerow([-side*deg,side,round(side*math.degrees(phi),5),i,round(side*(z-origin).real,5),round((z-origin).imag,5),round(side*h.real,5),round(h.imag,5)])
print('yaw deviation',max((abs(x-y),i) for i,(x,y) in enumerate(zip(a,b))))
print('face driver max',max((errors(outline(x),estimate(y,5)[0])[1],i) for i,(x,y) in enumerate(zip(a,b))))
with open('outlines.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow(['frame','method','x','y'])
 for i in [24,60,72,84]:
  for j,p in enumerate(shape(a[i],1 if a[i]<0 else -1)):
   for z in p:w.writerow([i,j,round(z.real*(-1 if a[i]>0 else 1),4),round(z.imag,4)])
