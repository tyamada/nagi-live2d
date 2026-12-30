from shell import *
from verify import check
mesh=defaultdict(list)
with gzip.open('wrap.csv.gz','rt') as f:
 for r in csv.DictReader(f):
  i,v,k,j=int(r['frame']),r['view'],r['bone'],int(r['index'])
  p=mesh[v,k,i]
  assert len(p)==j and float(r['halfWidthCm'])==widths(k,j) and float(r['halfDepthCm'])==.2
  p.append(tuple(float(r[t]) for t in ('xCm','heightCm','posteriorCm')))
audit=writer('recheck','view bone frame next torso head neck earR upperR lowerR earL upperL lowerL maxStepPx maxAccPx')
count=0
for v in views:
 for k in keys[14:]:
  M=[mesh[v,k,i] for i in range(81)]
  world=[]
  for i,P in enumerate(M):
   a,c,s,h=tor(i)
   world.append([(x*K,a[1]+K*(y*c-z*s),a[2]+K*(y*s+z*c)) for x,y,z in P])
   R=coords(i,cloth(i,k,v))
   assert len(P)==18 and P[0]==R[0] and P[-1]==R[-1]
   assert all(x==u and y>=h and z>=r for (x,y,z),(u,h,r) in zip(P[2:],R[1:]))
  for i,P in enumerate(M):
   for l in range(i,min(i+2,81)):
    Q=M[l]
    # Torso: posterior offsets only from node 3 down. Crown above the torso.
    assert min(y for chain in [P,Q] for x,y,z in chain[:5])>1.02*H+.02
    A=coords(i,cloth(i,k,v));B=A if i==l else coords(l,cloth(l,k,v))
    g,err=check(A,B,k,.1)
    assert err<.011
    vals=[-max(required(cell(P,k,j),cell(Q,k,j),part,i,l) for j in range(17)) for part in planes[i]]
    assert min(g,*vals)>0,(v,k,i,l,g,vals)
    step=max(map(dist,world[i],world[l])) if i!=l else ''
    acc=max(dist(sub(y,x),sub(z,y)) for x,y,z in zip(world[i-1],world[i],world[i+1])) if i==l and 0<i<80 else ''
    audit.writerow([v,k,i,l,g,*vals,step,acc]);count+=1
 print(v,flush=True)
assert count==12880
