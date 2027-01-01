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
# Curved visible surfaces; coordinates in the same head-local units as v1.
def weight(f,keys):
 for (a,x),(b,y) in zip(keys,keys[1:]):
  if a<=f<=b:
   t=(f-a)/(b-a);return x+(y-x)*t*t*(3-2*t)
 return 0.
def bend(f):return weight(f,[(48,0),(60,11),(72,5),(84,3),(96,0)])
def clearance(f):return weight(f,[(48,0),(53,1),(60,0),(72,1),(86,1),(96,0)])
def sweep(f):
 # Keep the measured poses; spread the change across the intervening frames.
 v=weight(f,[(10,0),(23,1),(24,1),(38,0)])
 if 12<f<23:return weight(12,[(10,0),(23,1)])+sum([.090,.105,.100,.085,.080,.082,.095,.109,.088,.065][:f-12])
 if 24<f<36:return 1-sum([.025,.055,.080,.100,.100,.090,.080,.075,.075,.085,.095][:f-24])
 return v
def swing(p,c,d):
 u=m.radians(d);x,y,z=p;X,Y,_=c
 return (X+(x-X)*m.cos(u)-(y-Y)*m.sin(u),Y+(x-X)*m.sin(u)+(y-Y)*m.cos(u),z)
def posed(h,j,f):
 p=chains[h][j]
 if h=='T1' and j>8:p=swing(p,chains[h][8],bend(f))
 return move(p,angles[f])
prior=read(D/'trio-temple-skeleton-v8/bands.csv')
profileY={2:[140,148,158,170,185,201,216,230,242,251,252,255,260,265,270,280,290],6:[122,131,144,160,180,197,213,225,236,237,241,245,248,249,255,265,275]}
raw={(int(r['id']),r['hair'],int(r['y'])):(int(r['left'])-.5,int(r['right'])+.5) for r in read(P/'runs.csv')}
gaps={2:[(247,255),(246,258),(243,260)],6:[(190,202),(189,205),(187,207),(186,208),(184,210),(183,211),(182,212),(181,214),(180,215),(179,216),(179,217),(178,218)]}
rear={};patch=[]
for i,h,start,sign,cx in [(2,'T2',251,1,246),(6,'T1',236,-1,183)]:
 rear[i]=[[],[]]
 for k in range(len(gaps[i])+2):
  y=start+k
  lo,hi=raw[i,h,y]
  if k==0:l,r=(250,hi) if i==2 else (lo,196)
  elif k==len(gaps[i])+1:l=r=261 if i==2 else 177
  else:
   a,b=gaps[i][k-1]
   l,r=(b+.5,hi) if i==2 else (lo,a-.5)
  for n,x in enumerate((l,r)):
   rear[i][n].append((x,y))
   patch.append([i,h,2*k+n,sign*112,38-y,sign*(cx-x),x,y])
