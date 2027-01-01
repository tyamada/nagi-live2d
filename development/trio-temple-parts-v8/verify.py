import csv,math,hashlib,sys
from pathlib import Path
def read(n):return list(csv.DictReader(Path(n).open(encoding='utf-8-sig')))
old=Path(sys.argv[1]);previous=old.parent/'trio-temple-parts-v7'
for name in ['edges.csv','source.png','T1.png','T2.png']:
 a,b=(Path("../TempleParts2")/name).read_bytes(),(old/name).read_bytes()
 if name.endswith('.csv'):a,b=a.splitlines(),b.splitlines()
 assert a==b
frames,steps,coverage=map(read,['frames.csv','steps.csv','coverage.csv'])
assert len(frames)==97 and len(steps)==96 and len(coverage)==194
for i,(a,b) in enumerate(zip(frames,read(previous/'frames.csv'),strict=True)):
 assert int(a['frame'])==i and a['areaV7']==b['areaV7'] and a['earV8']==b['earV7'] and a['lightV7']==b['lightV7']
 assert all(a[k]=='0' for k in ['protectedChanges','gapsV8'])
 assert int(a['areaV8'])==sum(int(r['visible']) for r in coverage[i*2:i*2+2])
 if i in (0,48,96):assert a['areaV8']=='0'
 if i in (60,72):assert a['earV13']==a['earV8'] and float(a['seamV8'])<=float(b['seamV7'])
for i,r in enumerate(steps):assert int(r['from'])==i and int(r['to'])==i+1
for k in ['areaDeltaV7','areaDeltaV8','lightDeltaV7','lightDeltaV8','grayMAD7','grayMAD8']:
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

assert all(r['pixelDiff']=='0' for r in frames)
for a,b in zip(coverage,read(previous/'coverage.csv'),strict=True):
 assert all(a[k]==b[k] for k in ('visible','overHair','meanLuma','peakChange','minX','maxX','minY','maxY'))
mask=read('mask.csv')
samples=read('samples.csv')
assert len(samples)==3074 and len(mask)==194
for a,b,c in zip(mask,coverage,read(previous/'mask.csv'),strict=True):
 assert a['visibleV8']==b['visible']==c['visibleV7']
 assert a['fringe']==c['fringe'] and a['addedRear']==c['addedRear']
for a,b in zip(steps,read(previous/'steps.csv'),strict=True):
 for k in ('areaDeltaV','lightDeltaV','grayMAD'):
  assert a[k+'8']==a[k+'7']==b[k+'7']
keys=['fade','cover','dark','light','presence']
with open('intervals.csv','w',newline='') as file:
 w=csv.writer(file);w.writerow(['from','to','strand']+['maxStep_'+k for k in keys])
 for k in (0,1):
  rows=samples[k::2]
  for i,r in enumerate(rows):
   assert r['strand']=='T'+str(k+1) and float(r['timeFrame'])==i/16
   assert all(0<=float(r[x])<=1 for x in keys+['occlusion'])
   if i%16==0:
    m=mask[i//16*2+k]
    assert abs(float(r['occlusion'])-int(m['frontExcluded'])/int(m['estimatedBound']))<1e-9
   if float(r['yaw'])*(1-2*k)<=0:
    assert all(float(r[x])==0 for x in ('fade','cover','presence'))
  for i in range(96):
   group=rows[i*16:i*16+17]
   delta=[]
   for x in keys:
    values=[float(r[x]) for r in group]
    assert min(values)>=min(values[0],values[-1])-1e-8 and max(values)<=max(values[0],values[-1])+1e-8,(k,i,x)
    delta.append(max(abs(b-a) for a,b in zip(values,values[1:])))
   w.writerow([i,i+1,k+1]+delta)
for x in keys:print(x,max(float(r['maxStep_'+x]) for r in read('intervals.csv')))
