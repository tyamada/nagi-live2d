from pathlib import Path
import sys,itertools
sys.dont_write_bytecode=True
D=Path(sys.argv[1])
sys.path.insert(0,str(D/'hair-motion-v15'))
from base import *
def raw(m,i,v,k):
 if m=='idle':return rest[v][k]
 if m=='bow' and k.startswith('B'):return fixed(i,k,v)
 return run(frames['out'][m],i,k,v)
def scale(a,w):return tuple(x*w for x in a)
def mean(a):return tuple(sum(t)/len(t) for t in zip(*a))
def unit(a):return scale(a,1/hypot(*a))
def vec(p):return [unit(sub(y,x)) for x,y in zip(p,p[1:])]
def bend(p):
 a=vec(p)
 return max(degrees(acos(min(1,max(-1,sum(i*j for i,j in zip(u,v)))))) for u,v in zip(a,a[1:]))
cache={}
with gzip.open(D/'hair-motion-v16/bones.csv.gz','rt') as fp:
 for r in csv.DictReader(fp):
  cache.setdefault((r['pose'],r['bone'],r['view']),[]).append(tuple(float(r[a]) for a in 'xyz'))
@lru_cache(None)
def solve17(m,i,k):
 id=f'{m}-{i:03}'
 ps=[cache[id,k,v] for v in views]
 if m not in ('turn','bow') or k not in ('B6','B2'):return ps
 f=frames['out'][m][i]
 angle=abs(atan2(f[3],f[2]) if m=='turn' else atan2(f[7],f[6]))
 w=min(1,angle/.42);w=w*w*(3-2*w)
 if not w:return ps
 ds=list(map(vec,ps));centers=[unit(mean(row)) for row in zip(*ds)]
 out=[]
 for v,p,vs in zip(views,ps,ds):
  if k=='B2' and m=='turn' and v=='left90' and f[3]<0:
   q=p[:10]
   for j in range(9,16):
    h=.2*w*min(1,(j-8)/3)
    a=plus(scale(vs[j],1-h),scale(centers[j],h))
    q.append(plus(q[-1],scale(unit(a),lens[k]['lengths'][j])))
   goal=plus(p[-1],scale(sub(ps[1][-1],p[-1]),.045*w))
   for _ in range(5):
    gap=sub(goal,q[-1])
    for j in range(13,16):
     q[j+1]=plus(q[j],scale(unit(plus(sub(q[j+1],q[j]),scale(gap,.48))),lens[k]['lengths'][j]))
   out.append(q)
   continue
  if k=='B6' and (v=='right90' or (m=='turn' and v=='front')):
   out.append(p)
   continue
  if k=='B2' and m=='turn' and (v in ('front','right90','left90','left45') or (v=='back' and f[3]>0) or (v in ('right45','right135') and f[3]<0)):
   out.append(p)
   continue
  q=[p[0]]
  for j,u in enumerate(vs):
   # Keep the upper attachment and damp the local tangent change.
   weight=w*(.22 if k=='B6' else .145)*min(1,(j+1)/3)
   target=centers[j]
   a=plus(scale(u,1-weight),scale(target,weight))
   if k=='B2' and 0<j<15:
    h=.13*w
    a=plus(scale(a,1-h),scale(mean([vs[j-1],vs[j+1]]),h))
   q.append(plus(q[-1],scale(unit(a),lens[k]['lengths'][j])))
  out.append(q)
 return out
def fit(m,i,k,ps):
 if m not in ('turn','bow') or k not in ('B6','B2'):return ps
 q=solve17(m,i,k)
 if k!='B2' or i<2 or i>=len(frames['out'][m])-2:return q
 result=[]
 for v,chain in enumerate(q):
  if m=='turn' and (views[v]=='left90' or (views[v]=='back' and i>=48)):
   result.append(chain)
   continue
  window=[vec(solve17(m,i+j,k)[v]) for j in range(-2,3)]
  out=[chain[0]]
  for j,row in enumerate(zip(*window)):
   direction=unit(tuple(sum(t*w for t,w in zip(axis,[1,4,6,4,1])) for axis in zip(*row)))
   out.append(plus(out[-1],scale(direction,lens[k]['lengths'][j])))
  if m=='turn' and v==1 and abs(i-48)<6:
   a=abs(i-48)/6
   result_tmp=out;out=[chain[0]]
   for j,(u,t) in enumerate(zip(vec(chain),vec(result_tmp))):
    out.append(plus(out[-1],scale(unit(plus(scale(u,1-a),scale(t,a))),lens[k]['lengths'][j])))
  result.append(out)
 return result