out('profile','id strand index x y z screenX screenY',patch)
def guide(h,j,side,key):
 sign=-1 if h=='T1' else 1
 p=chains[h][j];t=j/16
 n=(sign*.34,0,-m.sqrt(1-.34**2))
 b=[v+side*W[j]*u/2 for v,u in zip(p,n)]
 if key=='base':return b
 if key in ('approach','turnIn','turnOut'):
  i,f={'approach':(8,12),'turnIn':(9,23),'turnOut':(10,24)}[key]
  x,y,w=sample(i,h,t)
  o=shapes[2*i+1]
  if j in (0,16):x,w=float(o['rootX' if not j else 'tipX']),1
  prev=prior[(2*i+1)*17+j]
  n='1' if side<0 else '2'
  dx=x+side*w/2-float(prev['x'+n])
  dy=float(prev['y'+n])-y
  return [v+d for v,d in zip(b,rot((dx,dy,4.5*m.exp(-((j-12)/1.8)**2) if i==8 and side==1 else 0),-angles[f]))]
 if key in ('peakRoot','recover','crossing'):
  i,f={'peakRoot':(10,24),'recover':(11,36),'crossing':(12,48)}[key]
  a=angles[f]
  q=guide(h,j,side,'guard')
  if h=='T2':q=lerp(q,guide(h,j,side,'sweep'),sweep(f))
  X,Y,Z=move(q,a)
  x,y,w=sample(i,h,t)
  o=shapes[2*i+int(h=='T2')]
  if j in (0,16):x,w=float(o['rootX' if not j else 'tipX']),1
  if key=='peakRoot':
   dx=(float(o['rootX'])-221-X) if j==0 else max(-.45,min(.45,x-221+side*w/2-X))
   dy=0
  else:
   dx=x-221+sign*side*w/2-X
   dy=38-y-Y
  return [v+d*(2 if key=='peakRoot' else 1) for v,d in zip(b,rot((dx,dy,0),-a))]
 if key.startswith('ease'):
  return [v+d for v,d in zip(b,offset.get((h,int(key[4:]),j,side),(0,0,0)))]
 if key in ('guard','profile','oblique'):
  k=m.exp(-((j-12)/1.7)**2) if 9<=j<=15 and side==1 else 0
  if key=='profile':
   i,cx,start=(2,246,251) if sign==1 else (6,183,236)
   y=profileY[i][j]
   x,_,w=runs[i,h][y-profileY[i][0]]
   if j in (0,16):x,w=float(shapes[2*i+int(sign==1)]['rootX' if not j else 'tipX']),1
   sx=x+sign*side*w/2
   if 0<y-start<=len(gaps[i]):
    a,c=gaps[i][y-start-1]
    l,r=raw[i,h,y]
    sx=(l,a-.5)[int(side>0)] if sign==1 else (r,c+.5)[int(side>0)]
   return sign*max(sign*b[0],weight(y,[(120,105),(215,152),(290,152)])),38-y,sign*(cx-sx)
  if key=='oblique':
   i=1 if sign==1 else 7
   a=-45*sign
   heights={1:[125,136,149,163,178,191,205,218,228,234,247,248,253,261,269,277,285],
            7:[129,140,153,166,181,195,209,219,226,238,245,253,255,263,273,281,289]}
   y=heights[i][j]
   x,_,w=runs[i,h][y-heights[i][0]]
   if j in (0,16):x,w=float(shapes[2*i+int(sign==1)]['rootX' if not j else 'tipX']),1
   z=rot(b,a)[2]+(20 if i==1 else 21)*m.exp(-((j-11.6)/2.2)**2)*(1 if side==1 else .45)
   return rot((x-221+sign*side*w/2,38-y,z),-a)
  return b[0],b[1],b[2]+6*k
 if key in ('outgoing','incoming'):
  # Shift the endpoints of the narrow shared rim without changing its depth.
  i,f,scale=(9,23,6) if key=='outgoing' else (10,24,4)
  o=shapes[2*i]
  a=angles[f]
  middle=lerp(guide(h,j,-1,'rim'),guide(h,j,1,'rim'),.5)
  x,y,z=move(middle,a)
  dx=lerp([float(o['rootX'])],[float(o['tipX'])],t)[0]-221-x-6.71*m.sin(m.pi*t)
  if j not in (0,16):
   X,Y,width=sample(i,h,t)
   x=move(guide(h,j,side,'rim'),a)[0]
   dx=X-221+side*width/2-x
  dy=38-float(o['rootY'])-t*(float(o['tipY'])-float(o['rootY']))-y
  return [v+scale*d for v,d in zip(b,rot((dx,dy,(1 if i==9 else -1)*.65*t*t),-a))]
 if key in ('near60','release84','exitView','entry','returning','far16','far31'):
  i,f,orient={'near60':(13,60,-1),'release84':(15,84,1),'exitView':(11,36,-1),'entry':(8,12,-1),'returning':(15,84,-1),'far16':(13,60,1),'far31':(14,72,1)}[key]
  a=angles[f];d=bend(f) if h=='T1' else 0
  x,y,w=sample(i,h,t)
  o=shapes[2*i+int(h=='T2')]
  if j in (0,16):x,w=float(o['rootX' if not j else 'tipX']),1
  q=guide(h,j,side,'guard')
  if key=='returning' and side==1:q=(q[0],q[1],q[2]+2*m.exp(-((j-12)/1.5)**2))
  depth=move(swing(q,chains[h][8],d if j>=8 else 0),a)[2]
  if key=="entry":depth-=10*m.exp(-(j/4)**2)+7*m.exp(-((16-j)/3)**2)
  if key=='exitView':depth-=10*m.exp(-(j/4)**2)+7*m.exp(-((16-j)/3)**2)
  target=move((x-221+orient*side*w/2,38-y,depth),-a)
  if key in ('entry','exitView'):
   base=lerp(q,guide(h,j,side,'rim'),rim(f))
   return [x+y-z for x,y,z in zip(b,target,base)]
  if j==8:
   return lerp(chains[h][8],swing(target,chains[h][8],-d/2),1/m.cos(m.radians(d/2)))
  return swing(target,chains[h][8],-d) if j>8 else target
 if key=='rim':
  a=-31.1
  x=72.08-2.75*t-6.71*m.sin(m.pi*t)
  return move((x-221+side*2.5*m.sin(m.pi*t)**.8,38-158.5-83*t,move(b,a)[2]+12*m.exp(-((16-j)/3.5)**2)),-a)
 if key=='arc':
  a=31
  x,y,w=sample(14,h,t)
  if j==0:x,w=171.5,1
  if j==16:x,w=170.83,1
  depth=move(swing(b,chains[h][8],5 if j>=8 else 0),a)[2]
  target=move((x-221-side*w/2,38-y,depth),-a)
  if j==8:
   target=swing(target,chains[h][8],-2.5)
   return lerp(chains[h][8],target,1/m.cos(m.radians(2.5)))
  return swing(target,chains[h][8],-5) if j>8 else target
 if key in ['frontL','frontR']:
  a=-45 if key=='frontL' else 45
  if a*sign<0:return b
  arc=m.sin(m.pi*t)
  x,y=(64.83-t-5.83*arc,168+80*t) if sign<0 else (377-.5*t+3.25*arc,177+60*t)
  return rot((x-221+side*sign*2*arc**.55,38-y,rot(p,a)[2]),-a)
 if key=='clearance':
  k=m.exp(-((j-12)/1.6)**2) if 9<=j<=15 else 0
  return b[0],b[1]+4*k,b[2]-1.5*k
 if key=='sweep':
  # Anchor the visible upper arc above the ear, tapering to the original tip.
  a=-31.1
  x,y,z=move(p,a)
  X=lerp([295,106],[279.5,275],t)
  x=X[0]+44*m.sin(m.pi*t)-221
  y=38-X[1];w=35*m.sin(m.pi*t)**.76*(.74+.52*t)
  x+=side*w/2
  return move((x,y,z),-a)
 a={'left':-135,'right':135,'back':180}[key]
 x,y,z=rot(p,a)
 if key=='back':
  x=-sign*(143+5*m.sin(m.pi*t)-9*t*t)
  y=38-(166+91*t);w=7.5*m.sin(m.pi*t)**.8
 elif a*sign<0:
  x=-sign*(146+10*m.sin(m.pi*t)-24*t*t)
  y=38-(165.5+116*t);w=13.5*m.sin(m.pi*t)**.95*(.58+.88*t)
 else:return p
 return rot((x+side*sign*(-1 if key=="back" else 1)*w/2,y,z),-a)
