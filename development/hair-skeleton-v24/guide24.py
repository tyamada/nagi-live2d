import csv,math,json
from statistics import mean
from bisect import bisect
def rows(p):return csv.DictReader(open(p+'.csv'))
targets=[('right135','S2'),('left135','S4'),('front','L2'),('front','L4'),('back','L4'),('right45','B7'),('right135','S1'),('left135','S3'),('right45','L3'),('left45','L1'),('front','F4'),('back','F4'),('right45','B9'),('right90','F2'),('right135','B4'),('right45','B10'),('left135','F1'),('front','B2'),('front','B9'),('left45','S2'),('right45','S4'),('back','B9'),('back','B2'),('right135','F6'),('right135','F1'),('right45','F3'),('left135','F3'),('left90','F2'),('left45','F6'),('front','B1'),('front','B10'),('back','B1'),('back','B10'),('left135','B4'),('left135','B6'),('right90','F4'),('left135','F6'),('back','B7'),('back','B4'),('back','B3'),('right45','F2'),('left135','F2'),('front','B7'),('front','B4'),('back','B8'),('left135','B2'),('right45','F1'),('right45','F6'),('left135','F5'),('right135','F2'),('back','F2'),('right45','F5'),('front','B3'),('front','B8'),('front','F2'),('left45','F1'),('left45','F2'),('left135','L4'),('right135','L2')]
profiles={t:{} for t in targets}
for r in rows('../hair-model-v60/audit-v60/profiles'):
 t=r['view'],r['id']
 if t in profiles:profiles[t][int(r['y'])]=[(int(r['left'])+int(r['right']))/2,int(r['width'])]
poses=json.load(open('poses.json'))
def sample(a,y):
 j=min(len(a)-1,max(1,bisect([p[1] for p in a],y)))
 l,h=a[j-1:j+1];u=max(0,min(1,(y-l[1])/(h[1]-l[1])))
 return [x+(z-x)*u for x,z in zip(l,h)]
def check(a,p):
 e=[];w=[]
 for y,(x,b) in p.items():
  z,_,d=sample(a,y);e.append(abs(x-z));w.append(abs(d-b))
 return mean(e),mean(w)
with open('guide.csv','w',newline='') as f,open('guide-fit.csv','w',newline='') as g:
 out=csv.writer(f,lineterminator='\n');stats=csv.writer(g,lineterminator='\n')
 out.writerow('view lock node x y width dx dy'.split())
 stats.writerow('view lock boneTip guideTip boneCenter guideCenter boneWidth guideWidth'.split())
 for v,k in targets:
  p=profiles[v,k];a=[r for r in rows('projection') if r['view']==v and r['lock']==k]
  b=[[float(r[c]) for c in ('px','py','width')] for r in a]
  tip=[float(a[-1][c]) for c in ('artX','artY')]
  path=[]
  for j,(x,y,w) in enumerate(b):
   t=max(0,(j-7)/9);s=t*t*(3-2*t)
   h=y+.94*s*(tip[1]-b[-1][1])
   local=[p[n] for n in range(round(h)-2,round(h)+3) if n in p]
   u,d=(tip[0],1) if j==16 else (mean(r[0] for r in local),mean(r[1] for r in local)) if local else (x,w)
   mix=s
   if (v,k) in targets[:48]:
    t=min(1,j/6)
    mix=t*t*(3-2*t)
   z=x+.94*mix*(u-x);width=w+mix*(d-w)
   path.append([z,h,width])
  if (v,k) in targets[:45]:
   # Fit piecewise linear sections against all original scanlines. Keep both ends fixed.
   for _ in range(8):
    for j in range(1,16):
     a1,m,a2=path[j-1:j+2]
     for dim in (0,2):
      den=4;num=0
      for y in range(math.ceil(a1[1]),math.ceil(a2[1])):
       if y not in p:continue
       other=a1 if y<m[1] else a2
       t=(y-other[1])/(m[1]-other[1])
       res=p[y][dim//2]-t*m[dim]-(1-t)*other[dim]
       w=1/max(.6,abs(res))
       num+=res*t*w;den+=t*t*w
      m[dim]+=num/den
      if dim==2:m[dim]=max(1,m[dim])
  if (v,k) in targets[:10]+targets[12:13]+targets[14:16]+targets[17:23]+targets[29:33]:
   # Move free horizontal controls along the length gradient; keep endpoints fixed.
   length=next(float(r['artLength']) for r in rows('fit') if (r['view'],r['lock'])==(v,k))
   for _ in range(6):
    seg=[math.dist(l[:2],r[:2]) for l,r in zip(path,path[1:])]
    tx=[(r[0]-l[0])/d for l,r,d in zip(path,path[1:],seg)]
    grad=[a-b for a,b in zip(tx,tx[1:])]
    delta=(length-sum(seg))/(sum(g*g for g in grad)+.0001)
    for point,g in zip(path[1:-1],grad):point[0]+=g*delta
  for j,(z,h,width) in enumerate(path):
   out.writerow([v,k,j,z,h,width,z-b[j][0],h-b[j][1]])
  c,d=check(b,p);e,h=check(path,p)
  stats.writerow([v,k,math.dist(tip,b[-1][:2]),math.dist(tip,path[-1][:2]),c,e,d,h])