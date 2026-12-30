from pathlib import Path
import csv
def read(p):return list(csv.DictReader(open(p+'.csv')))
a=read('composite');b=read('frames');c=read('zones');old=read('prior')
assert len(a)==len(b)==len(c)==511 and len(old)==24
assert all(r['frame']==t['frame']==u['frame'] and r['hemCovered']==t['hiddenHem'] and r['hemExposed']==t['exposedHem']=='0' and int(u['handHiddenBySkirt'])==0 and int(u['handVisible'])>0 for r,t,u in zip(a,b,c))
assert sum(r['oldDiagonal']=='false' and int(r['uniformAlpha'])==255 for r in old)==13
with open('joined-summary.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow(['motion','count','minOverlap','maxOverlap','maxBaseClothing','maxArm','maxFoot','minHand','maxHandOverSkirt','maxClosed','framesSmall','maxSmall'])
 for k in ['wave','explain','bow','shift','turn','mouth']:
  t=[r for r in a if r['frame'].startswith(k)]
  def values(n):return [int(r[n]) for r in t]
  row=[k,len(t),min(values('bodyUniformOverlap')),max(values('bodyUniformOverlap')),*[max(values(n)) for n in ['baseClothingVisible','armVisible','footVisible']],min(values('handVisible')),max(values('handOverSkirt')),max(values('largest8')),sum(x>0 for x in values('small8px')),max(values('small8px'))]
  print(row);w.writerow(row)
for k in ['baseClothingVisible','armVisible','handOverSkirt','small8px','largest8']:
 v=max(a,key=lambda r:int(r[k]));print(k,v['frame'],v[k])
print(a[207])

v=list(csv.DictReader(open('../uniform-mesh-v5/composite.csv' if Path('../uniform-mesh-v5').exists() else '../UniformMesh5/composite.csv')))
assert len(v)==511
with open('exposure.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow(['frame','armV5','armV6','shirtV5','shirtV6','overlapV5','overlapV6','closedV5','closedV6'])
 for r,t in zip(v,a):
  assert r['frame']==t['frame']
  w.writerow([r['frame']]+[x[k] for k in ['armVisible','baseClothingVisible','bodyUniformOverlap','closed8px'] for x in [r,t]])
for m in ['wave','explain','bow','shift','turn','mouth']:
 for k in ['armVisible','baseClothingVisible']:
  vals=[(int(x[k]),int(y[k])) for x,y in zip(v,a) if x['frame'].startswith(m)]
  print(m,k,sum(x for x,y in vals),sum(y for x,y in vals),max(y for x,y in vals),sum(y>x for x,y in vals))
