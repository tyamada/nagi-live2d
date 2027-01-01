from pathlib import Path
import math as m,csv,hashlib,json,sys,statistics as st
D=Path(sys.argv[1]) if len(sys.argv)>1 else Path('..')
P=D/'trio-temple-imagegen-v5'
def read(p):return list(csv.DictReader(p.open(encoding='utf-8-sig')))
def out(name,header,rows):
 with open(name+'.csv','w',newline='') as f:
  w=csv.writer(f);w.writerow(header.split());w.writerows([[round(x,7) if isinstance(x,float) else x for x in row] for row in rows])
views=read(P/'manifest.csv')
angles=[float(r['hair']) for r in read(D/'trio-temple-design-v1/angles.csv')]
assert len(views)==16 and len(angles)==97
for v in views:assert hashlib.sha256((P/v['file']).read_bytes()).hexdigest()==v['sha256']
runs={}
for r in read(P/'runs.csv'):
 a,b=int(r['left']),int(r['right'])
 runs.setdefault((int(r['id']),r['hair']),[]).append(((a+b)/2,int(r['y']),int(r['count'])))
shapes=read(P/'shapes.csv')
keys=[0,12,23,24,36,48,60,72,84,96]
original=angles[:]
def rate(i):
 if i==0 or i==len(keys)-1:return 0
 a,b,c=keys[i-1:i+2]
 u=(original[b]-original[a])/(b-a);v=(original[c]-original[b])/(c-b)
 return 2*u*v/(u+v) if u*v>0 else 0
for k,(a,b) in enumerate(zip(keys,keys[1:])):
 for f in range(a,b):
  t=(f-a)/(b-a)
  angles[f]=original[a]+(original[b]-original[a])*t*t*(3-2*t)+(b-a)*t*(1-t)*((1-t)*rate(k)-t*rate(k+1))
def avg(r,t,k):
 i=round((len(r)-1)*t)
 return st.mean(q[k] for q in r[max(i-3,0):i+4])
def sample(i,h,t):
 r=runs[i,h];return avg(r,t,0),r[0][1]+t*(len(r)-1),avg(r,t,2)
def smooth(a):
 return [a[0]]+[(a[j-1]+2*a[j]+a[j+1])/4 for j in range(1,len(a)-1)]+[a[-1]]
def rot(p,deg):
 x,y,z=p;c=m.cos(m.radians(deg));s=m.sin(m.radians(deg));return (x*c+z*s,y,z*c-x*s)
def length(L):return sum(m.dist(a,b) for a,b in zip(L,L[1:]))
def mean(a):return sum(a)/len(a)
def lerp(a,b,t):return [x+(y-x)*t for x,y in zip(a,b)]
def at(L,t):
 u=min(16,max(0,t*16));i=min(15,int(u));return lerp(L[i],L[i+1],u-i)
# Head space: right of frontal image, up, anterior. Origin at scalp apex.
A=[];B=[];C=[];W=[]
for j in range(17):
 t=j/16
 front=[sample(0,h,t) for h in ['T1','T2']]
 diag=[sample(7,'T1',t),sample(1,'T2',t)]
 side=[sample(6,'T1',t),sample(2,'T2',t)]
 x=(front[1][0]-front[0][0])/2
 z=(side[0][0]-183+246-side[1][0])/2
 d=(diag[1][0]-diag[0][0])/2
 # residual shared by transverse and sagittal coordinates
 e=(d-(x-z)/m.sqrt(2))/2/m.sqrt(2)
 A.append(x+e);C.append(z-e)
 B.append(38-mean([q[1] for q in front+diag+side]))
 W.append(mean([q[2]/f for pair,f in [(front,.34),(diag,.905),(side,.94)] for q in pair]))
