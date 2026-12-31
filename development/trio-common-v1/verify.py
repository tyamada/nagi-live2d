from build import *
from tracks import load,project,strips
sys.dont_write_bytecode=True
d=Path(sys.argv[1])
g=js(Path('graph.json'));frames=[];steps=[];stats=[];parts=[];idle={}
for path,sha in g['sourceHash'].items():assert hashlib.sha256((d/path).read_bytes()).hexdigest()==sha
names=g['layout'];assert len(names)==len(set(names))==648
seen=set()
for x,y,t,group in g['edges']:
 assert x in names and y in names and y not in seen
 seen.add(y)
assert set(names)-seen=={'B/Base','U/waist'}|{f'H/{n}/0' for n in js(d/'hair-skeleton-v1/skeleton.json')['chains']}
for y in seen:
 z=y
 for _ in range(160):
  if z not in seen:break
  z=next(x for x,n,_,_ in g['edges'] if n==z)
 else:raise AssertionError('cycle')
keymap=collections.defaultdict(dict)
for a in read(d/'uniform-motion-v16/xyz.csv'):
 keymap[a['view'],a['pose']]['U/'+a['point']]=(float(a['x'])/9,-float(a['z'])/9,(1525-float(a['y']))/9)
assert len(keymap)==768 and all(len(a)==149 for a in keymap.values())
b=d/'base-body-v1'
def rig(p):return json.loads((p/'points.js').read_text().split('=',1)[1].strip().rstrip(';'))
br=rig(b/'rig-v1');ur=rig(d/'uniform-rig-v1')
anchors=read(Path('sources.csv'));native={(a['view'],a['pose']):int(a['sourceCount']) for a in anchors}
assert sum(native.values())==21264
fdata=js(b/'motion-v5/frames.json')
motion={f'{m}-{i:03d}':f for m,seq in fdata['out'].items() for i,f in enumerate(seq)}
motion['idle']=motion['wave-000']
groups={p:[n for n in names if n[0]==p] for p in 'BUH'}
def peaks(row,data,field):
 for p in groups:
  k=max(groups[p],key=data.get);row[p+field]=data[k];row[p+field+'Point']=k
