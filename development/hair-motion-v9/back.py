import sys,statistics
from pathlib import Path
exec(Path('motion.py').read_text(encoding='utf8').split('tab=writer')[0])
old={(r['view'],int(r['frame']),r['bone']):r['tipMinusShoulder'] for r in read(d/'hair-motion-v8/back.csv')}
seq=frames['out']['bow']
def at(p,y):
 for a,b in zip(p,p[1:]):
  if a[1]<=y<=b[1]:return a[2]+(b[2]-a[2])*(y-a[1])/(b[1]-a[1])
 return None
with open('back.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow('view frame bone oldTipMinusShoulder tipMinusShoulder shoulderBehind chestBehind lumbarBehind minSpineBehind'.split())
 for v in views:
  for i,frame in enumerate(seq):
   sh,ch,lu=[joint(frame,n) for n in ['Shoulder.L','Chest','Lumbar']]
   for k in keys[14:]:
    p=run(seq,i,k,v);prev=follow(seq,i,k,v)
    assert dist(p[0],prev[0])<1e-7
    if not i or i==80:assert max(dist(a,b) for a,b in zip(p,rest[v][k]))<1e-7
    def gap(a):
     z=at(p,a[1])
     return a[2]-z if z!=None else None
    samples=[]
    for a,b0 in [(sh,ch),(ch,lu)]:
     for y in [a[1],b0[1]]+[u[1] for u in p if a[1]<u[1]<b0[1]]:
      z=at(p,y)
      if z!=None:samples.append(a[2]+(b0[2]-a[2])*(y-a[1])/(b0[1]-a[1])-z)
    w.writerow([v,i,k,old[v,i,k],p[-1][2]-sh[2],gap(sh),gap(ch),gap(lu),min(samples)])
data=read(Path('back.csv'))
for c in list(data[0])[3:]:
 vals=[float(r[c]) for r in data if r[c]];print(c,len(vals),min(vals),max(vals))
for i in [16,28,40,56,64]:
 a=[r for r in data if int(r['frame'])==i and r['view']=='left90']
 print(i,*[round(statistics.mean(float(r[c]) for r in a),2) for c in list(data[0])[3:7]])