for _ in range(2):A,B,C,W=map(smooth,[A,B,C,W])
W=[max(.8,w*61/max(W)) for w in W];W[0]=W[-1]=1
# Estimate yaw pivot using measured near ear only (no hair observations).
earfit=[]
for i in range(8,16):
 angle=float(views[i]['nominalAngle'])
 if not angle:continue
 sign=1 if angle<0 else -1
 ear=float(shapes[2*i+(sign+1)//2]['earX'])
 c=m.cos(m.radians(angle));si=m.sin(m.radians(angle))
 earfit.append((si,ear-221-sign*132*c))
pivot=sum(a*b for a,b in earfit)/sum(a*a for a,b in earfit)
print("pivot",pivot)
def move(p,angle):
 x,y,z=rot((p[0],p[1],p[2]+pivot),angle);return x,y,z-pivot
out('anchor','pivotZ',[[ -pivot ]])
chains={};bones=[];nodes=[];poses=[];projs=[];checks=[];moves=[];ref={}
for h,s in [('T1',-1),('T2',1)]:
 L=[(s*x,y,z) for x,y,z in zip(A,B,C)];chains[h]=L
 for j,p in enumerate(L):
  nodes.append([h,j,*p,W[j],s*.34,0,-m.sqrt(1-.34**2)])
  if j:bones.append([h+'_%02d'%j,'HeadAnchor' if j==1 else h+'_%02d'%(j-1),*L[j-1],*p,m.dist(L[j-1],p)])
 for f,a in enumerate(angles):
  for j,p in enumerate(L):
   q=move(p,a);err=abs(m.dist(q,move(L[j-1],a))-m.dist(p,L[j-1])) if j else 0
   assert err<1e-10
   poses.append([f,a,h,j,*q,err])
 for i,v in enumerate(views):
  angle=float(v['nominalAngle']) if i<8 else angles[int(v['pose'][-3:])]
  assert abs(angle-float(v['nominalAngle']))<.001
  R=[(rot if i<8 else move)(p,angle) for p in L]
  cx={2:246,6:183}.get(i,221);F=[(cx+x,38-y) for x,y,z in R]
  width=[abs(rot((s*.34,0,-m.sqrt(1-.34**2)),angle)[0])*w for w in W]
  r=runs.get((i,h));o=shapes[2*i+(s+1)//2]
  assert o['lock']==h and int(o['id'])==i
  mode='hidden' if not r else 'edge' if int(o['maxWidth'])<18 else 'main'
  for j,(x,y) in enumerate(F):projs.append([i,h,mode,j,x,y,R[j][2],width[j]])
  row=[i,v['pose'],v['view'],h,mode,angle,length(F),max(width),R[0][2],R[8][2],R[-1][2]]
  if not r:checks.append(row+['']*12);continue
  # Compare at identical image heights, not stretched to match visible extents.
  dist=[];dw=[];inside=0
  for x,y,w in r:
   t=(y-F[0][1])/(F[-1][1]-F[0][1])
   if 0<=t<=1:
    dx=abs(at(F,t)[0]-x);dist.append(dx);dw.append(abs(at([[u] for u in width],t)[0]-w));inside+=dx<=w/2
  root,tip=[(float(o[p+'X']),float(o[p+'Y'])) for p in ['root','tip']]
  ear=[F[-1][k]-float(o['ear'+'XY'[k]]) for k in [0,1]] if o['earX'] else ['','']
  checks.append(row+[float(o['arc2D']),int(o['maxWidth']),mean(dist),max(dist),mean(dw),inside/len(dist),m.dist(F[0],root),m.dist(F[-1],tip),*ear,o['tipDxEar'],o['tipDyEar']])
  if i>=8:ref[h,i]=(F,root,tip,mode)
 for i in range(8,15):
  a,u,v,k=ref[h,i];b,U,V,K=ref[h,i+1]
  moves.append([h,views[i]['pose'],views[i+1]['pose'],k,K,m.dist(a[0],b[0]),m.dist(u,U),m.dist(a[-1],b[-1]),m.dist(v,V),max(map(m.dist,a,b))])
out('nodes','strand index x y z width widthX widthY widthZ',nodes)
out('bones','name parent x0 y0 z0 x1 y1 z1 restLength',bones)
out('poses','frame yaw strand index x y z lengthError',poses)
out('projection','id strand mode index x y depth width',projs)
out('compare','id pose view strand mode yaw arc width rootZ midZ tipZ observedArc observedWidth meanDx maxDx meanWidthError insideRate rootDist tipDist tipDxEar tipDyEar artDxEar artDyEar',checks)
out('intervals','strand start end fromMode toMode boneRoot artRoot boneTip artTip maxJoint2D',moves)
out('motion','frame degrees inputAngle maxStep3D maxSecond3D',[[f,a,original[f],max(m.dist(move(p,a),move(p,angles[f-1])) for p in chains['T1']) if f else 0,max(m.dist(move(p,a),lerp(move(p,angles[f-1]),move(p,angles[f+1]),.5))*2 for p in chains['T1']) if 0<f<96 else 0] for f,a in enumerate(angles)])
print('length',length(L),'nodes',L[0],L[8],L[16])
for mode in ['main','edge']:
 rr=[r for r in checks if r[4]==mode];print(mode,len(rr),[round(mean([r[j] for r in rr]),3) for j in [13,15,16,17,18]])

# Closest approach to the estimated ear apex, including both edges of the guide.
ear=[]
for h,s in [('T1',-1),('T2',1)]:
 e=(132*s,-210,0)
 axis=(s*.34,0,-m.sqrt(1-.34**2))
 for j in range(257):
  t=j/256
  point=at(chains[h],t)
  width=at([[w] for w in W],t)[0]
  along=sum((a-b)*c for a,b,c in zip(e,point,axis))
  off=min(width/2,max(-width/2,along))
  near=[x+off*u for x,u in zip(point,axis)]
  ear.append([h,t,*point,m.dist(point,e),m.dist(near,e),near[2],point[1]-e[1]])
out('ear','strand t x y z axisDistance guideDistance guideZ heightAboveEar',ear)
print('ear minimum',min(ear,key=lambda a:a[6]))
