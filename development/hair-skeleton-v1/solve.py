"""New chains from v60 2D sections. Run in the output directory."""
from pathlib import Path
from math import *
from statistics import mean
import csv,json,itertools,re
src=Path('../hair-model-v60')
def read(f):
 with (src/f).open(encoding='utf8') as stream:yield from csv.DictReader(stream)
def save(name,cols,rows):
 with open(name+'.csv','w',newline='') as f:
  w=csv.writer(f,lineterminator='\n');w.writerow(cols.split())
  for r in rows:w.writerow([round(x,5) if isinstance(x,float) else x for x in r])
views='front left45 left90 left135 back right135 right90 right45'.split()
keys=[a+str(i+1) for a,n in zip('FSLB',[6,4,4,10]) for i in range(n)]
C=[cos(i*pi/4) for i in range(8)];S=[sin(i*pi/4) for i in range(8)]
locks={(r['view'],r['lock']):r for r in read('locks.csv')}
prof={k:{} for k in locks}
for r in read('audit-v60/profiles.csv'):prof[r['view'],r['id']][int(r['y'])]=r
assert len(prof)==192
N=16
def fit(u):
 return sum(x*c for x,c in zip(u,C))/4,-sum(x*s for x,s in zip(u,S))/4
def obs(v,k,i):
 m=locks[v,k];p=prof[v,k];y=float(m['rootY'])+(float(m['tipY'])-float(m['rootY']))*i/N
 r=p.get(round(y)) or p[min(p,key=lambda j:abs(j-y))]
 x=float(m['rootX']) if i==0 else float(m['tipX']) if i==N else (int(r['left'])+int(r['right']))/2
 return x,y,int(r['width']),int(r['soloWidth']),int(r['fullWidth'])
def project(i,node):
 x,y,z,a,b,h=node
 return 496+x*C[i]-z*S[i],y,x*S[i]+z*C[i],sqrt(max(0,a+b*cos(i*pi/2)+h*sin(i*pi/2)))
def sample(k,y):
 a=nodes[k];t=max(0,min(N,(y-a[0][1])*N/(a[-1][1]-a[0][1])));j=min(N-1,int(t))
 return [v+(w-v)*(t-j) for v,w in zip(a[j],a[j+1])]
nodes={};bones=[];sections=[];stats=[];projections=[];checks=[];body=[]
# Landmark centres read independently from v60 front/side drawings. No joint file.
marks={'Head':(0,183,-3),'EarR':(-76,241,-20),'EarL':(76,241,-20),'Neck':(0,326,-8),'ShoulderR':(-113,401,-8),'ShoulderL':(113,401,-8)}
for k in keys:
 chain=nodes[k]=[]
 for j in range(N+1):
  o=[obs(v,k,j) for v in views];x,z=fit([p[0]-496 for p in o]);y=mean(p[1] for p in o)
  # Elliptical horizontal sections fitted to squared diameters.
  widths=[p[2]**2 for p in o];a=mean(widths);b=sum(w*cos(i*pi/2) for i,w in enumerate(widths))/4;h=sum(w*sin(i*pi/2) for i,w in enumerate(widths))/4
  f=min(1,.98*a/max(hypot(b,h),1e-6));b*=f;h*=f
  chain.append([x,y,z,a,b,h])
  sections.append([k,j,x,y,z,sqrt(a+hypot(b,h)),sqrt(a-hypot(b,h)),degrees(atan2(-h,b))/2])
  if j:
   name=k+'_%02d'%j
   bones.append([name,k+'_%02d'%(j-1) if j>1 else 'Scalp',*chain[j-1][:3],x,y,z,dist(chain[j-1][:3],chain[j][:3])])
 for tag,(x,y,z) in marks.items():
  u=sample(k,y);body.append([k,tag,int(chain[0][1]<=y<=chain[-1][1]),u[0]-x,u[1]-y,u[2]-z,dist(u[:3],(x,y,z))])
 for i,v in enumerate(views):
  pts=[project(i,n) for n in chain];q=[obs(v,k,j) for j in range(N+1)]
  for j,(pt,r) in enumerate(zip(pts,q)):projections.append([v,k,j,*pt,*r,dist(pt[:2],r[:2])])
  length=lambda ps:sum(dist(a[:2],b[:2]) for a,b in zip(ps,ps[1:]))
  p=prof[v,k];errs=[];werr=[];mid=[];hid=[];occ=0
  for yy,r in p.items():
   xx,_,zz,ww=project(i,sample(k,yy));l=int(r['left']);u=int(r['right'])
   mid.append(abs(xx-(l+u)/2));werr.append(abs(ww-int(r['width'])))
   errs.append((abs(xx-ww/2-l)+abs(xx+ww/2-u))/2)
   if not int(r['fullWidth']):hid.append(mid[-1])
   occ+=int(r['fullWidth'])
  stats.append([v,k,len(p),max(p)-min(p)+1-len(p),occ,len(hid),length(q),length(pts),mean(mid),mean(werr),mean(errs),mean(hid) if hid else '',dist(pts[0][:2],q[0][:2]),dist(pts[-1][:2],q[-1][:2]),max(mid)])
# Observed exclusive front pixels over a second strand, against fitted centre depth.
for i,v in enumerate(views):
 for a,b in itertools.permutations(keys,2):
  total=bad=tie=0
  for yy,r in prof[v,a].items():
   s=prof[v,b].get(yy)
   if s is None or not r['runs'] or int(r['left'])>int(s['right']) or int(r['right'])<int(s['left']):continue
   n=sum(max(0,min(int(x)+run.count('h')-1,int(s['right']))-max(int(x),int(s['left']))+1) for x,run in re.findall(r'M(\d+) \d+((?:h1)+)',r['runs']))
   if n:
    dz=project(i,sample(a,yy))[2]-project(i,sample(b,yy))[2]
    total+=n;bad+=n*(dz< -2);tie+=n*(abs(dz)<=2)
  if total:checks.append([v,a,b,total,bad,tie])
save('nodes','lock index x y z majorDiameter minorDiameter xzAngle',sections)
save('bones','bone parent x0 y0 z0 x1 y1 z1 length',bones)
save('projection','view lock node px py depth width artX artY artWidth soloWidth fullWidth error2D',projections)
save('fit','view lock rows missing visiblePixels hiddenRows artLength projectedLength centerMAE widthMAE edgeMAE hiddenCenterMAE rootError tipError maxCenter',stats)
save('landmarks','lock landmark crossesHeight dx dy dz distance',body)
save('overlap','view nearer farther observedPixels reversed ambiguous',checks)
json.dump(dict(axes='x right, y down, z toward viewer; origin (496,0); artwork px',landmarks=marks,chains={k:dict(color=locks['front',k]['color'],xyz=[p[:3] for p in nodes[k]],lengths=[r[-1] for r in bones if r[0].startswith(k+'_')]) for k in keys}),open('skeleton.json','w'),indent=2)
assert len(bones)==384 and len(stats)==192 and min(b[-1] for b in bones)>0
print('fit',*[round(mean(r[j] for r in stats),3) for j in [8,9,10,12,13]],sum(r[3] for r in stats),sum(r[4]==0 for r in stats))
print('depth',*[sum(r[j] for r in checks) for j in [3,4,5]])
for g in 'FSLB':
 print(g,sorted((round(sum(b[-1] for b in bones if b[0].startswith(k+'_')),2),k) for k in keys if k.startswith(g)))
print(sorted(stats,key=lambda x:-x[13])[:2])