def metrics(ps):
 def spread(j):return max(dist(a[j],b[j]) for a,b in itertools.combinations(ps,2))
 return [max(map(spread,range(17))),spread(16),max(map(bend,ps)),*(max(max(p[j][axis] for p in ps)-min(p[j][axis] for p in ps) for j in range(17)) for axis in [1,2])]
def near(p,t):
 def at(a,b):
  u=sub(b,a);r=sub(t,a)
  return dist(r,scale(u,max(0,min(1,sum(x*y for x,y in zip(r,u))/sum(x*x for x in u)))))
 return min(at(a,b) for a,b in zip(p,p[1:]))
def export(name,h):
 f=open(name+'.csv','w',newline='');files.append(f);a=csv.writer(f,lineterminator='\n');a.writerow(h.split());return a
files=[]
stats=export('spread','pose bone oldMax oldTip oldBend oldY oldZ newMax newTip newBend newY newZ')
landmarks=marks+['Chest','Lumbar','Pelvis']
report=export('check','pose view bone errorPX changePX previous stepPX '+' '.join(landmarks))
time=export('timeline','pose view bone oldStep step oldAccel accel')
reverse={(v,k):a for (v,a),k in binding.items()}
def delta(p,q):return [sub(x,y) for x,y in zip(p,q)]
def peak(p):return max(hypot(*x) for x in p)
prior={};targets=set(poses+['idle']);n=0
with gzip.open('bones.csv.gz','wt',newline='') as g:
 wr=csv.writer(g,lineterminator='\n');wr.writerow('pose view art bone node x y z screenX screenY depth displayX displayY width'.split())
 for m,seq in [('idle',[frames['out']['wave'][0]]),*frames['out'].items()]:
  hist={}
  for i,f in enumerate(seq):
   id='idle' if m=='idle' else f'{m}-{i:03}'
   main=id in targets
   if not main and m not in ('turn','bow'):continue
   for k in keys if main else ['B2','B6']:
    orig=[cache[id,k,v] for v in views];new=fit(m,i,k,orig)
    if main:
     old=metrics(orig);stats.writerow([id,k,*old,*(metrics(new) if new is not orig else old)])
    for vi,(v,p,q) in enumerate(zip(views,orig,new)):
     er=max(abs(dist(x,y)-l) for x,y,l in zip(q,q[1:],lens[k]['lengths']))
     assert er<.000001 and p[0]==q[0]
     if m in ('turn','bow') and k in ('B2','B6'):
      a,b1,da,db=hist.get((k,v),(None,)*4)
      dp=delta(p,a) if a else None;dq=delta(q,b1) if a else None
      if a:time.writerow([id,v,k,peak(dp),peak(dq),peak(delta(dp,da)) if da else '',peak(delta(dq,db)) if db else ''])
      hist[k,v]=p,q,dp,dq
     if main:
      last,r=prior.get((m,k,v),('',None));prior[m,k,v]=id,q
      report.writerow([id,v,k,er,peak(delta(q,p)),last,peak(delta(q,r)) if r else '',*[round(near(q,joint(f,name)),4) for name in landmarks]])
      n+=1
     artkey=reverse[v,k];c=cos(vi*pi/4);t=sin(vi*pi/4)
     for j,(x,y,z) in enumerate(q):
      a=guides.get((v,artkey,j));dx=float(a['dx']) if a else 0;dy=float(a['dy']) if a else 0
      w=float((a or ref[v,artkey,j])['width'])
      wr.writerow([id,v,artkey,k,j,*[round(val,7) for val in (x,y,z,592+x*c-z*t,y,x*t+z*c,592+x*c-z*t+dx,y+dy,w)]])
  print(m,n,flush=True)
for f in files:f.close()
assert n==97*8*24
