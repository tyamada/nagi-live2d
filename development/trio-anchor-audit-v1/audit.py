from pathlib import Path
import sys,json,csv,math,gzip,itertools,collections
d=Path(sys.argv[1]);b=d/'base-body-v1'
def read(p):return list(csv.DictReader(p.open(encoding='utf-8-sig')))
def js(p):return json.loads(p.read_text(encoding='utf-8-sig').split('=',1)[-1].strip().rstrip(';') if p.suffix=='.js' else p.read_text(encoding='utf-8-sig'))
def write(name,rows):
 with open(name+'.csv','w',newline='',encoding='utf8') as f:
  w=csv.DictWriter(f,rows[0],lineterminator='\n');w.writeheader()
  for r in rows:w.writerow({k:round(x,7) if isinstance(x,float) else x for k,x in r.items()})
def sub(a,b):return tuple(x-y for x,y in zip(a,b))
def add(a,b):return tuple(x+y for x,y in zip(a,b))
def mul(a,s):return tuple(x*s for x in a)
def norm(a):return math.hypot(*a)
B=b/'rig-v1';U=d/'uniform-rig-v1'
br,ur=js(B/'rig.json'),js(U/'rig.json')
bp,up=js(B/'points.js'),js(U/'points.js')
frames=js(b/'motion-v5/frames.json');sk=js(b/'skeleton-v5/skeleton.json')['j']
dep=js(U/'depth.json');K=br['unit'];sc=ur['scale'];un=[q[2] for q in up['nodes']]
assert un==[n['name'] for n in ur['nodes']] and frames['names']==bp['names']==br['names']
names=bp['names'];bb=read(d/'uniform-skeleton-v16/bones.csv')
pairs=dict(waist='Lumbar',chest='Chest',neck='Neck',head='Head')
for s in 'RL':
 for a,c in zip('shoulder elbow wrist hand hip knee ankle toe'.split(),'Shoulder Elbow Wrist Palm Hip Knee Ankle Toe'.split()):pairs[s+a]=c+'.'+s
pairs.update(EyeR='Eye.R',EyeL='Eye.L',Chin='Chin',EarR='Ear.R',EarL='Ear.L')
layers=[]
for folder,part,mesh,rig in [('body',b/'parts-v1',b/'mesh-v17',B),('uniform',d/'uniform-parts-v1',d/'uniform-mesh-v6',U)]:
 body=folder=='body'
 src={('Art'+a['layer'] if body else a['name']):a['target' if body else 'rigGuides'] for a in read(part/'layers.csv')}
 if body:src.update({'Fill'+a['layer']:a['target'] for a in read(part/'reserve.csv')})
 valid=({a[k] for a in br['links'] for k in ('rotation','warp')}|set('WarpLidR WarpLidL WarpLips WarpNose'.split())) if body else {'GridU_'+n for n in un[1:]}
 params={a['id'] for a in br['params']} if body else {'ParamU_'+n for n in ur['parameters']}
 for m in frames['out']:
  curves=js(rig/'motions'/(m+'.motion3.json'))['Curves']
  used=set(t['Id'] for t in curves if t['Target']=='Parameter');print(m,len(used),len(params),list(used-params)[:2]);assert used<=params
 for a in read(mesh/'mesh.csv'):
  k=a['mesh' if body else 'name'];p=a['parent'];g=src.pop(k,'')
  layers.append(dict(model=folder,mesh=k,guide=g,parent=p,known=int(p in valid),match='extra' if not g else 'listed' if p in g.split() else 'different',drivers=a.get('driver',''),vertices=a['vertices']))
 print(folder,'unmatched',len(src),list(src)[:10],collections.Counter(a['match'] for a in layers if a['model']==folder),set(a['parent'] for a in layers if not a['known']))
