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
 import bisect
 a=nodes[k];j=max(0,min(N-1,bisect.bisect_right([n[1] for n in a],y)-1))
 t=min(1,max(0,(y-a[j][1])/(a[j+1][1]-a[j][1])))
 return [v+(w-v)*t for v,w in zip(a[j],a[j+1])]
nodes={};bones=[];sections=[];stats=[];projections=[];checks=[];body=[]
# Landmark centres read independently from v60 front/side drawings. No joint file.
marks={'Head':(0,183,-3),'EarR':(-76,241,-20),'EarL':(76,241,-20),'Neck':(0,326,-8),'ShoulderR':(-113,401,-8),'ShoulderL':(113,401,-8)}
poses=json.load(open('poses.json'))
base={k:[] for k in keys}
for r in csv.DictReader(open('../hair-skeleton-v1/nodes.csv')):
 a,b,t=float(r['majorDiameter'])**2,float(r['minorDiameter'])**2,radians(-2*float(r['xzAngle']))
 base[r['lock']].append([(a+b)/2,(a-b)*cos(t)/2,(a-b)*sin(t)/2])
previous=json.load(open('../hair-skeleton-v2/poses.json'))
widths={}
def bone(v,k):
 return 'B'+str(11-int(k[1:])) if k.startswith('B') and v in ('left90','right90') else k
save('binding','view art bone',[[v,k,bone(v,k)] for v in views for k in keys])
def apply(v):
 for k in keys:nodes[k]=[r+w for r,w in zip(poses[v][bone(v,k)],base[k])]
 for k,chain in nodes.items():
  if poses[v][bone(v,k)]==previous[v][k]:continue
  for j,n in enumerate(chain):
   w=project(views.index(v),n)[3]
   p=prof[v,k]
   around=[int(p[y]['width']) for y in range(round(n[1])-2,round(n[1])+3) if y in p]
   f=1 if j in (0,16) or not around else max(.74,min(1.26,.55+.45*mean(around)/w))
   if v=='front' and k in ('B5','B6'):f=1+1.15*(f-1)
   if v in ('left90','right90') and k.startswith('B'):f=1+1.6*(f-1)
   if v=='left45' and k=='F1':f=1+2.18*(f-1)
   if (v,k) in [('left90','B9'),('right90','B2')]:f=1+1.24*(f-1)
   if (v,k) in [('left135','L4'),('right135','L2')]:f=1+1.5*(f-1)
   n[3:]=[t*f*f for t in n[3:]]
   widths[v,k,j]=[v,k,j,w,f,w*f]
bands={}
for i,v in enumerate(views):
 apply(v)
 for k in keys:
  chain=nodes[k]
  for tag,(x,y,z) in marks.items():
   u=sample(k,y);body.append([v,k,tag,int(chain[0][1]<=y<=chain[-1][1]),u[0]-x,u[1]-y,u[2]-z,dist(u[:3],(x,y,z))])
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
 apply(v)
 for a,b in itertools.permutations(keys,2):
  total=bad=tie=0
  for yy,r in prof[v,a].items():
   s=prof[v,b].get(yy)
   if s is None or not r['runs'] or int(r['left'])>int(s['right']) or int(r['right'])<int(s['left']):continue
   n=sum(max(0,min(int(x)+run.count('h')-1,int(s['right']))-max(int(x),int(s['left']))+1) for x,run in re.findall(r'M(\d+) \d+((?:h1)+)',r['runs']))
   if n:
    dz=project(i,sample(a,yy))[2]-project(i,sample(b,yy))[2]
    if v in ('left90','right90') and a[0]==b[0]=='B':
     for x,run in re.findall(r'M(\d+) \d+((?:h1)+)',r['runs']):
      for xx in range(max(int(x),int(s['left'])),min(int(x)+run.count('h'),int(s['right'])+1)):
       ids=[k for u,k in locks if u==v and k.startswith('B')]
       if ids.index(a)>=ids.index(b):continue
       def inside(key):
        x,y,_,w=project(i,sample(key,yy))
        return y==yy and round(x-w/2)<=xx<round(x-w/2)+round(w)
       bands[v,yy,xx,a,b]=int(inside(a) and inside(b))
    total+=n;bad+=n*(dz< -2);tie+=n*(abs(dz)<=2)
  if total:checks.append([v,a,b,total,bad,tie])
