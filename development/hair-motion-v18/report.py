import csv,sys,math,gzip,itertools,collections,statistics
from pathlib import Path
d=Path(sys.argv[1]);src=d/'hair-motion-v17'
def rows(p):return csv.DictReader(open(p,encoding='utf-8-sig'))
def key(r):return r['pose'],r['view'],r['bone']
zones='head neck torso ear upper forearm hand leg'.split()
def summary(n):
 out={}
 for k,g in itertools.groupby(rows(n+'.csv'),key):
  a=list(g);assert len(a)==129
  out[k]=[max(float(r[h]) for r in a) for h in zones]
 return out
before=summary('denseBefore');after=summary('contact')
control={key(r):[float(r[h]) for h in zones] for r in rows('control.csv')}
assert len(before)==len(after)==4192
ids={r['pose'] for r in rows(d/'hair-imagegen-v22/manifest.csv')}
lengths={r['bone']:float(r['rest_mm']) for r in rows(d/'hair-skeleton-v24/length-check.csv')}
views='front left45 left90 left135 back right135 right90 right45'.split()
mesh={};delta={}
with gzip.open('ribbons.csv.gz','wt',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('pose view bone station y left right priorDepth shift depth'.split())
 for line,dz in zip(open('grid.txt'),open('depth.txt'),strict=True):
  p,v,k,j,y,l,u,z=line.split();h=float(z)+float(dz)
  w.writerow([p,v,k,j,y,l,u,z,dz.strip(),round(h,5)])
  a=views.index(v)*math.pi/4;c=math.cos(a);s=math.sin(a);x=(int(l)+int(u))/2-592
  mesh.setdefault((p,v,k),[]).append((x*c+h*s,int(y),h*c-x*s))
  delta.setdefault((p,v,k),[]).append(float(dz))
assert len(mesh)==4192 and all(len(a)==65 for a in mesh.values())
with open('surface.csv','w',newline='') as g:
 w=csv.writer(g,lineterminator='\n');w.writerow(['pose','view','bone']+[h+'_'+z for h in ['control','outline','fixed'] for z in zones])
 for k in mesh:w.writerow([*k,*control[k],*before[k],*after[k]])
for name,test in [('main',lambda t:t[0] in ids),('all',lambda t:True)]:
 for b,z in [('B2',4),('B2',3),('B6',2)]:
  a=[t for t in mesh if t[-1]==b and test(t)]
  print(name,b,z,len(a),[sum(s[t][z]>0 for t in a) for s in [control,before,after]])
for k in [('turn-072','right90','B2'),('turn-044','right90','B2'),('turn-072','back','B6')]:
 print(k,control[k],before[k],after[k])
def peak(a,b):return max(map(math.dist,a,b))
def spread(p,k,data):return max(peak(data[p,v,k],data[p,u,k]) for v,u in itertools.combinations(views,2))
old={};err=0;prev={};n=0
with gzip.open(src/'bones.csv.gz','rt') as f,open('audit.csv','w',newline='') as g:
 w=csv.writer(g,lineterminator='\n');w.writerow('pose view bone maxErrMM previous maxStepPX ribbonStepPX depthStepPX head neck torso ear upper forearm hand leg'.split())
 for t,a in itertools.groupby(csv.DictReader(f),key):
  p,v,k=t
  if p not in ids:continue
  pts=[tuple(float(r[h]) for h in 'xyz') for r in a];assert len(pts)==17 and all(math.isfinite(x) for u in pts for x in u)
  old[t]=pts
  e=max(abs(math.dist(x,y)*1690/1432-lengths[f'{k}_{j:02}']) for j,(x,y) in enumerate(zip(pts,pts[1:]),1));err=max(err,e)
  tag=p.split('-')[0],v,k;last=prev.get(tag);prev[tag]=t
  n+=bool(last)
  w.writerow([*t,e,last[0] if last else '',peak(old[last],pts) if last else '',peak(mesh[last],mesh[t]) if last and t in mesh else '',max(abs(x-y) for x,y in zip(delta[t],delta[last])) if last and t in mesh else '',*after.get(t,control[t])])
assert len(old)==18624 and n==17280 and err<.000006
print('err',err)
with open('views.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('pose bone maxBoneSpreadPX maxRibbonSpreadPX'.split())
 for p,k in dict.fromkeys((p,k) for p,v,k in old):w.writerow([p,k,spread(p,k,old),spread(p,k,mesh) if k in ('B2','B6') else ''])
for b in ['B2','B6']:
 print(b,max((float(r['maxRibbonSpreadPX']),r['pose']) for r in rows('views.csv') if r['bone']==b))
print('ref',sum(int(r['v15Rows']) for r in rows('compare.csv')),max(float(r['refEdgeMax']) for r in rows('compare.csv')))