write('layers',layers)
def bodypts(f):return {n:(592+K*f[i],1529-K*f[i+2],-K*f[i+1]) for j,n in enumerate(names) for i in [11+3*j]}
def upoints(key):
 z=dict(zip(dep['points'],dep['frames'][key]))
 return {n:(x,y,sc*z[n]) if n in z else (x,y) for n,(x,y,h) in zip(un,up['frames'][key])}
rows=[];steps=[];base={};rest=bodypts(frames['out']['wave'][0])
for m,seq in frames['out'].items():
 for i,f in enumerate(seq):
  key=f'{m}-{i:03d}';u=upoints(key);p=bodypts(f);r=bp['preview'][m][i]
  e=max(math.dist(p[n][:2],r[2*j:2*j+2]) for j,n in enumerate(names))
  le=max(abs(math.dist(p[n],p[t['parent']])/K-t['cm']) for n,t in sk.items() if t['parent'] in p)
  ue=max(abs(math.dist(u[t['parent']],u[t['child']])/sc-float(t['length'])) for t in bb)
  steps.append(dict(pose=key,bodyRigPx=e,bodyBoneCm=le,uniformBoneUnits=ue,hem=math.dist(u['tuck'],u['shirtHem'])/sc))
  for a,c in pairs.items():
   v=sub(u[a],p[c]);o=base.setdefault(a,v);q=sub(v,o)
   rows.append(dict(pose=key,body=c,uniform=a,dx=v[0],dy=v[1],dz=v[2] if len(v)>2 else '',distanceXY=norm(v[:2]),afterRestXY=norm(q[:2]),afterRest3D=norm(q) if len(v)>2 else ''))
write('anchors',rows);write('checks',steps)
print('errors',[(k,max(a[k] for a in steps)) for k in steps[0] if k!='pose'])
print([(a['uniform'],round(a['dy'],2)) for a in rows[:25]])
summary=[]
for m in frames['out']:
 for a in pairs:
  group=[x for x in rows if x['pose'].startswith(m+'-') and x['uniform']==a]
  t=max(group,key=lambda x:x['afterRestXY'])
  summary.append(dict(motion=m,point=a,restDY=base[a][1],maxXY=max(x['distanceXY'] for x in group),maxAfterRestXY=t['afterRestXY'],at=t['pose'],maxAfterRest3D=max(x['afterRest3D'] for x in group)))
 print(m,sorted([(round(a['maxAfterRestXY'],2),a['point'],a['at']) for a in summary if a['motion']==m],reverse=True)[:3])
write('summary',summary)


keys=js(d/'hair-skeleton-v24/poses.json')
binding={(r['view'],r['bone']):r['art'] for r in read(d/'hair-skeleton-v24/binding.csv')}
length=js(d/'hair-skeleton-v1/skeleton.json')['chains']
def rot(p,f):
 a=math.atan2(f[3],f[2]);b=math.atan2(f[7],f[6]);x,y,z=p
 y,z=y*math.cos(b)+z*math.sin(b),z*math.cos(b)-y*math.sin(b)
 return x*math.cos(a)+z*math.sin(a),y,z*math.cos(a)-x*math.sin(a)
hair=[];cache={};baseRoot=sub(rest['Head'],(592,0,0))
with gzip.open(d/'hair-motion-v17/bones.csv.gz','rt') as file:
 for (k,v,n),group in itertools.groupby(csv.DictReader(file),lambda r:(r['pose'],r['view'],r['bone'])):
  pts=list(group);assert len(pts)==17 and pts[0]['art']==binding[v,n]
  xyz=[tuple(float(t[h]) for h in 'xyz') for t in pts]
  if k not in cache:
   m,i=('wave',0) if k=='idle' else k.split('-');f=frames['out'][m][int(i)]
   cache[k]=f,sub(bodypts(f)['Head'],(592,0,0)),sub(upoints('wave-000' if k=='idle' else k)['head'],(592,0,0))
  f,h,u=cache[k];arm=rot(sub(keys[v][n][0],baseRoot),f)
  err=max(abs(math.dist(x,y)-z) for x,y,z in zip(xyz,xyz[1:],length[n]['lengths']))
  hair.append(dict(pose=k,view=v,bone=n,art=pts[0]['art'],rootToBody=math.dist(xyz[0],add(h,arm)),rootToUniform=math.dist(xyz[0],add(u,arm)),boneError=err))
