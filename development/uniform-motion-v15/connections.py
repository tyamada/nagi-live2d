import csv,math,collections,sys
from pathlib import Path
def load(path):
 p=collections.defaultdict(dict)
 for r in csv.DictReader(open(path/'xyz.csv')):
  p[r['pose'],r['view']][r['point']]=tuple(float(r[q]) for q in ('x','y','z'))
 return p
pairs=[('tuck','shirtHem')]+[('seam'+str(i),'hidden'+str(i)) for i in range(8)]
pairs+=[(s+a,s+b) for s in 'RL' for a,b in [('elbow','bend'),('wrist','edge'),('wrist','cuff'),('ankle','hose'),('toe','sockToe')]]
a,b=load(Path(sys.argv[1])),load(Path('.'))
assert a.keys()==b.keys() and len(a)==768
with open('connections.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('pose view start end v14 v15 difference'.split())
 for k in b:
  for x,y in pairs:
   d,e=[math.dist(p[k][x],p[k][y]) for p in (a,b)]
   assert abs(e-d)<.00005,(k,x,y,e,d)
   w.writerow([*k,x,y,round(d,5),round(e,5),round(e-d,5)])
print('checked',len(b)*len(pairs))
