from measure import *
from bisect import bisect_left
ears={}
for n in (3,15):
 with open('../../../HairMotion%d/draw.txt'%n) as f:
  for line in f:
   p,v,*_=line.split();m,num=p.split('-')
   b=[next(f) for _ in range(415)]
   ears.setdefault((m,v),{})[int(num)]=[float(k) for row in b[2:4] for k in row.split()[:2]]
def at(v,m,i):
 t=ears[m,v];t[0]=ears['bow',v][0];t[ends[m]]=t[0]
 l=max(j for j in t if j<=i);r=min(j for j in t if j>=i);w=(i-l)/(r-l) if l!=r else 0
 return [x*(1-w)+y*w for x,y in zip(t[l],t[r])]
ends={r['motion']:int(r['count'])-1 for r in read('motions.csv')}
with open('ears.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow('view motion frame strand earX earY refRows oldMAE newMAE oldDistance newDistance'.split())
 for v in views:
  ref=refs(v)
  buf=[zlib.decompress((base/(v+'.bin')).read_bytes()) for base in [Path('../Motion3'),Path('.')]]
  for i,r in enumerate(read(v+'.csv')):
   m=r['motion'];j=int(r['f']);p=m+'-%03d'%j
   u=at(v,m,j);scale=320/1432
   ss=[unpack(z[i*204800:(i+1)*204800]) for z in buf]
   for k,h in [(7,0),(9,2)]:
    x=(u[h]-int(r['cx']))*scale+128;y=(u[h+1]-int(r['top']))*scale
    def dist(s):
     return round(min(math.hypot(y-yy,max(0,a-x,x-b)) for yy,(a,b) in s[k].items()),3)
    errors=[[],[]]
    if p in ref:
     for yy,ls in ref[p][1].items():
      if abs(yy-y)>6 or not all(yy in s[k] for s in ss):continue
      l,b=min(ls,key=lambda z:abs(sum(z)*.5-x))
      if abs((l+b)*.5-x)>15:continue
      for a,s in enumerate(ss):errors[a].append(abs(sum(s[k][yy])-l-b)*.5)
    w.writerow([v,m,j,names[k],round(x-128,2),round(y,2),len(errors[0]),*map(avg,errors),*map(dist,ss)])