def rim(f):
 # Ease the first and last 3.5 frames to limit the vertex speed at mid-turn.
 d=f-9 if f<=23 else 38-f
 span=14 if f<=23 else 14
 d=max(0,min(span,d))
 t=min(d,span-d)
 y=(t*t/7 if t<3.5 else t-1.75)/(span-3.5)
 # Distribute rim travel before the fastest yaw. Preserve F12, F23 and F24.
 adjust=[.004,.013,.021,.020,.013,.004,-.003,-.007,-.010,-.009][f-13] if 12<f<23 else 0
 return (y if d<=span/2 else 1-y)+adjust
def arc(f):return weight(f,[(60,0),(72,1),(84,0)])
def weights(h,f):
 r= rim(f) if h=='T1' else 0

 entry=weight(f,[(0,0),(12,1),(23,0)]) if h=='T1' else 0
 returning=weight(f,[(72,0),(84,1),(96,0)]) if h=='T1' else 0
 far16=weight(f,[(48,0),(60,1),(72,0)]) if h=='T2' else 0
 far31=weight(f,[(60,0),(72,1),(84,0)]) if h=='T2' else 0
 c= arc(f) if h=='T1' else 0
 v= sweep(f) if h=='T2' else 0
 outgoing=[.030,.15,.275,.39,.504,.606,.668,.65,.556,.396,1/6][f-13] if h=='T1' and 13<=f<=23 else 0
 incoming=[.25,.435,.545,.60,.575,.50,.40,.29,.175,.08,.02][f-24] if h=='T1' and 24<=f<=34 else 0
 exitView=weight(f,[(24,0),(36,1),(48,0)]) if h=='T1' else 0
 peakRoot=[.5,.83,.95,.85,.6,.32,.1][f-24] if h=='T2' and 24<=f<=30 else 0
 recover=weight(f,[(24,0),(36,1),(48,0)]) if h=='T2' else 0
 crossing=weight(f,[(36,0),(48,1),(60,0)])
 near60=weight(f,[(48,0),(60,1),(72,0)]) if h=='T1' else 0
 release84=weight(f,[(72,0),(84,1),(96,0)]) if h=='T2' else 0
 approach=weight(f,[(0,0),(12,1),(23,0)]) if h=='T2' else 0
 turnIn=weight(f,[(12,0),(23,1),(24,0)]) if h=='T2' else 0
 turnOut=weight(f,[(23,0),(24,1),(36,0)]) if h=='T2' else 0
 return dict(approach=approach,turnIn=turnIn,turnOut=turnOut,near60=near60,release84=release84,peakRoot=peakRoot,recover=recover,crossing=crossing,outgoing=outgoing,incoming=incoming,exitView=exitView,guard=max(0,1-r-c-v-returning-far16-far31-near60-release84),entry=entry,returning=returning,far16=far16,far31=far31,rim=r,arc=c,clearance=clearance(f)*max(0,1-c-returning) if h=='T1' else 0,sweep=v)