write('hair',hair)
for m in ['idle',*frames['out']]:
 a=[r for r in hair if r['pose'].split('-')[0]==m];print(m,len(a),len(set(r['pose'] for r in a)),*[round(max(t[k] for t in a),7) for k in ['rootToBody','rootToUniform','boneError']])
for v,fields in [(B,['positionPx','connectionPx','lengthCm']),(U,['position','connection','join','lengthError','hemError'])]:
 t=read(v/'verification.csv');print(len(t),[max(float(q[k]) for q in t) for k in fields])
for v,fields in [(b/'mesh-v17',['holes','inversions']),(d/'uniform-mesh-v6',['inverted','exposedHem','clipped','largestHole'])]:
 t=read(v/'frames.csv');print(len(t),[max(float(q[k]) for q in t) for k in fields])
# Compare independent translation and a fixed-length forward chain.
test=[];dims=[];start=upoints('wave-000')
support=[t for t in bb if t['group']=='support' and t['child'] in pairs]
assert len(support)==19
for t in support:
 a,c=t['parent'],t['child'];l=float(t['length'])*sc
 dims.append(dict(parent=a,child=c,bodyPx=math.dist(rest[pairs[a]],rest[pairs[c]]),clothPx=l))
for m,seq in frames['out'].items():
 for i,f in enumerate(seq):
  key=f'{m}-{i:03d}';p=bodypts(f);u=upoints(key)
  want={a:add(start[a],sub(p[c],rest[c])) for a,c in pairs.items() if a in dep['points']}
  fk={'waist':want['waist']};stretch={};err={}
  for t in support:
   a,c=t['parent'],t['child'];l=float(t['length'])*sc
   v=sub(want[c],want[a]);stretch[c]=abs(norm(v)-l)
   fk[c]=add(fk[a],mul(v,l/norm(v)))
   err[c]=math.dist(fk[c],want[c])
   assert abs(math.dist(fk[a],fk[c])-l)<1e-7
  test.append(dict(pose=key,translationLengthError=max(stretch.values()),link=max(stretch,key=stretch.get),fkResidual=max(err.values()),joint=max(err,key=err.get),fkWrist=err['Rwrist'],fkHead=err['head'],fkFoot=max(err['Rankle'],err['Lankle']),motionMismatch=max(math.dist(u[c],want[c]) for c in fk)))
write('transfer',test);write('lengths',dims)
for m in frames['out']:
 a=[t for t in test if t['pose'].startswith(m)]
 print(m,[(round(q[x],3),q['pose'],q[k]) for x,k in [('translationLengthError','link'),('fkResidual','joint')] for q in [max(a,key=lambda r:r[x])]])
print('hair contact (excluding head)',{c:max(float(r[c]) for r in read(d/'hair-motion-v19/contact.csv')) for c in 'ear neck torso upper forearm hand leg'.split()})
print('residuals')
for m in frames['out']:
 print(m,*[round(max(x['afterRest3D'] for x in rows if x['pose'].startswith(m) and x['uniform']==a),2) for a in ('neck','head','Rshoulder','Rwrist','Rhand','Rankle')])
# Necessary reach condition for each sleeve if shoulder/wrist follow rest-adjusted displacements.
arms=[]
for m,seq in frames['out'].items():
 for i,f in enumerate(seq):
  k=f'{m}-{i:03d}';p=bodypts(f)
  for s in 'RL':
   a,e,w=[s+t for t in ('shoulder','elbow','wrist')]
   l1,l2=[next(t['clothPx'] for t in dims if t['child']==c) for c in [e,w]]
   target=[add(start[t],sub(p[pairs[t]],rest[pairs[t]])) for t in [a,e,w]]
   lengthSW=math.dist(target[0],target[2])
   arms.append(dict(pose=k,side=s,reach=lengthSW,capacity=l1+l2,unreachable=max(0,lengthSW-l1-l2,abs(l1-l2)-lengthSW)))
