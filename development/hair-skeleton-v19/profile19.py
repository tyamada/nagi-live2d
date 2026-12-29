from guide19 import sample,rows,math,mean,csv
from collections import defaultdict
P=defaultdict(list);G=defaultdict(list);R=defaultdict(list)
for r in rows('projection'):P[r['view'],r['lock']].append([float(r[c]) for c in ('px','py','width')])
for r in rows('guide'):G[r['view'],r['lock']].append([float(r[c]) for c in ('x','y','width')])
for r in rows('../hair-model-v60/audit-v60/profiles'):R[r['view'],r['id']].append(r)
with open('shape.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('view lock guide artLength projectedLength lengthDelta edgeMAE hiddenCenterMAE'.split())
 for r in rows('fit'):
  t=r['view'],r['lock'];a=G.get(t,P[t])
  L=sum(math.dist(x[:2],y[:2]) for x,y in zip(a,a[1:]))
  e=[];h=[]
  for q in R[t]:
   x,y,b=sample(a,int(q['y']))
   l,u=int(q['left']),int(q['right'])
   e.extend([abs(x-(b-1)/2-l),abs(x+(b-1)/2-u)])
   if not int(q['fullWidth']):h.append(abs(x-(l+u)/2))
  w.writerow([*t,int(t in G),r['artLength'],L,L-float(r['artLength']),mean(e),mean(h) if h else ''])
