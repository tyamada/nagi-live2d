from pathlib import Path
from math import *
import csv,json,sys,hashlib,gzip
d=Path(sys.argv[1]);s=d/'hair-skeleton-v24';b=d/'base-body-v1/motion-v5'
def read(p):return list(csv.DictReader(p.open(encoding='utf8')))
frames=json.load(open(b/'frames.json'));keys=[a+str(i+1) for a,n in zip('FSLB',[6,4,4,10]) for i in range(n)]
views='front left45 left90 left135 back right135 right90 right45'.split()
rest=json.load(open(s/'poses.json'));lens=json.load(open(d/'hair-skeleton-v1/skeleton.json'))['chains']
binding={(r['view'],r['art']):r['bone'] for r in read(s/'binding.csv')}
ref={(r['view'],r['lock'],int(r['node'])):r for r in read(s/'projection.csv')}
guides={(r['view'],r['lock'],int(r['node'])):r for r in read(s/'guide.csv')}
manifest=read(b/'manifest.csv')
assert {r['path'] for r in manifest}=={r['file'] for r in read(d/'uniform-motion-v16/manifest.csv') if r['file'].startswith('art/')}
for r in manifest:assert hashlib.sha256((b/r['path']).read_bytes()).hexdigest()==r['sha256']
poses=list(dict.fromkeys(r['pose'] for r in manifest))
assert len(poses)==96
K=1442/169
def joint(f,name):
 i=11+3*frames['names'].index(name)
 return (f[i]*K,1529-f[i+2]*K,-f[i+1]*K)
origin=joint(frames['out']['wave'][0],'Head')
def plus(a,b):return tuple(x+y for x,y in zip(a,b))
def sub(a,b):return tuple(x-y for x,y in zip(a,b))
def rot(p,yaw,pitch):
 x,y,z=p;c=cos(pitch);t=sin(pitch);y,z=y*c+z*t,z*c-y*t
 return x*cos(yaw)+z*sin(yaw),y,z*cos(yaw)-x*sin(yaw)
def single(seq,fid,k,v):
 f=seq[fid];h=joint(f,'Head');yaw=atan2(f[3],f[2]);pitch=atan2(f[7],f[6])
 chain=rest[v][k];out=[plus(h,rot(sub(chain[0],origin),yaw,pitch))]
 settle=min(1,(len(seq)-1-fid)/4);lag=tuple(x*settle**2*(3-2*settle) for x in sub(joint(seq[max(0,fid-4)],'Head'),h))
 bow=seq is frames['out']['bow']
 if bow and k.startswith('F'):
  # Root follows the skull. Counter head acceleration with segment rotations.
  spread=min(8,fid,len(seq)-1-fid)
  pitch=1.85*pitch-.85*sum(atan2(u[7],u[6]) for u in seq[fid-spread:fid+spread+1])/(2*spread+1)
 for j in range(1,17):
  p=sub(chain[j],chain[j-1]);w=0 if k[0] in 'FS' else min(1,max(0,(chain[j][1]-178)/200))
  u=rot(p,yaw*(1-w*.35),pitch*(1-w))
  if w:
   u=plus(u,(w*lag[0]*.013,0,w*lag[2]*.013))
   u=tuple(a*lens[k]['lengths'][j-1]/hypot(*u) for a in u)
  if bow and k in ('B1','B10') and v in ('front','back','right135','right45'):
   amp=(12 if k=="B10" else -12)*(1-exp(-((pitch/.094)**2)))*exp(-((pitch/.42)**2))
   u=plus(u,(amp*(exp(-((j-9)/3)**2)-exp(-((j-10)/3)**2)),0,0))
   u=tuple(a*lens[k]['lengths'][j-1]/hypot(*u) for a in u)
  if bow and (v,k) in [('right90','B2'),('left90','B9'),('left90','B1')]:
   center=9 if k=='B1' else 4
   amp=(-1 if k=='B9' else 1)*5*(1-exp(-(pitch/.11)**2))
   u=plus(u,(amp*(exp(-((j-center)/2.4)**2)-exp(-((j-center-1)/2.4)**2)),0,0))
   u=tuple(a*lens[k]['lengths'][j-1]/hypot(*u) for a in u)
  out.append(plus(out[-1],u))
 return out