offset={}
def ease(h):
 # Project finite differences onto speed/acceleration limits in head-turn space.
 # The four reference times stay fixed. Only intermediate surface vertices move.
 for j in range(17):
  for u in (-1,1):
   src=[move(deform(h,j,u,f),angles[f]) for f in range(37)]
   pts=[list(p) for p in src]
   for iteration in range(2000):
    worst=0
    for coeff,limit in [((-1,1),6.76 if h=='T1' else 6.75),((1,-2,1),1.78 if h=='T1' else 1.48)]:
     for start in range(11,38-len(coeff)):
      terms=list(enumerate(coeff,start))
      diff=[sum(c*pts[f][k] for f,c in terms) for k in range(3)]
      norm=m.hypot(*diff)
      if norm<=limit:continue
      free=[(f,c) for f,c in terms if 12<f<36 and f not in (23,24)]
      if not free:continue
      worst=max(worst,norm-limit)
      scale=(1-limit/norm)/sum(c*c for _,c in free)
      for f,c in free:
       for k in range(3):pts[f][k]-=c*scale*diff[k]
    if worst<.0001:break
   assert worst<.001,(worst,j,u,[(f,round(m.dist(pts[f],pts[f-1]),3),round(2*m.dist(pts[f],lerp(pts[f-1],pts[f+1],.5)),3)) for f in range(12,25)])
   for f in range(13,36):
    if f not in (23,24):
     offset[h,f,j,u]=rot([x-y for x,y in zip(pts[f],src[f])],-angles[f])
 if h=='T2':
  for f,dx in enumerate([.72,1.24,1.14,.72,.33,.1],25):
   for j,t in enumerate([1,.8,.45,.16,.03]):
    for u in (-1,1):
     # Match both visible edges to F24 at the reversal, then ease back.
     dy=[.6,.96,1,.65,.28,.08][f-25]
     if f==25:
      dy=move(deform(h,j,u,25),angles[25])[1]
      dy=-(dy+68) if j==0 else .6-[0,.49,.28,.10,.02][j]/t
     elif f==26:dy-=.42
     elif f==27:dy-=.38
     elif f==28:dy-=.34
     elif f==29:dy-=.14
     elif f==30:dy-=.04
     d=rot((dx*t,dy*t,[.38,.56,.54,.36,.15,.04][f-25]*t),-angles[f])
     offset[h,f,j,u]=[a+b for a,b in zip(offset[h,f,j,u],d)]
 # Restore measured roots, distribute approach, match the vertical hold.
 if h=='T2':
  for f,dx,dy in [(20,.13,-.05),(21,.42,-.16),(22,.72,-.32),(26,-.04,0)]:
   for u in (-1,1):
    d=rot((dx,dy,0),-angles[f])
    offset[h,f,0,u]=[a+b for a,b in zip(offset.get((h,f,0,u),(0,0,0)),d)]
  # Taper approach speed to the measured F23-24 displacement.
  # A one-sample hold attains the projected minimum without position drift.
  targets={19:(301.62,113.30),20:(299.59,111.62),21:(297.96,109.89),22:(296.44,108.26),
           26:(294.04,106.74),27:(295.73,108.41),28:(298.21,110.88),29:(301.33,113.32)}
  for f in [*targets,25]:
   pair=[move(deform(h,0,u,f),angles[f]) for u in (-1,1)]
   cx,cy,_=lerp(*pair,.5)
   for u,p in zip((-1,1),pair):
    if f==25:
     a,b=[move(deform(h,0,u,k),angles[k]) for k in (23,24)]
     shift=(b[0]-p[0],b[1]-p[1],2*b[2]-a[2]-p[2])
    else:
     x,y=targets[f]
     shift=(x-221-cx,38-y-cy,0)
    d=rot(shift,-angles[f])
    offset[h,f,0,u]=[a+b for a,b in zip(offset[h,f,0,u],d)]
  for j in range(1,5):
   for u in (-1,1):
    src={f:move(deform(h,j,u,f),angles[f]) for f in range(23,33)}
    pts={f:list(v) for f,v in src.items()}
    for _ in range(300):
     worst=0
     for f in range(24,32):
      delta=[x-2*y+z for x,y,z in zip(pts[f-1],pts[f],pts[f+1])]
      mag=m.hypot(*delta)
      if mag<=1.60:continue
      free=[(i,c) for i,c in enumerate([1,-2,1],f-1) if 25<=i<=30]
      worst=max(worst,mag-1.60)
      for i,c in free:
       scale=(1-1.60/mag)*c/sum(b*b for _,b in free)
       pts[i]=[a-scale*b for a,b in zip(pts[i],delta)]
     if worst<.0001:break
    assert worst<.001,(j,u,worst)
    for f in range(25,31):
     d=rot([a-b for a,b in zip(pts[f],src[f])],-angles[f])
     offset[h,f,j,u]=[a+b for a,b in zip(offset[h,f,j,u],d)]
 # Fit the two visible front contours independently, feather into motion.
 sign=-1 if h=='T1' else 1
 art=shapes[int(sign==1)]
 for j in range(17):
  x,y,w=sample(0,h,j/16)
  if j in (0,16):x,w=float(art['rootX' if not j else 'tipX']),1
  if j==10:w=20
  for u in (-1,1):
   X,Y,Z=guide(h,j,u,'guard')
   d=(x-221+sign*u*w/2-X,38-y-Y,5*m.exp(-((j-13)/1.5)**2) if u==1 else 0)
   for f in list(range(12))+list(range(85,97)):
    q=min(f,96-f)/12
    scale=1-q**3*(10-15*q+6*q*q)
    offset[h,f,j,u]=[scale*v for v in d]
 print('max easing',max(m.hypot(*v) for v in offset.values()))
