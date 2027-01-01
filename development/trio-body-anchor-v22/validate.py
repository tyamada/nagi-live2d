from pathlib import Path
import math,csv,statistics as st,sys
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
def put(p,r):
 with open(p,'w',newline='') as fp:
  f=csv.DictWriter(fp,list(r[0]));f.writeheader();f.writerows(r)
old=Path('../Trio21')
views='front right45 right90 right135 back left135 left90 left45'.split()
joints=Path('names.txt').read_text().split()
names='Base Pelvis Lumbar Chest Collar Neck Head Crown Chin Ear.R Ear.L Eye.R Eye.L Shoulder.R Shoulder.L Elbow.R Elbow.L Wrist.R Wrist.L Ankle.R Ankle.L'.split()
T=[r.split() for r in Path('input.txt').read_text().splitlines()]
def xyz(r,k):
 i=13+3*joints.index(k);return tuple(map(float,r[i:i+3]))
def project(r,k,v):
 x,y,z=xyz(r,k);a=views.index(v)*math.pi/4
 return 592+(x*math.cos(a)-y*math.sin(a))*1442/169,1529-z*1442/169
put('points.csv',[dict(pose=r[0],**{k+'_'+a:x for k in joints for a,x in zip('xyz',xyz(r,k))}) for r in T])
rows=read('poses.csv');prev=read(old/'poses.csv')
assert len(rows)==len(prev)==4096
ab=[];key=[]
by={v:read(v+'-attach.csv') for v in views[1:]}
for v in views:
 now=[z for z in rows if z['view']==v and z['kind']!='idle']
 last=[z for z in prev if z['view']==v and z['kind']!='idle']
 for i,(r,p,q) in enumerate(zip(T,now,last,strict=True)):
  id=r[0];assert p['pose']==id==q['pose']
  x,y=project(r,'Head',v)
  a=by[v][i] if v!='front' else {}
  if a:assert a['pose']==id
  def dist(z,lead=0):return math.hypot(float(z['headX'])-x-lead,float(z['headY'])-y)
  err=dist(p,float(a.get('leadX',0)))
  assert err<.001,(v,id,err)
  if a:
   assert dist(a)<.001
   for k,b in [('Shoulder.R','shoulderR'),('Shoulder.L','shoulderL'),('Neck','neck')]:
    u,w=project(r,k,v)
    assert abs(float(a[b+'Y'])-w)<.001
    if not id.startswith('bow'):assert abs(float(a[b+'X'])-u)<.001
  if id.endswith('-000') or i==510 or T[i+1][0].endswith('-000'):
   for k in ['headX','headY','hairHead','hairSuit','suitBody','T1','T2']:
    assert p[k]==q[k],(id,v,k,p[k],q[k])
  if v=='back':assert int(p['T1'])==int(p['T2'])==0
  z=dict(view=v,pose=id,commonX=x,commonY=y,headErr=err,**{k:a.get(k,'') for k in by['left90'][0] if k not in ['pose','headX','headY']})
  ab.append(z)
  if p['kind']=='key':
   key.append(dict(view=v,pose=id,scope=p['scope'],iou21=q['iou'],iou22=p['iou'],diff=round(float(p['iou'])-float(q['iou']),6),hair21=q['hairIOU'],hair22=p['hairIOU'],dx21=q['headDx'],dx22=p['headDx']))
put('registration.csv',ab);put('change.csv',key)
for m in ['wave','explain','bow','shift','turn','mouth']:
 z=[a for a in key if a['pose'].startswith(m) and a['view']!='front']
 print(m,len(z),*[round(st.mean(float(t[k]) for t in z),5) for k in ['iou21','iou22']],min(z,key=lambda t:t['diff'])['diff'])
print('max head error',max(t['headErr'] for t in ab))
print('worst',sorted(key,key=lambda r:r['diff'])[:2])
print('shift015',[(r['view'],r['iou21'],r['iou22']) for r in key if r['pose']=='shift-015'])
