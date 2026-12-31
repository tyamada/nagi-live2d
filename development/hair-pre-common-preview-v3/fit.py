from measure import *
old=Path('../Motion2')
def limit(x,n):return min(n,max(-n,x))
def med(a,default):return statistics.median(a) if a else default
def smooth(x):
 t=min(1,max(0,x));return t*t*(3-2*t)
def estimate(v,s,d):
 axis=statistics.median(sum(a)/2-128 for y,a in s.items() if y>=max(s)*.4)
 side=v.endswith('90')
 obs=[]
 for y,ls in d.items():
  if y not in s:continue
  l,h=s[y];mid=(l+h)/2-128
  near=[((a+b)/2-128,b-a+1) for a,b in ls if side or ((a+b)/2-128)*axis>0]
  if not near:continue
  x,w=min(near,key=lambda t:abs(t[0]-mid))
  if abs(x-mid)<=16:
   obs.append((y,(y-min(s))/(max(s)-min(s)),x-mid,w/(1+h-l)))
 ear=[x for y,t,x,w in obs if .32<=t<.72]
 lower=[x for y,t,x,w in obs if t>=.65]
 a=limit(med(ear,med(lower,0)),6)
 b=limit(med(lower,a),8)
 width=med([w for y,t,x,w in obs if .3<t<.9],1)
 last=max((y for y,ls in d.items() for l,h in ls if side or ((l+h)/2-128)*axis>0),default=max(s))
 confidence=min(1,len(obs)/10)
 return [confidence*.77*a,confidence*(.22*a+.64*b),confidence*max(-.28,min(.04,.47*(width-1))),confidence*limit(.62*(last-max(s)),4)]
with open('fit.csv','w',newline='') as out:
 w=csv.writer(out);w.writerow('view pose ear2 end2 width2 dy2 ear4 end4 width4 dy4'.split())
 for v in views:
  ref=refs(v);raw=zlib.decompress((old/(v+'.bin')).read_bytes())
  for r in read('motions.csv'):
   m=r['motion'];end=int(r['count'])-1;keys={}
   for p in ref:
    if not p.startswith(m+'-'):continue
    f=int(p.split('-')[1]);i=f+int(r['start'])
    s=unpack(raw[204800*i:204800*(i+1)])
    keys[f]=sum((estimate(v,s[k],ref[p][1]) for k in (7,9)),[])
   for f in range(end+1):
    weights={j:math.exp(-.5*((j-f)/(5 if m in ('bow','turn','shift','mouth') else 3.2))**2) for j in keys}
    # Near endpoints no motion is added. Under-sampled frames inherit a local fit.
    fade=smooth(min(f,end-f)/min(14,min(keys),end-max(keys)))
    vals=[fade*sum(keys[j][i]*weights[j] for j in keys)/sum(weights.values()) for i in range(8)]
    w.writerow([v,m+'-%03d'%f,*[round(x,5) for x in vals]])