def deform(h,j,u,f):
 b=guide(h,j,u,'base')
 p=list(b)
 for name,w in weights(h,f).items():
  if w:p=[x+w*(y-z) for x,y,z in zip(p,guide(h,j,u,name),b)]
 return [x+y for x,y in zip(p,offset.get((h,f,j,u),(0,0,0)))]
def surface(h,i,j,side):
 a=float(views[i]['nominalAngle']);f=int(views[i]['pose'][-3:]) if i>=8 else 0
 p=guide(h,j,side,{1:'frontL',7:'frontR',3:'left',4:'back',5:'right'}.get(i,'base'))
 if i<8:
  if i==0 or (i in (1,2,6,7) and (h=='T1')==(i>=6)):p=guide(h,j,side,{0:'guard',1:'oblique',7:'oblique'}.get(i,'profile'))
  if i==0:p=deform(h,j,side,0)
  q=rot(p,a)
 else:
  p=deform(h,j,side,f)
  if h=='T1' and j>=8:p=lerp(p,swing(p,chains[h][8],bend(f)),.5 if j==8 else 1)
  q=move(p,a)
 return ({2:246,6:183}.get(i,221)+q[0],38-q[1])
def cross(F,y):
 for a,b in zip(F,F[1:]):
  if a[1]<=y<=b[1]:return a[0]+(b[0]-a[0])*(y-a[1])/(b[1]-a[1])