from functools import lru_cache
@lru_cache(None)
def curtain(fid,v):
 seq=frames['out']['turn']
 items=keys[14:];a={k:single(seq,fid,k,v) for k in items};r=rest[v]
 out={k:[a[k][0]] for k in items}
 for j in range(1,17):
  change={k:sub(sub(a[k][j],a[k][j-1]),sub(r[k][j],r[k][j-1])) for k in items}
  avg=tuple(sum(x)/10 for x in zip(*change.values()))
  for k in items:
   vec=plus(sub(r[k][j],r[k][j-1]),[.82*x+.18*y for x,y in zip(avg,change[k])])
   if k in ('B2','B9') and v=='left45':
    yaw=atan2(seq[fid][3],seq[fid][2])
    amp=-10*max(0,yaw/.7)**2 if k=="B9" else -22*(1-exp(-(min(0,yaw)/.24)**2))
    vec=plus(vec,(0,0,amp*(exp(-((j-4)/2.3)**2)-exp(-((j-5)/2.3)**2))))
   if (v,k) in [('left90','B1'),('right90','B10'),('front','B1'),('front','B10')]:
    yaw=atan2(seq[fid][3],seq[fid][2]);side=1 if k=='B10' else -1
    amp=side*6*max(0,-side*yaw/.545)**2
    vec=plus(vec,(amp*(exp(-((j-9)/3)**2)-exp(-((j-10)/3)**2)),0,0))
   out[k].append(plus(out[k][-1],[x*lens[k]['lengths'][j-1]/hypot(*vec) for x in vec]))
 return out
def follow(seq,i,k,v):
 p=single(seq,i,k,v);q=[p[0]]
 f=seq[i];a=atan2(f[7],f[6])
 # Keep the root fixed, wrap around the shoulder, then return to gravity.
 profile=(0,.07,.23,.45,.64,.78,.85,.88,.89,.92,.94,.91,.78,.60,.32,.06)
 bias=(int(k[1:])-5.5)/4.5
 for j,(x,y) in enumerate(zip(p,p[1:])):
  angle=profile[j]*a*(.65+.15*a+.04*bias*bias)
  q.append(plus(q[-1],rot(sub(y,x),0,angle)))
 return q
@lru_cache(None)
def bowChains(i,k):
 seq=frames['out']['bow'];f=seq[i]
 pitch=atan2(f[7],f[6]);a=min(1,pitch/.7854)
 weight=a*a*(3-2*a)
 prior={v:follow(seq,i,k,v) for v in views}
 if not weight:return prior
 tip=tuple(sum(t)/8 for t in zip(*(p[-1] for p in prior.values())))
 out={}
 for v,p in prior.items():
  q=[p[0]]
  side=abs(int(k[1:])-5.5)/4.5
  for j,(x,y) in enumerate(zip(p,p[1:])):
   u=sub(y,x)
   if j<2 and u[1]<12:
    u=rot(u,0,-weight*(12-u[1])*(.54+.45*(1-side)**2)/hypot(*u))
   # Set back outer locks at the ear and shoulder. Taper before the tip.
   def offset(n):
    return -weight*side**3*(9*exp(-((n-4)/1.85)**2)+16*exp(-((n-8)/2.9)**2))
   u=plus(u,(0,0,offset(j+1)-offset(j)))
   q.append(plus(q[-1],[z*lens[k]['lengths'][j]/hypot(*u) for z in u]))
  # Damped endpoint fit, preserving neck path and exact segment lengths.
  fit=sin(pi*i/80)**1.5
  if i>48 and v.endswith('90') and k in ('B5','B6'):fit+=.85*sin(pi*(i-48)/32)**2
  target=plus(p[-1],[fit*z for z in sub(tip,p[-1])])
  for _ in range(6):
   delta=sub(target,q[-1])
   old=q.copy()
   for j in range(9,17):
    u=plus(sub(old[j],old[j-1]),[z*.17*sin((j-8)*pi/9) for z in delta])
    q[j]=plus(q[j-1],[z*lens[k]['lengths'][j-1]/hypot(*u) for z in u])

  if 48<i<80 and v.endswith('90') and k in ('B5','B6'):
   # Distribute the endpoint residual from below the neck to the tips.
   ease=sin(pi*(i-48)/32)**2
   # Unfold part of the upper bend while distributing lost depth down the chain.
   before=q[:]
   for j in range(1,17):
    u=sub(before[j],before[j-1])
    u=rot(u,0,-ease*.10*(.95,.75,.45,.2,0,-.18,-.25,-.27,-.25,-.20,-.16,-.12,-.08,-.04,0,0)[j-1])
    q[j]=plus(q[j-1],u)
   for _ in range(4):
    old=q[:]; residual=sub(tip,old[-1])
    for j in range(6,17):
     u=plus(sub(old[j],old[j-1]),[ease*.095*sin((j-5)*pi/12)*z for z in residual])
     q[j]=plus(q[j-1],[z*lens[k]['lengths'][j-1]/hypot(*u) for z in u])
  out[v]=q
 return out
