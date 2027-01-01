from pathlib import Path
import csv,sys
dev=Path(sys.argv[1])
old=dev/'trio-body-anchor-v15'
def rows(p):
 with Path(p).open(encoding='utf-8-sig') as fp:return list(csv.DictReader(fp))
frames=rows('frames.csv')
prev=rows(old/'frames.csv')
mask=rows('mask.csv')
assert len(frames)==len(prev)==97 and len(mask)==194
for n in ['surface.csv','crown.csv','ear.csv']:
 assert rows(n)==rows(old/n),n
for r,s in zip(rows('review.csv'),rows(old/'review.csv'),strict=True):
 for k in s:
  if r['pose'].startswith('turn-') and k in ('visibleHair','meanRGBChange'):continue
  assert r[k]==s[k],(k,r['pose'])
for a,b in zip(rows('track.csv'),rows(old/'track.csv'),strict=True):
 assert all(a[k]==b[k] for k in ('pose','strand','headX','headY','rootX','rootY','tipX','tipY','pitch','yaw','boneError'))
for i,(r,s) in enumerate(zip(frames,prev)):
 assert all(int(r[k])==0 for k in 'insideLock earChanges eyeChanges browChanges gaps outside'.split()),i
 assert all(r[k]==s[k] for k in 'frame passes T1draw T2draw earVisible'.split()),i
 if i in [0,48,96]:assert r['sha256']==s['sha256']
 for j in [0,1]:assert mask[2*i+j]['visibleV16']==r[f'T{j+1}area'],i
def delta(a,i,k):return round(float(a[i][k])-float(a[i-1][k]),3)
with open('turn-steps.csv','w',newline='') as fp:
 w=csv.writer(fp);w.writerow(['from','to']+[k+str(v) for k in ['T1area','T2area','light','overRear','earVisible'] for v in [15,16]])
 for i in range(1,97):w.writerow([i-1,i]+[delta(a,i,k) for k in ['T1area','T2area','light','overRear','earVisible'] for a in (prev,frames)])
for k in ('T1area','T2area','light'):
 for a in (prev,frames):
  print(k,max((abs(delta(a,i,k)),i) for i in range(1,97)),[delta(a,i,k) for i in (56,57,58,82,83,84)])
c=rows('contact.csv')
assert len(c)==97 and all(float(x['localResidualAfter'])<=float(x['localResidualBefore']) for x in c)
print('contact',sum(int(x['adjusted'])>0 for x in c),[sum(float(x[k]) for x in c) for k in list(c[0])[1:]])
assert len(rows('width.csv'))==194 and max(float(x['centerError']) for x in rows('width.csv'))<1e-9
e=rows('edges.csv')
assert len(e)==3298
import math
for r in rows('width.csv'):
 group=[x for x in e if x['frame']==r['frame'] and x['strand']==r['strand']]
 assert len(group)==17
 width=max(math.hypot(float(x['right'])-float(x['left']),float(x['y2'])-float(x['y1'])) for x in group)
 assert abs(width-float(r['after']))<1e-8
 if r['refWidth']:assert abs(width-float(r['refWidth']))<1e-6
assert sum(float(x['localResidualAfter']) for x in c)<sum(float(x['localResidualBefore']) for x in c)
for key,i in [('T1area',57),('light',83)]:
 assert abs(delta(frames,i,key))<abs(delta(prev,i,key))
for key in ['T1area','T2area','light']:
 assert max(abs(delta(frames,i,key)) for i in range(1,97))<=max(abs(delta(prev,i,key)) for i in range(1,97))
