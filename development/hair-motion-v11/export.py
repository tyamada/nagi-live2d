from base import *
w=writer('continuity','frame view bone oldStep controlStep surfaceStep oldTipAcc controlTipAcc surfaceTipAcc controlMaxStep surfaceMaxStep controlMaxAcc surfaceMaxAcc bindMaxPx')
with gzip.open('ribbons.csv.gz','wt',newline='') as f:
 o=csv.writer(f,lineterminator=chr(10))
 o.writerow('frame view bone node xPx yPx zPx halfWidthCm halfDepthCm'.split())
 for v in views:
  for k in keys[14:]:
   paths=[[fn(i,k,v) for i in range(81)] for fn in [baseline,fixed,cloth]]
   for i,q in enumerate(paths[-1]):
    for j,p in enumerate(q):
     o.writerow([i,v,k,j,*p,half(k,j),.2])
    values=[]
    for a in paths:
     step=list(map(dist,a[i],a[i+1])) if i<80 else ['']
     acc=[dist(sub(y,x),sub(z,y)) for x,y,z in zip(a[i-1],a[i],a[i+1])] if 0<i<80 else ['']
     values.append((step[-1],acc[-1],max(step),max(acc)))
    w.writerow([i,v,k,*[x for j,t in enumerate(zip(*values)) for x in t[int(j>=2):]],max(map(dist,q,paths[1][i]))])