def evaluate(edges,r,extra=None):
 vals=[]
 for x,y,w in r:
  l,u=[cross(g,y) for g in edges]
  if None in [l,u]:continue
  size=abs(l-u)
  if extra and extra[0][0][1]<y<extra[0][-1][1]:
   a,b=[cross(g,y) for g in extra]
   assert max(l,u)<=a or min(l,u)>=b
   size+=b-a
   l,u=min(a,l,u),max(b,l,u)
  vals.append((abs((l+u)/2-x),abs(size-w)))
 return [mean([q[k] for q in vals]) for k in [0,1]]
def full(h,f):return [posed(h,j,f) for j in range(17)]

for h,s in [('T1',-1),('T2',1)]:
 L=[(s*x,y,z) for x,y,z in zip(A,B,C)];chains[h]=L
 ease(h)
 for j,p in enumerate(L):
  nodes.append([h,j,*p,W[j],s*.34,0,-m.sqrt(1-.34**2)])
  if j:bones.append([h+'_%02d'%j,'HeadAnchor' if j==1 else h+'_%02d'%(j-1),*L[j-1],*p,m.dist(L[j-1],p)])
 for f,a in enumerate(angles):
  for j,p in enumerate(L):
   q=posed(h,j,f);err=abs(m.dist(q,posed(h,j-1,f))-m.dist(p,L[j-1])) if j else 0
   assert err<1e-10
   poses.append([f,a,h,j,*q,err])
 for i,v in enumerate(views):
  angle=float(v['nominalAngle']) if i<8 else angles[int(v['pose'][-3:])]
  assert abs(angle-float(v['nominalAngle']))<.001
  R=[rot(p,angle) for p in L] if i<8 else full(h,int(v["pose"][-3:]))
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
    dx=abs(cross(F,y)-x);dist.append(dx);dw.append(abs(at([[u] for u in width],t)[0]-w));inside+=dx<=w/2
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
frames=[[p for h in chains for p in full(h,f)] for f in range(97)]
out('motion','frame degrees inputAngle bend sweep clearance rim arc entry returning far16 far31 outgoing incoming exitView peakRoot recover crossing near60 release84 approach turnIn turnOut guard1 guard2 maxStep3D maxSecond3D',[[f,a,original[f],bend(f),sweep(f),weights('T1',f)['clearance'],weights('T1',f)['rim'],arc(f),weights('T1',f)['entry'],weights('T1',f)['returning'],weights('T2',f)['far16'],weights('T2',f)['far31'],*[weights('T1',f)[k] for k in ('outgoing','incoming','exitView')],weights('T2',f)['peakRoot'],weights('T2',f)['recover'],weights('T1',f)['crossing'],weights('T1',f)['near60'],weights('T2',f)['release84'],*[weights('T2',f)[k] for k in ('approach','turnIn','turnOut')],weights('T1',f)['guard'],weights('T2',f)['guard'],max(map(m.dist,frames[f],frames[f-1])) if f else 0,max(2*m.dist(p,lerp(q,r,.5)) for p,q,r in zip(frames[f],frames[f-1],frames[f+1])) if 0<f<96 else 0] for f,a in enumerate(angles)])
def eases(h):return ['ease'+str(f) for f in sorted({f for (lock,f,j,u),v in offset.items() if lock==h and m.hypot(*v)>1e-8})]
out('keys','strand key index x y z',[[h,k,2*j+n,*guide(h,j,side,k)] for h in chains for k in ['base','guard','profile','oblique','frontL','frontR','left','right','back','crossing']+(['approach','turnIn','turnOut','release84','peakRoot','recover','sweep','far16','far31']+eases(h) if h=='T2' else ['near60','clearance','rim','arc','entry','returning','outgoing','incoming','exitView']+eases(h)) for j in range(17) for n,side in enumerate([-1,1])])
bands=[];stats=[]
for i,v in enumerate(views):
 for h in chains:
  edges=[[surface(h,i,j,u) for j in range(17)] for u in [-1,1]]
  for j,(a,b) in enumerate(zip(*edges)):bands.append([i,h,j,*a,*b])
  r=runs.get((i,h))
  if not r:continue
  old=[z for z in read(D/'trio-temple-skeleton-v13/bands.csv') if z['strand']==h and int(z['id'])==i]
  before=[[(float(z['x'+u]),float(z['y'+u])) for z in old] for u in '12']
  center=[lerp(a,b,.5) for a,b in zip(*edges)]
  o=shapes[2*i+int(h=='T2')]
  endErrors=[m.dist(pt,[float(o[k+'X']),float(o[k+'Y'])]) for k,pt in [('root',center[0]),('tip',center[-1])]]
  stats.append([i,h,*evaluate(before,r),*evaluate(edges,r,rear.get(i)),max(abs(a[0]-b[0]) for a,b in zip(*edges)),max(q[2] for q in r),length(center),float(o['arc2D']),*endErrors])
