import csv,math,hashlib,sys
from pathlib import Path
def read(n):return list(csv.DictReader(Path(n).open(encoding='utf-8-sig')))
old=Path(sys.argv[1]);previous=old.parent/'trio-temple-parts-v6'
for name in ['edges.csv','source.png','T1.png','T2.png']:
 a,b=(Path("../TempleParts2")/name).read_bytes(),(old/name).read_bytes()
 if name.endswith('.csv'):a,b=a.splitlines(),b.splitlines()
 assert a==b
frames,steps,coverage=map(read,['frames.csv','steps.csv','coverage.csv'])
assert len(frames)==97 and len(steps)==96 and len(coverage)==194
for i,(a,b) in enumerate(zip(frames,read(previous/'frames.csv'),strict=True)):
 assert int(a['frame'])==i and a['areaV6']==b['areaV6'] and a['earV7']==b['earV6'] and a['lightV6']==b['lightV6']
 assert all(a[k]=='0' for k in ['protectedChanges','gapsV7'])
 assert int(a['areaV7'])==sum(int(r['visible']) for r in coverage[i*2:i*2+2])
 if i in (0,48,96):assert a['areaV7']=='0'
 if i in (60,72):assert a['earV13']==a['earV7'] and float(a['seamV7'])<=float(b['seamV6'])
for i,r in enumerate(steps):assert int(r['from'])==i and int(r['to'])==i+1
for k in ['areaDeltaV6','areaDeltaV7','lightDeltaV6','lightDeltaV7','grayMAD6','grayMAD7']:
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

 if a['strand']=='T1' or not 0<int(a['frame'])<48:
  assert all(a[k]==b[k] for k in ('visible','overHair','meanLuma','peakChange','minX','maxX','minY','maxY'))

mask=read('mask.csv')
for a,b in zip(mask,coverage,strict=True):
 assert a['visibleV6']==b['v6Area'] and a['visibleV7']==b['visible']
 assert int(a['addedRear'])+int(a['fringe'])==int(a['visibleV7'])-int(a['visibleV6'])
for i,r in enumerate(steps):
 if i>=48:
  for k in ('areaDeltaV','lightDeltaV','grayMAD'):
   assert r[k+'6']==r[k+'7']
 else:assert int(r['areaDeltaV7'])*(23.5-i)>=0
art=read(old.parent/'trio-temple-imagegen-v5/shapes.csv')
assert len(art)==32
geo=read('geometry.csv')
with open('reference.csv','w',newline='') as file:
 w=csv.writer(file)
 w.writerow('pose view strand artArea artWidth artArc earDx earDy rigWidth rigArc rootError tipError visibleV6 visibleV7'.split())
 for a in art:
  b=[]
  if a['pose'].startswith('turn'):
   f=int(a['pose'][-3:]);k=int(a['lock'][1])-1
   g=geo[97*k+f];m=mask[2*f+k]
   b=[g['width'],g['arc']]+[round(math.hypot(*[float(g[t+c])-float(a[t+c]) for c in 'XY']),3) for t in ['root','tip']]+[m['visibleV6'],m['visibleV7']]
  w.writerow([a[x] for x in 'pose view lock area maxWidth arc2D tipDxEar tipDyEar'.split()]+(b or ['']*6))
print('changed',sum(int(a['visibleV7'])>int(a['visibleV6']) for a in mask))
for key in ['areaDeltaV6','areaDeltaV7','lightDeltaV6','lightDeltaV7']:
 print(key,max((abs(float(r[key])),r['from']) for r in steps[:48]))
