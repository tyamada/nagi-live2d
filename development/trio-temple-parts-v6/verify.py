import csv,math,hashlib,sys
from pathlib import Path
def read(n):return list(csv.DictReader(Path(n).open(encoding='utf-8-sig')))
old=Path(sys.argv[1]);previous=old.parent/'trio-temple-parts-v5'
for name in ['edges.csv','source.png','T1.png','T2.png']:
 a,b=(Path("../TempleParts2")/name).read_bytes(),(old/name).read_bytes()
 if name.endswith('.csv'):a,b=a.splitlines(),b.splitlines()
 assert a==b
frames,steps,coverage=map(read,['frames.csv','steps.csv','coverage.csv'])
assert len(frames)==97 and len(steps)==96 and len(coverage)==194
for i,(a,b) in enumerate(zip(frames,read(previous/'frames.csv'),strict=True)):
 assert int(a['frame'])==i and a['areaV5']==b['areaV5'] and a['earV6']==b['earV5'] and a['lightV5']==b['lightV5']
 assert all(a[k]=='0' for k in ['protectedChanges','gapsV6'])
 assert int(a['areaV6'])==sum(int(r['visible']) for r in coverage[i*2:i*2+2])
 if i in (0,48,96):assert a['areaV6']=='0'
 if i in (60,72):assert a['earV13']==a['earV6'] and float(a['seamV6'])<=float(b['seamV5'])
for i,r in enumerate(steps):assert int(r['from'])==i and int(r['to'])==i+1
for k in ['areaDeltaV5','areaDeltaV6','lightDeltaV5','lightDeltaV6','grayMAD5','grayMAD6']:
 print(k,max((abs(float(r[k])),r['from']) for r in steps))
v=read(old/'edges.csv')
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

for a,b in zip(read('geometry.csv'),read(previous/'geometry.csv'),strict=True):
 assert all(a[k]==b[k] for k in a if k!='visibleDelta')
for a,b in zip(coverage,read(previous/'coverage.csv'),strict=True):
 if a['strand']=='T2' or int(a['frame']) not in (*range(50,55),*range(76,80)):
  assert all(a[k]==b[k] for k in ('frame','strand','visible','overHair','meanLuma','peakChange','minX','maxX','minY','maxY'))


assert all(0<int(r['areaDeltaV6'])<250 for r in steps[56:62])
assert steps[55]['areaDeltaV6']=='178' and steps[88]['areaDeltaV6']=='-209'
oldcov=read(previous/'coverage.csv')
for a,b in zip(coverage,oldcov,strict=True):
 assert int(a['visible'])-int(a['overHair'])==int(b['visible'])-int(b['overHair'])
 if 76<=int(a['frame'])<=79:
  assert a['visible']==b['visible']
  r=frames[int(a['frame'])]
  assert r['seamV5']==r['seamV6']
def jump(rows):
 return abs(float(rows[156]['meanLuma'])-float(rows[154]['meanLuma']))
assert jump(coverage)<jump(oldcov)
assert abs(float(steps[77]['lightDeltaV6']))<abs(float(steps[77]['lightDeltaV5']))
print(jump(oldcov),jump(coverage))

assert all(0<int(r['areaDeltaV6'])<=235 for r in steps[49:55])
for i in (55,58,82,88):
 for k in ('areaDeltaV','lightDeltaV','grayMAD'):
  assert steps[i][k+'6']==steps[i][k+'5']
