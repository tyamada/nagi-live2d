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
  angles={'Chest':sh,'Collar':sh,'Head':-.55*sh}
  for side,s in [('R',1),('L',-1)]:
   a=wave if s==1 else 0;b=reach if s==1 else 0
   angles['Shoulder.'+side]=s*(3.1*w-2.8*bow)
   angles['Elbow.'+side]=-s*(6*bow+1.2*w)-10*a-3*b-7*drop*s*(s==1)
   angles['Wrist.'+side]=s*(1.7*w-1.5*bow)+17*a+33*b-13*drop*(s==1)
   angles['Palm.'+side]=s*(-2*bow)+22*a+42*b-10*drop*(s==1)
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
  print(id,w,bow,*[k for n in ['Lumbar','Collar','Head','Shoulder.R','Elbow.R','Wrist.R','Shoulder.L','Elbow.L','Wrist.L','Knee.R','Ankle.R','Knee.L','Ankle.L'] for k in [*project(p[n]),*project(result[n]),ang[n]]],ang['Palm.R'],ang['Palm.L'],file=out)
Path('motion.json').write_text(json.dumps(doc,separators=(',',':')))
