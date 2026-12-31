from pathlib import Path
import csv,struct,gzip,itertools,sys,math,statistics
d=Path(sys.argv[1]);src=d/'hair-motion-v17'
def rows(p):return csv.DictReader(open(p,encoding='utf-8-sig'))
def key(r):return r['pose'],r['view'],r['bone']
def peak(a,b):return max(map(math.dist,a,b))
def spread(p,k,data):return max(peak(data[p,v,k],data[p,u,k]) for v,u in itertools.combinations(views,2))
views='front left45 left90 left135 back right135 right90 right45'.split()
ids={r['pose'] for r in rows(d/'hair-imagegen-v22/manifest.csv')}
lengths={r['bone']:float(r['rest_mm']) for r in rows(d/'hair-skeleton-v24/length-check.csv')}
delta={};mesh={};prior={};bones={};err=0;prev={};n=0
with gzip.open('offsets.bin.gz') as f:
 for r in rows('contact.csv'):
  val=struct.unpack('>129f',f.read(516));assert all(map(math.isfinite,val))
  delta[key(r)]=val
 assert not f.read(1) and len(delta)==21264
with gzip.open(d/'hair-motion-v18/ribbons.csv.gz','rt') as f:
 for r in csv.DictReader(f):
  tag=key(r);p,v,k=tag
  a=views.index(v)*math.pi/4;c=math.cos(a);s=math.sin(a)
  x=(int(r['left'])+int(r['right']))/2-592;y=int(r['y']);z=float(r['depth'])
  prior.setdefault(tag,[]).append((x*c+z*s,y,z*c-x*s))
  z+=delta[tag][int(r['station'])*2]
  mesh.setdefault(tag,[]).append((x*c+z*s,y,z*c-x*s))
with gzip.open(src/'bones.csv.gz','rt') as f,open('audit.csv','w',newline='') as g:
 w=csv.writer(g,lineterminator='\n');w.writerow('pose view bone maxErrMM previous maxStepPX meshStepPX adjustmentStepPX'.split())
 for tag,a in itertools.groupby(csv.DictReader(f),key):
  p,v,k=tag
  if p not in ids:continue
  pts=[tuple(float(r[h]) for h in 'xyz') for r in a];assert len(pts)==17 and all(math.isfinite(x) for u in pts for x in u)
  bones[tag]=pts
  e=max(abs(math.dist(x,y)*1690/1432-lengths[f'{k}_{j:02}']) for j,(x,y) in enumerate(zip(pts,pts[1:]),1));err=max(err,e)
  track=p.split('-')[0],v,k;last=prev.get(track);prev[track]=tag;n+=bool(last)
  w.writerow([*tag,e,last[0] if last else '',peak(bones[last],pts) if last else '',peak(mesh[last],mesh[tag]) if last and tag in mesh else '',max(abs(x-y) for x,y in zip(delta[tag],delta[last])) if last else ''])
assert len(bones)==18624 and n==17280 and err<.000006
print('err',err)
with open('views.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('pose bone maxBoneSpreadPX oldRibbonPX newRibbonPX'.split())
 for p,k in dict.fromkeys((p,k) for p,v,k in bones):w.writerow([p,k,spread(p,k,bones),*[spread(p,k,data) if k in ('B2','B6') else '' for data in (prior,mesh)]])
for b in ['B2','B6']:
 r=[x for x in rows('views.csv') if x['bone']==b]
 print(b,[(statistics.mean(vals),max(vals)) for vals in [[float(x[h]) for x in r] for h in ['oldRibbonPX','newRibbonPX']]],sum(float(x['newRibbonPX'])>float(x['oldRibbonPX'])+1e-5 for x in r))