@lru_cache(None)
def filtered(fid,k,v):
 p=bowChains(fid,k)[v]
 if fid in (0,80):return p
 a=bowChains(fid-1,k)[v];b=bowChains(fid+1,k)[v]
 q=p[:9]
 for j in range(9,17):
  u=plus(sub(p[j],p[j-1]),[.25*z for z in plus(sub(sub(a[j],a[j-1]),sub(p[j],p[j-1])),sub(sub(b[j],b[j-1]),sub(p[j],p[j-1])))])
  q.append(plus(q[-1],[z*lens[k]['lengths'][j-1]/hypot(*u) for z in u]))
 # Redistribute tip acceleration on the return without translating the root.
 if 54<fid<75:
  blend=sin(pi*(fid-54)/21)**2
  target=tuple(sum(t)/5 for t in zip(*(bowChains(h,k)[v][-1] for h in range(fid-2,fid+3))))
  correction=[blend*x for x in sub(target,q[-1])]
  original=q[:]
  for j in range(9,17):
   u=plus(sub(original[j],original[j-1]),[z*.17*sin((j-8)*pi/9) for z in correction])
   q[j]=plus(q[j-1],[z*lens[k]['lengths'][j-1]/hypot(*u) for z in u])
 return q
def run(seq,fid,k,v):
 if seq is frames['out']['bow'] and k.startswith('B'):return filtered(fid,k,v)
 if seq is frames['out']['turn'] and k[0]=='B':return curtain(fid,v)[k]
 return single(seq,fid,k,v)
def writer(n,h):
 f=open(n+'.csv','w',newline='');a=csv.writer(f,lineterminator='\n');a.writerow(h.split());return a
marks='Head Crown Ear.R Ear.L Neck Shoulder.R Shoulder.L'.split()
tab=writer('lengths','pose view art bone lengthPx maxErrorPx rootShift tipShift')
time=writer('intervals','start end frames view lock tipTravel3D maxStep3D maxSecondDiff3D')
land=writer('relations','pose view lock landmark segment t gap3D gap2D depthDelta')
with gzip.open('bones.csv.gz','wt',newline='') as g,open('draw.txt','w') as draw:
 wr=csv.writer(g,lineterminator='\n');wr.writerow('pose view art bone node x y z screenX screenY depth displayX displayY width'.split())
 for m,seq in frames['out'].items():
  ids=[int(p.split('-')[1]) for p in poses if p.startswith(m)]
  for vi,v in enumerate(views):
   c=cos(vi*pi/4);t=sin(vi*pi/4)
   def proj(p):x,y,z=p;return (592+x*c-z*t,y,x*t+z*c)
   for k in keys:
    key=binding[v,k];assert run(seq,0,key,v)[0]==tuple(rest[v][key][0]) or dist(run(seq,0,key,v)[0],rest[v][key][0])<1e-7
    tips=[run(seq,i,key,v)[-1] for i in range(len(seq))]
    for a,l in zip([0]+ids,ids+[len(seq)-1]):
     delta=[sub(tips[j],tips[j-1]) for j in range(a+1,l+1)]
     time.writerow([f'{m}-{a:03}',f'{m}-{l:03}',l-a,v,k,*[round(x,5) for x in (dist(tips[a],tips[l]),max(hypot(*z) for z in delta),max([0]+[dist(x,y) for x,y in zip(delta,delta[1:])]) )]])
   for i in ids:
    id=f'{m}-{i:03}';f=seq[i];print(id,v,atan2(f[3],f[2]),atan2(f[7],f[6]),file=draw)
    for mark in marks:print(*proj(joint(f,mark)),file=draw)
    for k in keys:
     key=binding[v,k];p=run(seq,i,key,v);r=rest[v][key]
     errors=[abs(dist(x,y)-l) for x,y,l in zip(p,p[1:],lens[key]['lengths'])]
     assert max(errors)<1e-7
     tab.writerow([id,v,k,key,round(sum(lens[key]['lengths']),6),max(errors),round(dist(r[0],p[0]),4),round(dist(r[-1],p[-1]),4)])
     for j,u in enumerate(p):
      z=proj(u);x,y,dep=proj(r[j]);a=ref[v,k,j];guide=guides.get((v,k,j))
      assert hypot(x-96-float(a['px']),y-float(a['py']))<.001
      dx=float(guide['dx']) if guide else 0;dy=float(guide['dy']) if guide else 0;w=float(guide['width'] if guide else a['width'])
      wr.writerow([id,v,k,key,j,*[round(val,7) for val in (*u,*z,z[0]+dx,z[1]+dy,w)]])
      print(*[round(val,5) for val in (x-96,y,*z,z[0]+dx,z[1]+dy,w)],file=draw)
     for name in marks:
      a=joint(f,name);best=(1e9,)
      for j,(x,y) in enumerate(zip(p,p[1:])):
       u=sub(y,x);l=max(0,min(1,sum(i*j for i,j in zip(sub(a,x),u))/sum(i*i for i in u)));pt=plus(x,[l*z for z in u]);best=min(best,(dist(a,pt),j,l,pt))
      gap,j,l,pt=best;P=proj(pt);A=proj(a)
      land.writerow([id,v,k,name,j,round(l,4),round(gap,4),round(dist(P[:2],A[:2]),4),round(P[2]-A[2],4)])
  print(m,flush=True)
del tab,time,land
