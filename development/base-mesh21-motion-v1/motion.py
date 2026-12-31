from pathlib import Path
import csv,sys,json,math
from math import sin,cos,radians,dist
d=Path(sys.argv[1])/'base-body-v1'
j=json.loads((d/'skeleton-v5/skeleton.json').read_text())['j']
doc=json.loads((d/'motion-v5/frames.json').read_text())
names=doc['names']
unit=1442/169
def mix(t,*pairs):
 for (a,x),(b,y) in zip(pairs,pairs[1:]):
  if a<=t<=b:
   u=(t-a)/(b-a);return x+(y-x)*u*u*(3-2*u)
 return 0
def project(a):return (592+a[0]*unit,1529-a[2]*unit)
def at(n):return 11+names.index(n)*3
out=open('transforms.txt','w')
log=csv.writer(open('skeleton.csv','w',newline=''),lineterminator='\n');log.writerow(['pose','lengthCm','maxStepCm','joint','secondCm','maxCorrectionCm','joint2'])
pt={}
for m,frames in doc['out'].items():
 last=older=None
 for i,f in enumerate(frames):
  p={n:f[at(n):at(n)+3] for n in names}
  id=m+'-%03d'%i
  w=mix(i,(0,0),(12,1),(len(frames)-13,1),(len(frames)-1,0))
  sh=mix(i,(0,0),(15,3.0),(28,0),(50,-1.2),(68,-3.15),(85,-3.0),(102,0)) if m=='shift' else 0
  wave=mix(i,(23,0),(34,.35),(41,1),(49,1),(65,0)) if m=='wave' else 0
  reach=mix(i,(16,0),(19,.26),(22,.6),(25,1),(30,.45),(39,0)) if m=='explain' else 0
  bow=mix(i,(0,0),(16,.1),(28,.58),(40,1),(56,.7),(64,.28),(80,0)) if m=='bow' else 0
  drop=mix(i,(49,0),(64,1),(74,0)) if m=='wave' else 0
  sweep=mix(i,(51,0),(58,1),(63,0)) if m=='wave' else 0
  offer=mix(i,(15,0),(25,1),(37,0)) if m=='explain' else 0
  close=mix(i,(28,0),(40,1),(55,1),(65,0)) if m=='bow' else 0
  waist=mix(i,(0,0),(15,2.1),(28,0),(68,0),(85,-2.85),(102,0)) if m=='shift' else 0
  if m=='shift' and 15<i<28:
   u=(i-15)/13
   u=.78*u+.22*u*u*(3-2*u)
   waist=2.1*(1-u)
   sh=3*(1-u)
  sh-=waist*1.15
  if m=="shift":waist+=mix(i,(0,0),(15,.56),(28,0))
  angles={'Chest':sh,'Collar':sh,'Head':-.55*sh}
  for side,s in [('R',1),('L',-1)]:
   a=wave if s==1 else 0;b=reach if s==1 else 0
   angles['Shoulder.'+side]=s*(3.1*w-2.8*bow)
   angles['Elbow.'+side]=-s*(6*bow+1.2*w)-10*a-3*b-7*drop*s*(s==1)
   angles['Wrist.'+side]=s*(1.7*w-1.5*bow)+17*a+33*b-13*drop*(s==1)
   angles['Palm.'+side]=s*(-2*bow)+22*a+42*b-10*drop*(s==1)
   angles['Knee.'+side]=-s*1.25*close
   angles['Ankle.'+side]=-s*.9*close
   angles['Ball.'+side]=angles['Heel.'+side]=0
  angles['Elbow.R']+=19*sweep-9*offer
  angles['Wrist.R']-=22*sweep-14*offer
  angles['Palm.R']+=66*offer+14*sweep
  if m=='wave':
   brake=mix(i,(48,0),(55,-9),(62,0))
   brake+=mix(i,(52,0),(55,-1.4),(60,2.0),(65,0))
   angles['Wrist.R']+=brake
   angles['Palm.R']+=brake
  arc=mix(i,(47,0),(56,1),(59,0)) if m=='wave' else 0
  tuck=mix(i,(0,0),(15,1),(28,0)) if m=='shift' else 0
  grip=mix(i,(21,0),(25,1),(32,0)) if m=='explain' else 0
  place=mix(i,(22,0),(25,1),(32,0)) if m=='explain' else 0
  angles['Elbow.R']+=11*arc+3*place
  angles['Wrist.R']+=-11*arc-9*place
  angles['Palm.R']-=11*arc+6*grip
  for side,s in [('R',1),('L',-1)]:
   angles['Elbow.'+side]-=s*2.2*tuck
   angles['Wrist.'+side]-=s*(5 if s==1 else 7.8)*tuck
  result={};ang={}
  def solve(n):
   if n in result:return result[n]
   parent=j[n]['parent'];v=p[n]
   if not parent:result[n]=v;ang[n]=0;return v
   origin=solve(parent)
   t=ang[n]=radians(angles[n]) if n in angles else ang[parent]
   x,y,z=[a-b for a,b in zip(v,p[parent])]
   result[n]=[origin[0]+x*cos(t)+z*sin(t),origin[1]+y,origin[2]+z*cos(t)-x*sin(t)]
   return result[n]
  for n in names:solve(n)
  # Translate pelvis and spine, solving each knee on its original two-sphere intersection.
  if waist:
   for n in names:
    if names.index(n)<25 or n.startswith(('Thumb','Index','Little','Middle','Ring')):
     result[n]=[result[n][0]+waist,*result[n][1:]]
   for side in 'RL':
    h,k,a=[n+'.'+side for n in ('Hip','Knee','Ankle')]
    u,v=dist(p[h],p[k]),dist(p[k],p[a])
    L=dist(result[h],result[a])
    assert abs(u-v)<L<=u+v
    axis=[(x-y)/L for x,y in zip(result[a],result[h])]
    q=(u*u-v*v+L*L)/(2*L)
    diff=[x-y for x,y in zip(p[k],result[h])]
    dot=sum(x*y for x,y in zip(diff,axis))
    perp=[x-dot*y for x,y in zip(diff,axis)]
    norm=math.sqrt(u*u-q*q)/math.hypot(*perp)
    result[k]=[x+q*y+norm*z for x,y,z in zip(result[h],axis,perp)]
  # Preserve segment length while turning the forearm into depth.
  yaw=mix(i,(50,0),(58,1),(59,1),(68,0))*radians(13) if m=='wave' else 0
  depth=mix(i,(46,0),(57,1),(63,0)) if m=='wave' else 0
  yaw+=radians(19*depth+12*place)
  if yaw:
   ex,ey,ez=result['Elbow.R']
   wx,wy,wz=result['Wrist.R']
   dx,dy=wx-ex,wy-ey
   offset=[dx*(cos(yaw)-1)-dy*sin(yaw),dx*sin(yaw)+dy*(cos(yaw)-1),0]
   for n in names:
    if n.endswith('.R') and n.startswith(('Wrist','Palm','Thumb','Index','Middle','Ring','Little')):
     result[n]=[a+b for a,b in zip(result[n],offset)]
  # Turn the upper arm toward the viewer and counterrotate the forearm.
  fold=mix(i,(53,0),(60,1),(66,0)) if m=='wave' else 0
  upper=lower=0
  for start,end,angle in [('Shoulder.R','Elbow.R',34*fold),('Elbow.R','Wrist.R',-15*fold)]:
   if not angle:continue
   x,y,z=result[start];u,v,_=result[end]
   a=radians(angle)
   dx=(u-x)*(cos(a)-1)-(v-y)*sin(a)
   dy=(u-x)*sin(a)+(v-y)*(cos(a)-1)
   if start=='Shoulder.R':upper=dx
   else:lower=dx
   for n in names:
    if (n==end or (n=='Wrist.R' and start=='Shoulder.R') or (n.endswith('.R') and n.startswith(('Palm','Thumb','Index','Middle','Ring','Little')))):
     result[n]=[result[n][0]+dx,result[n][1]+dy,result[n][2]]
  # Rotate each phalanx toward depth without changing its vertical reach.
  if offer:
   before=result.copy()
   def bend(n):
    if n=='Palm.R':return result[n]
    parent=j[n]['parent']
    origin=bend(parent)
    x,y,z=[a-b for a,b in zip(before[n],before[parent])]
    xx=x*(1-.36*offer*y*y/(y*y+.2))
    yy=math.copysign(math.sqrt(y*y+x*x-xx*xx),y)
    # Uncurl the last two joints while keeping each phalanx rigid.
    a=radians(grip*(9 if 'End' in n else 16 if 'Tip' in n else 0)) if not n.startswith('Thumb') else 0
    if n.startswith('Little'):
     inset=radians(12*mix(i,(22,0),(27,1),(28,1),(33,0)))
     xx,yy=xx*cos(inset)-yy*sin(inset),xx*sin(inset)+yy*cos(inset)
    result[n]=[origin[0]+xx,origin[1]+yy*cos(a)+z*sin(a),origin[2]+z*cos(a)-yy*sin(a)]
    return result[n]
   for n in names:
    if n.endswith('.R') and n.startswith(('Thumb','Index','Middle','Ring','Little')):bend(n)
  chin=(result['Chin'][0]-result['Head'][0])*unit if m=='turn' else 0
  if w==0:result=p.copy()
  error=max(abs(dist(result[n],result[j[n]['parent']])-dist(p[n],p[j[n]['parent']])) for n in names[1:])
  assert error<1e-9
  step,which=max((dist(last[n],result[n]),n) for n in names) if last else (0,'')
  acc=max(dist([a+c for a,c in zip(result[n],older[n])],[2*b for b in last[n]]) for n in names) if older else 0
  delta,who=max((dist(result[n],p[n]),n) for n in names)
  if i in [0,len(frames)-1]:assert delta<1e-8
  log.writerow([id,error,step,which,acc,delta,who])
  older,last=last,result
  pt[id]={n:project(result[n]) for n in names}
  for n in names:f[at(n):at(n)+3]=result[n]
  print(id,w,bow,*[k for n in ['Lumbar','Collar','Head','Shoulder.R','Elbow.R','Wrist.R','Shoulder.L','Elbow.L','Wrist.L','Knee.R','Ankle.R','Knee.L','Ankle.L'] for k in [*project(p[n]),*project(result[n]),ang[n]]],ang['Palm.R'],ang['Palm.L'],waist*unit,close,offer,(offset[0] if yaw else 0)*unit+lower*unit,upper*unit,chin,tuck,grip,arc,file=out)
Path('motion.json').write_text(json.dumps(doc,separators=(',',':')))
