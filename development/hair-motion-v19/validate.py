from strip import *
import statistics
folder=Path(__file__).parent
d=Path(sys.argv[1])
prev={};groups={};n=0
with open('geometry.csv','w',newline='') as g,open('continuity.csv','w',newline='') as f:
 w=csv.writer(g,lineterminator='\n');w.writerow('pose bone meanPairPX peakPairPX fromView toView station'.split())
 t=csv.writer(f,lineterminator='\n');t.writerow('pose view bone previous frames peakStationStepPX perFramePX'.split())
 ids={r['pose'] for r in csv.DictReader(open('audit.csv'))}
 for (p,v,k),a in strips(d,folder):
  centers=[mix(l,r) for l,r in a]
  assert len(a)==129 and all(math.isfinite(x) for pt in centers for x in pt)
  groups.setdefault((p,k),{})[v]=centers
  if p in ids:
   track=p.split('-')[0],v,k
   if track in prev:
    before,b=prev[track];gap=int(p[-3:])-int(before[-3:]);assert gap>0
    shift=max(map(math.dist,b,centers));t.writerow([p,v,k,before,gap,shift,shift/gap]);n+=1
   prev[track]=p,centers
 for (p,k),grp in groups.items():
  assert len(grp)==8
  best=(0,'','',0);total=0
  for v,u in itertools.combinations(grp,2):
   a=list(map(math.dist,grp[v],grp[u]));m=max(a);total+=sum(a)
   best=max(best,(m,v,u,a.index(m)))
  w.writerow([p,k,total/(28*129),*best])
assert n==17280 and len(groups)==2658
for h,field in [('geometry','peakPairPX'),('continuity','perFramePX')]:
 print(max((r for r in csv.DictReader(open(h+'.csv')) if r['pose'] in ids),key=lambda r:float(r[field])))
