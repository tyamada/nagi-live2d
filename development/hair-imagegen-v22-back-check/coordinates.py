from pathlib import Path
import csv,gzip,json,sys,math,itertools
D=Path(sys.argv[1]);K=D/'hair-skeleton-v24'
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
poses=json.load(open(K/'poses.json'))
lengths={r['bone']:float(r['rest_mm']) for r in read(K/'length-check.csv')}
base={(r['pose'],r['view']) for r in read(D/'hair-imagegen-v22/manifest.csv')}
binding={(r['view'],r['art']):r['bone'] for r in read(K/'binding.csv')}
draw={}
for ver in [9,11]:
 with gzip.open(D/f'hair-motion-v{ver}/bones.csv.gz','rt') as f:
  for r in csv.DictReader(f):
   p,v,k=r['pose'],r['view'],r['bone']
   if (p,v) not in base or (ver==9 and p.startswith('bow')) or k[0]!='B':continue
   assert binding[v,r['art']]==k
   a=draw.setdefault((p,v,k),{})
   j=int(r['node']);assert j not in a
   a[j]=tuple(float(r[t]) for t in 'xyz')
with open('xyz.csv','w',newline='') as f,open('xyz-summary.csv','w',newline='') as g:
 w=csv.writer(f,lineterminator='\n');s=csv.writer(g,lineterminator='\n')
 w.writerow('pose view strand node x y z'.split())
 s.writerow('pose view strand lengthMM maxBoneErrorMM tipX tipY tipZ minZ maxZ tipViewSpreadPX previousPose maxNodeShiftPX'.split())
 for prefix,n in [('B',10)]:
  errors=[];spreads=[];jumps=[];expl=[];rest=[]
  for m in range(1,n+1):
   k=prefix+str(m);prev={}
   for p in dict.fromkeys(r['pose'] for r in read(D/'hair-imagegen-v22/manifest.csv')):
    views={}
    for v in poses:
     pts=poses[v][k] if p=='idle' else [draw[p,v,k][j] for j in range(17)]
     assert len(pts)==17 and all(math.isfinite(x) for pt in pts for x in pt)
     views[v]=pts
    spread=max(math.dist(a[-1],b[-1]) for a,b in itertools.combinations(views.values(),2))
    spreads.append((spread,p,k))
    if p=='idle':rest.append((spread,k))
    for v,pts in views.items():
     for j,pt in enumerate(pts):w.writerow([p,v,k,j,*pt])
     mm=[math.dist(x,y)*1690/1432 for x,y in zip(pts,pts[1:])]
     err=max(abs(x-lengths[f'{k}_{j:02}']) for j,x in enumerate(mm,1));errors.append(err)
     key=p.split('-')[0],v;before,old=prev.get(key,('',None));move=''
     if old:
      move=max(map(math.dist,pts,old));jumps.append((move,before,p,v,k))
      if p=='explain-023':expl.append(move)
     prev[key]=p,pts
     s.writerow([p,v,k,sum(mm),err,*pts[-1],min(t[2] for t in pts),max(t[2] for t in pts),spread,before,move])
  print(prefix,len(errors),max(errors),max(rest),max(spreads),max(jumps),max(expl),flush=True)
assert len(draw)==96*8*10
with open('xyz-spread.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('strand pose maxNodeSpreadPX node viewA viewB tipSpreadPX rootSpreadPX'.split())
 for k in dict.fromkeys(r['strand'] for r in read('xyz-summary.csv')):
  for p in dict.fromkeys(r['pose'] for r in read(D/'hair-imagegen-v22/manifest.csv')):
   def point(v,j):return poses[v][k][j] if p=='idle' else draw[p,v,k][j]
   pairs=[(math.dist(point(v,j),point(u,j)),j,v,u) for v,u in itertools.combinations(poses,2) for j in range(17)]
   w.writerow([k,p,*max(pairs),max(x[0] for x in pairs if x[1]==16),max(x[0] for x in pairs if x[1]==0)])
for key,items in itertools.groupby(read('xyz-spread.csv'),lambda r:r['strand']):
 group=list(items);print(key,max(float(r['maxNodeSpreadPX']) for r in group))
