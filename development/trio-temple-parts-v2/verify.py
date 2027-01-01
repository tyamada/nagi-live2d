import csv,math,hashlib,sys
from pathlib import Path
def read(n):return list(csv.DictReader(Path(n).open(encoding='utf-8-sig')))
old=Path(sys.argv[1])
for name in ['edges.csv','source.png','T1.png','T2.png']:
 a,b=Path(name).read_bytes(),(old/name).read_bytes()
 if name.endswith('.csv'):a,b=a.splitlines(),b.splitlines()
 assert a==b
frames,steps,coverage=map(read,['frames.csv','steps.csv','coverage.csv'])
assert len(frames)==97 and len(steps)==96 and len(coverage)==194
for i,(a,b) in enumerate(zip(frames,read(old/'inspect.csv'),strict=True)):
 assert int(a['frame'])==i and a['areaV1']==b['changed']
 assert all(a[k]=='0' for k in ['protectedChanges','gapsV2'])
 assert int(a['areaV2'])==sum(int(r['visible']) for r in coverage[i*2:i*2+2])
 if i in (0,48,96):assert a['areaV2']=='0'
 if i in (60,72):assert a['earV13']==a['earV2'] and float(a['seamV2'])<float(a['seamV1'])
for i,r in enumerate(steps):assert int(r['from'])==i and int(r['to'])==i+1
for k in ['areaDeltaV1','areaDeltaV2','lightDeltaV1','lightDeltaV2','grayMAD1','grayMAD2']:
 print(k,max((abs(float(r[k])),r['from']) for r in steps))
v=read('edges.csv')
assert len(v)==3298
with open('geometry.csv','w',newline='') as file:
 w=csv.writer(file);w.writerow('strand frame rootX rootY tipX tipY arc width minWidth maxStep visibleDelta'.split())
 for k,h in enumerate(('T1','T2')):
  prev=None
  for i in range(97):
   j=(2*i+k)*17;rows=v[j:j+17]
   assert all(r['strand']==h and int(r['frame'])==i for r in rows)
   p=[(float(r[x]),float(r[y])) for r in rows for x,y in [('left','y1'),('right','y2')]]
   c=[((a[0]+b[0])/2,(a[1]+b[1])/2) for a,b in zip(p[::2],p[1::2])]
   widths=[b[0]-a[0] for a,b in zip(p[::2],p[1::2])]
   assert min(widths)>0 and all(a[1]<b[1] for a,b in zip(c,c[1:]))
   def visible(f):return int(coverage[2*f+k]['visible'])
   w.writerow([h,i,*c[0],*c[-1],sum(map(math.dist,c,c[1:])),max(widths),min(widths),max(map(math.dist,p,prev)) if i else 0,visible(i)-visible(i-1) if i else 0])
   prev=p