out('bands','id strand index x1 y1 x2 y2',bands)
out('visible','id strand oldCenterDx oldWidthError centerDx widthError maxWidth artMaxWidth visibleArc artArc rootError tipError',stats)
for n in ['nodes','bones','anchor','poses','projection','intervals']:
 assert read(Path(n+'.csv'))==read(D/('trio-temple-skeleton-v13/'+n+'.csv'))
dynamic=[];vertices=[]
for h,s in [('T1',-1),('T2',1)]:
 prev=older=None
 for f,a in enumerate(angles):
  E=move((132*s,-210,0),a)
  edges=[]
  for u in [-1,1]:
   band=[]
   for j in range(17):
    p=deform(h,j,u,f)
    if h=='T1' and j>=8:p=lerp(p,swing(p,chains[h][8],bend(f)),.5 if j==8 else 1)
    band.append(move(p,a))
   edges.append(band)
  nearest=margin=1e9
  for n in range(257):
   p,q=[at(g,n/256) for g in edges]
   d=[x-y for x,y in zip(q,p)]
   t=sum((x-y)*z for x,y,z in zip(E,p,d))/max(1e-15,sum(x*x for x in d))
   nearest=min(nearest,m.dist(E,lerp(p,q,min(1,max(0,t)))))
   def normalized(pt):
    x,y,z=move(pt,-a)
    return ((x-132*s)/16,(y+254)/44,z/25)
   l,r=normalized(p),normalized(q)
   vec=[y-x for x,y in zip(l,r)]
   u=-sum(x*y for x,y in zip(l,vec))/max(1e-15,sum(x*x for x in vec))
   margin=min(margin,16*(m.hypot(*lerp(l,r,min(1,max(0,u))))-1))
  step=max(m.dist(p,q) for g,b in zip(edges,prev) for p,q in zip(g,b)) if prev else 0
  second=max(2*m.dist(p,lerp(q,r,.5)) for g,b,c in zip(prev,older,edges) for p,q,r in zip(g,b,c)) if older else None
  if older:dynamic[-1][-1]=second
  dynamic.append([h,f,nearest,step,margin,None]);older,prev=prev,edges
  for j in range(17):
   for u in range(2):vertices.append([h,f,2*j+u,*edges[u][j]])
out('vertices','strand frame index x y z',vertices)
out('dynamic','strand frame earApexDistance maxGuideStep earProxyMargin maxSecond',dynamic)
for h in chains:
 rr=[r for r in dynamic if r[0]==h]
 print(h,min(rr,key=lambda r:r[2]),max(rr,key=lambda r:r[3]))

# Corresponding visible endpoints, not necessarily the underlying joints.
travel=[]
for h in chains:
 prev=None
 for i in range(8,16):
  center=[lerp(r[3:5],r[5:7],.5) for r in bands if r[0]==i and r[1]==h]
  o=shapes[2*i+int(h=='T2')]
  pts=[center[0],center[-1]]+[[float(o[k+'X']),float(o[k+'Y'])] for k in ['root','tip']]
  if prev:travel.append([h,views[i-1]['pose'],views[i]['pose'],*map(m.dist,prev,pts)])
  prev=pts
out('travel','strand start end visibleRoot visibleTip artRoot artTip',travel)
base=read(D/'trio-temple-skeleton-v13/bands.csv')
for r,b in zip(read(Path('bands.csv')),base,strict=True):
 assert r==b

# Compare ordered endpoints, centerline arc and projected width on every frame.
paths=[]
for rows in [read(D/'trio-temple-skeleton-v13/vertices.csv'),read(Path('vertices.csv'))]:
 frames={}
 for r in rows:
  frames.setdefault((r['strand'],int(r['frame'])),[]).append(tuple(float(r[k]) for k in 'xyz'))
 paths.append(frames)