save('projection','view lock node px py depth width artX artY artWidth soloWidth fullWidth error2D',projections)
save('fit','view lock rows missing visiblePixels hiddenRows artLength projectedLength centerMAE widthMAE edgeMAE hiddenCenterMAE rootError tipError maxCenter',stats)
save('landmarks','view lock landmark crossesHeight dx dy dz distance',body)
save('overlap','view nearer farther observedPixels reversed ambiguous',checks)
assert len(stats)==192
print('fit',*[round(mean(r[j] for r in stats),3) for j in [8,9,10,12,13]])
save('sections','view lock node before factor after',widths.values())
legacy={(r['view'],int(r['y']),int(r['x']),r['nearer'],r['farther']) for r in csv.DictReader(open('../hair-skeleton-v11/bands.csv')) if int(r['active'])}
out=[]
for (v,y,x,a,b),ok in sorted(bands.items()):
 apply(v)
 def covers(k):
  u,h,_,w=project(views.index(v),sample(k,y))
  return h==y and round(u-w/2)<=x<round(u-w/2)+round(w)
 keep=not ok and (v,y,x,a,b) in legacy and any(covers(k) for k in keys if k.startswith('B'))
 # Restore observed occlusion only on existing projected hair.
 visible=not ok and not keep and any(covers(k) for k in keys if k.startswith('B'))
 out.append([v,y,x,a,b,ok,int(keep),int(ok or keep or visible),int(visible)])
save('bands','view y x nearer farther bothProjected retained active restored',out)
assert legacy.issubset({tuple(r[:5]) for r in out if r[7]})
print('exceptions',len(out),sum(r[7] for r in out))
# Use exactly the rounded node projection consumed by Layers.java.
import csv
def loadcsv(s):return list(csv.DictReader(open(s+'.csv')))
proj=loadcsv('projection')
def raster(v,y):
 pix=set()
 for k in range(1,11):
  lines=[r for r in proj if r['view']==v and r['lock']=='B'+str(k)]
  for l,r in zip(lines,lines[1:]):
   if float(l['py'])<=y<=float(r['py']):
    t=(y-float(l['py']))/(float(r['py'])-float(l['py']))
    def p(a):return float(l[a])*(1-t)+float(r[a])*t
    x=round(p('px')-p('width')/2)
    pix.update(range(x,x+round(p('width'))))
 return pix

for v in ('left90','right90'):
 visible={}
 for k in keys:
  if not k.startswith('B'):continue
  for y,row in prof[v,k].items():
   for x,run in re.findall(r'M(\d+) \d+((?:h1)+)',row['runs']):
    for xx in range(int(x),int(x)+run.count('h')):visible[xx,y]=k
 cache={}
 def occupied(y):
  if y not in cache:cache[y]=raster(v,y)
  return cache[y]
 misses={(x,y) for u,y,x,a,b,*_ in out if u==v and x not in occupied(y)}
 edge=set()
 for x,y in misses:
  near=min(occupied(y),key=lambda u:abs(u-x))
  direction=1 if x>near else -1
  for h in range(y-10,y+11):
   row=occupied(h)
   if not row:continue
   anchor=min(row,key=lambda u:abs(u-near))
   if abs(anchor-near)>3*abs(h-y)+1:continue
   radius=round(abs(x-near)*max(0,1-abs(h-y)/(2+abs(x-near)*1.4)))
   for step in range(1,radius+1):
    z=anchor+direction*step
    if (z,h) in visible and z not in row:edge.add((z,h))
 # Require a path back to the projection through original visible hair.
 connected=set()
 while True:
  more={(x,y) for x,y in edge-connected if any((x+i,y+j) in connected or (x+i in occupied(y+j) and (x+i,y+j) in visible) for i in (-1,0,1) for j in (-1,0,1))}
  if not more:break
  connected.update(more)
 print(v,len(misses),len(connected),misses-connected)
 if v=='left90':edges=[]
 edges.extend([v,y,x,visible[x,y]] for x,y in sorted(connected))
 for r in out:
  if r[0]==v and (r[2],r[1]) in connected:r[7]=1
save('edges','view y x art',edges)
save('bands','view y x nearer farther bothProjected retained active restored edgeGuide',[r+[int(r[:3] in [e[:3] for e in edges])] for r in out])