write('reach',arms)
for m in frames['out']:
 t=[a for a in arms if a['pose'].startswith(m)];print(m,sum(a['unreachable']>.01 for a in t),max(t,key=lambda r:r['unreachable']))
for v,fields in [(B,br['params']),(U,ur['parameters'])]:
 ids={r['id'] for r in fields} if v==B else {'ParamU_'+n for n in fields}
 driven=set()
 for m in frames['out']:
  for r in js(v/'motions'/(m+'.motion3.json'))['Curves']:
   if r['Target']=='Parameter' and max(r['Segments'][1::3])-min(r['Segments'][1::3])>1e-7:driven.add(r['Id'])
 print(len(ids-driven),sorted(ids-driven)[:10])
assert len(rows)==511*25 and len(hair)==21264 and not any(not t['known'] for t in layers)
ik=[]
for m,seq in frames['out'].items():
 prev={}
 for i,f in enumerate(seq):
  k=f'{m}-{i:03d}';p=bodypts(f);u=upoints(k)
  for s in 'RL':
   a,e,w=[s+t for t in ('shoulder','elbow','wrist')]
   l1,l2=[next(t['clothPx'] for t in dims if t['child']==c) for c in [e,w]]
   goal=add(start[w],sub(p[pairs[w]],rest[pairs[w]]))
   v=sub(goal,u[a]);axis=mul(v,1/norm(v));r=max(abs(l1-l2),min(l1+l2,norm(v)))
   mid=(r*r+l1*l1-l2*l2)/(2*r)
   arm=sub(u[e],u[a]);pole=sub(arm,mul(axis,sum(x*y for x,y in zip(axis,arm))))
   q=add(add(u[a],mul(axis,mid)),mul(pole,math.sqrt(max(0,l1*l1-mid*mid))/norm(pole)))
   wrist=add(u[a],mul(axis,r))
   assert max(abs(math.dist(u[a],q)-l1),abs(math.dist(q,wrist)-l2))<1e-6
   ik.append(dict(pose=k,side=s,before=math.dist(goal,u[w]),after=math.dist(goal,wrist),elbowOffset=math.dist(q,u[e]),elbowStep=math.dist(q,prev.get(s,q))))
   prev[s]=q
write('ik',ik)
for m in frames['out']:
 a=[r for r in ik if r['pose'].startswith(m)]
 print(m,[(h,round(max(t[h] for t in a),3),max(a,key=lambda r:r[h])['pose']) for h in ('before','after','elbowOffset','elbowStep')])
controls=[]
for part,folder,ids in [('body',B,[r['id'] for r in br['params']]),('uniform',U,['ParamU_'+n for n in ur['parameters']])]:
 state={k:{} for k in ids}
 for m in frames['out']:
  v=js(folder/'motions'/(m+'.motion3.json'))
  for c in v['Curves']:
   if c['Target']!='Parameter':continue
   z=c['Segments'];assert set(z[2::3])=={0}
   state[c['Id']][m]=max(z[1::3])-min(z[1::3])
 for k,t in state.items():
  controls.append(dict(model=part,parameter=k,**{m:t.get(m,0) for m in frames['out']}))
 print(part,'unused',sum(max(t.values(),default=0)<1e-7 for t in state.values()))
write('controls',controls)
print('drivers not in body rig',set(x for a in layers for x in a['drivers'].split('+') if x)-{r['id'] for r in br['params']})
print('min/max hem',min(t['hem'] for t in steps),max(t['hem'] for t in steps))
print('endpoint',max(r['afterRestXY'] for r in rows if int(r['pose'].split('-')[1]) in [0,len(frames['out'][r['pose'].split('-')[0]])-1]))
print('extra shifts',[(n['name'],n['parent']) for n in ur['nodes'][-11:]])
