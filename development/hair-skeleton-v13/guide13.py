import csv,math,json
from statistics import mean
from bisect import bisect
def rows(p):return csv.DictReader(open(p+'.csv'))
targets=[('left135','B2'),('right45','F1'),('right45','F6'),('left135','F5'),('right135','F2'),('back','F2'),('right45','F5'),('front','B3'),('front','B8'),('front','F2'),('left45','F1'),('left45','F2'),('left135','L4'),('right135','L2')]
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
   if (v,k) in targets[:3]:
    t=min(1,j/6)
    mix=t*t*(3-2*t)
   z=x+.94*mix*(u-x);width=w+mix*(d-w)
   path.append([z,h,width]);out.writerow([v,k,j,z,h,width,z-x,h-y])
  c,d=check(b,p);e,h=check(path,p)
  stats.writerow([v,k,math.dist(tip,b[-1][:2]),math.dist(tip,path[-1][:2]),c,e,d,h])