for v in views:
 prev=None;vel=None;prevkey=None;att=g['attachments'][v]
 assert len(att)==44
 for k,q in load(v,Path.cwd()):
  assert all(math.isfinite(a) for p in q.values() for a in p)
  m=k.split('-')[0];f=motion[k]
  if k=='idle':idle=q
  err={p:0 for p in groups}
  for x,y,t,group in g['edges']:err[x[0]]=max(err[x[0]],abs(dist(q[x],q[y])-t))
  join=max(dist(q[x],q[y]) for x,y in g['coincident'])
  e=max(dist(q['B/'+n],f[11+j*3:14+j*3]) for j,n in enumerate(fdata['names']))
  assert max(e,join,*err.values())<1e-6,(k,v,err,join)
  row=dict(view=v,pose=k,bodyErrorCm=e,bodyLengthCm=err['B'],clothLengthCm=err['U'],hairLengthCm=err['H'],jointGapCm=join,hemCm=dist(q['U/tuck'],q['U/shirtHem']),sourceHair=native[v,k])
  root=0;res={};res3={}
  for name,a in att.items():
   anchor=a['driver']
   if name.startswith('H/'):
    root=max(root,dist(q[name],add(q[anchor],world(a['restOffset'],f))))
    continue
   if m=='bow' and name=='U/waist':anchor='B/Lumbar'
   offset=sub(q[name],q[anchor]);delta=sub(offset,sub(idle[name],idle[anchor]))
   res3[name]=hypot(*delta)
   res[name]=dist(project(delta,v,g),(592,1529))
   if v=='front':parts.append(dict(pose=k,uniform=name,body=anchor,dxCm=offset[0],dyCm=offset[1],dzCm=offset[2],changePx=res[name],changeCm=res3[name]))
  assert root<1e-6
  row.update(rootCm=root,peakPx=max(res.values()),at=max(res,key=res.get),peakCm=max(res3.values()),at3D=max(res3,key=res3.get))
  row['hairCollarCm']=min(dist(q[n],q['U/collar']) for n in groups['H'])
  row['hairShoulderCm']=min(dist(q[n],q['U/'+s+'shoulder']) for n in groups['H'] for s in 'RL')
  if (v,k) in keymap:
   row['uniformSourceCm']=max(dist(q[n],p) for n,p in keymap[v,k].items())
   assert row['uniformSourceCm']<.00001,(v,k,row)
  else:row['uniformSourceCm']=''
  if v=='front':
   a,i=('wave',0) if k=='idle' else k.split('-')
   r=br['preview'][a][int(i)];t=ur['frames']['wave-000' if k=='idle' else k]
   row['bodyRigPx']=max(dist(project(q['B/'+n],v,g),r[j*2:j*2+2]) for j,n in enumerate(br['names']))
   row['clothRigPx']=max(dist(project(q['U/'+n[2]],v,g),xy[:2]) for n,xy in zip(ur['nodes'][:149],t))
   assert row['bodyRigPx']<.01 and row['clothRigPx']<.02,(k,row)
  else:row['bodyRigPx']=row['clothRigPx']=''
  row['returnCm']=''
  if k=='idle' or int(k[-3:]) in (0,len(fdata['out'][m])-1):
   row['returnCm']=max(dist(q[n],idle[n]) for n in names)
   assert row['returnCm']<1e-6,(v,k,row['returnCm'])
  frames.append(row)
  if prevkey is not None and prevkey.split('-')[0]==m:
   dv={n:sub(q[n],prev[n]) for n in names}
   line=dict(view=v,start=prevkey,end=k)
   peaks(line,{n:hypot(*z) for n,z in dv.items()},'stepCm')
   peaks(line,{n:dist(z,vel[n]) if vel else 0 for n,z in dv.items()},'secondCm')
   if vel is None:
    for p in groups:line[p+'secondCm']=line[p+'secondCmPoint']=''
   changes={n:dist(dv[n],dv[('B/Lumbar' if m=='bow' and n=='U/waist' else att[n]['driver'])]) for n in res}
   line.update(relativeStepCm=max(changes.values()),relativeAt=max(changes,key=changes.get),collarStepCm=abs(row['hairCollarCm']-frames[-2]['hairCollarCm']))
   steps.append(line);vel=dv
  else:vel=None
  prevkey=k;prev=q
 print(v,'checked',flush=True)
assert len(steps)==4040 and len(frames)==4096
table('frames',frames);table('intervals',steps);table('connections',parts)
for v in views:
 for m,seq in fdata['out'].items():
  a=[r for r in frames if r['view']==v and r['pose'].startswith(m)]
  t=[r for r in steps if r['view']==v and r['start'].startswith(m)]
  assert len(t)+1==len(a)==len(seq)
  line=dict(view=v,motion=m,frames=len(a),intervals=len(t))
  for field in ('peakPx','peakCm','BstepCm','UstepCm','HstepCm','BsecondCm','UsecondCm','HsecondCm','relativeStepCm','collarStepCm'):
   source=a if field.startswith('peak') else t
   r=max(source,key=lambda r:r[field] or 0)
   line[field]=r[field];line[field+'At']=r.get('pose',r.get('start'));line[field+'Point']=r.get(field+'Point',r.get('relativeAt' if field=='relativeStepCm' else 'at3D' if field=='peakCm' else 'at',''))
  stats.append(line)
table('summary',stats)
for field in ['bodyErrorCm','jointGapCm','rootCm','bodyLengthCm','clothLengthCm','hairLengthCm','returnCm','bodyRigPx','clothRigPx','uniformSourceCm']:
 print(field,max(r[field] or 0 for r in frames))
for r in stats[:6]:print(r['motion'],*(str(round(r[n],4))+' '+r[n+'At']+' '+r[n+'Point'] for n in ['peakPx','HstepCm','HsecondCm','relativeStepCm']))