audit=[]
for key,g in paths[1].items():
 h,f=key
 old=paths[0][key]
 if h=='T1' or not 19<=f<=29:assert old==g
 assert old[2:]==g[2:]
 assert len(g)==34
 row=[h,f]
 for pts in [old,g]:
  center=[lerp(a,b,.5) for a,b in zip(pts[::2],pts[1::2])]
  widths=[(b[0]-a[0])*(1 if h=='T2' else -1) for a,b in zip(pts[::2],pts[1::2])]
  row.extend([221+center[0][0],38-center[0][1],221+center[-1][0],38-center[-1][1],length([p[:2] for p in center]),max(map(abs,widths)),min(widths)])
 if h=='T2' and 60<=f<=84:assert min(widths)>0
 audit.append(row)
assert len(audit)==194
out('trajectory','strand frame '+' '.join(v+k for v in ('v13','v14') for k in ('RootX','RootY','TipX','TipY','Arc','MaxWidth','MinSignedWidth')),audit)

for h,i,sign in [('T2',2,1),('T1',6,-1)]:
 for group in [[[guide(h,j,u,'profile') for j in range(17)] for u in (-1,1)],[[p[3:6] for p in patch if p[0]==i and p[2]%2==n] for n in (0,1)]]:
  margin=min(abs(p[0]-132*sign)-16 for g in group for p in g if p[1]<-177)
  print(h,'lateral ear margin',margin)
  assert margin>0

samples=[]
for h,i,sign in [('T2',1,1),('T1',7,-1)]:
 edges=[[guide(h,j,u,'oblique') for j in range(17)] for u in [-1,1]]
 for j in range(257):
  p,q=[at(edge,j/256) for edge in edges]
  def norm(p):return [(p[0]-sign*132)/16,(p[1]+254)/44,p[2]/25]
  a,b=norm(p),norm(q)
  d=[y-x for x,y in zip(a,b)]
  u=min(1,max(0,-sum(x*y for x,y in zip(a,d))/sum(x*x for x in d)))
  samples.append([i,h,j/256,*p,*q,16*(m.hypot(*lerp(a,b,u))-1)])
 print('ear',min([r for r in samples if r[0]==i],key=lambda r:r[-1]))
assert min(r[-1] for r in samples)>1.1
out('oblique','id strand t x1 y1 z1 x2 y2 z2 earMargin',samples)
for f in range(25,31):
 p=paths[1]['T2',f];prev=paths[1]['T2',f-1]
 assert p[10:]==paths[0]['T2',f][10:]
 for j in (0,1):assert p[j][0]>=prev[j][0] and p[j][1]<=prev[j][1]+1e-6

for h in chains:
 assert paths[1][h,0]==paths[1][h,96]
for f in (23,24):
 for u in (0,1):
  for a,b in zip(paths[0]['T2',f][u],paths[1]['T2',f][u]):
   assert round(a)==round(b)

for f,i in ((23,9),(24,10)):
 a,b=paths[1]['T2',f][:2]
 obs=shapes[2*i+1]
 assert m.dist([221+(a[0]+b[0])/2,38-(a[1]+b[1])/2],[float(obs['rootX']),float(obs['rootY'])])<1e-5
assert max(abs(row[4]-row[6]) for row in travel)<1e-5

metrics=[]
for version,path in zip(('v13','v14'),paths):
 pts=[lerp(*path['T2',f][:2],.5) for f in range(97)]
 for f in range(17,33):
  a,b,c=pts[f-1:f+2]
  metrics.append([version,f,221+b[0],38-b[1],b[2],m.dist(a[:2],b[:2]),m.dist(a,b),2*m.dist(b[:2],lerp(a,c,.5)[:2]),2*m.dist(b,lerp(a,c,.5)),max(m.hypot(*(x-2*y+z for x,y,z in zip(*(path['T2',k][j] for k in (f-1,f,f+1))))) for j in (0,1))])
out('turn','version frame x y z step2D step3D second2D second3D edgeSecond3D',metrics)

steps={r[1]:r[5] for r in metrics if r[0]=='v14'}
assert all(steps[f]>steps[f+1] for f in range(18,25))
assert all(steps[f]<steps[f+1] for f in range(25,30))
assert steps[25]==0
assert abs(metrics[16+24-17][-1]-steps[24])<1e-6
