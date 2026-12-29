import bpy,csv,json,math
from pathlib import Path
from mathutils import Vector
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.context.preferences.filepaths.save_version=0
scene=bpy.context.scene
scene.unit_settings.system='METRIC'
data=json.load(open('../hair-skeleton-v1/skeleton.json'))
# Positive up, front toward negative Y. Artwork scale estimated from crown and sole.
scale=1.69/(1516-84)
def world(p):return Vector((p[0],-p[2],84-p[1]))*scale
arm=bpy.data.armatures.new('Nagi Hair 19')
obj=bpy.data.objects.new('Nagi Hair 19',arm)
scene.collection.objects.link(obj)
scene.view_layers[0].objects.active=obj;obj.select_set(True)
obj.show_in_front=True;arm.display_type='OCTAHEDRAL'
groups={k:arm.collections.new(t) for k,t in zip('FSLB','Fringe Short Long Back'.split())}
bpy.ops.object.mode_set(mode='EDIT')
root=arm.edit_bones.new('Scalp');root.head=(0,0,-.025);root.tail=(0,0,0);root.use_deform=False
for key,c in data['chains'].items():
 parent=root
 for j,(u,v) in enumerate(zip(c['xyz'],c['xyz'][1:]),1):
  b=arm.edit_bones.new(f'{key}_{j:02}')
  b.head=world(u);b.tail=world(v);b.parent=parent;b.use_connect=j>1
  parent=b
bpy.ops.object.mode_set(mode='OBJECT')
for k,c in data['chains'].items():
 for j,d in enumerate(c['lengths'],1):
  b=arm.bones[f'{k}_{j:02}'];groups[k[0]].assign(b)
  b['length_px']=d
  b.color.palette='CUSTOM';b.color.custom.normal=tuple((int(c['color'][i:i+2],16)/255)**1.45 for i in (1,3,5))
  pb=obj.pose.bones[b.name];pb.lock_location=(True,)*3;pb.lock_scale=(True,)*3
from mathutils import Quaternion
poses=json.load(open('poses.json'))
bind={(r['view'],r['art']):r['bone'] for r in csv.DictReader(open('binding.csv'))}
bpy.data.texts.new('binding.csv').write(Path('binding.csv').read_text())
rank=list(csv.DictReader(open('order.csv')))
bpy.data.texts.new('edges.csv').write(Path('edges.csv').read_text())
bpy.data.texts.new('bands.csv').write(Path('bands.csv').read_text())
for r in csv.DictReader(open('sections.csv')):
 j=int(r['node'])
 if j:obj.pose.bones[bind[r['view'],r['lock']]+'_%02d'%j].bone['tailWidth_'+r['view']]=float(r['after'])
scene.frame_start=1;scene.frame_end=360
pivot=bpy.data.objects.new('Orbit',None);scene.collection.objects.link(pivot)
cam=bpy.data.cameras.new('Projection');cam.type='ORTHO';cam.ortho_scale=.95
camera=bpy.data.objects.new('Projection',cam);scene.collection.objects.link(camera)
camera.parent=pivot;camera.location=(0,-2,-.38);camera.rotation_euler=(math.pi/2,0,0);scene.camera=camera
for degree in range(361):
 pivot.rotation_euler.z=math.radians(degree)
 pivot.keyframe_insert('rotation_euler',index=2,frame=degree+1)
for i,(v,chains) in enumerate(list(poses.items())+[next(iter(poses.items()))]):
 frame=i*45+1
 obj['mirror_mix']=1.0 if i in (2,6) else 0.0
 obj.keyframe_insert('["mirror_mix"]',frame=frame)
 scene.timeline_markers.new(v,frame=frame)
 for k,xyz in chains.items():
  parent=Quaternion()
  for j,(u,w) in enumerate(zip(xyz,xyz[1:]),1):
   pb=obj.pose.bones[f'{k}_{j:02}']
   if k.startswith('B'):
    if j==1:
     pb['side_plane']=float((next(int(r['index']) for r in rank if r['view']==v and r['lock']==bind[v,k])-5.5)*20 if i in (2,6) else 0)
     pb.keyframe_insert('["side_plane"]',frame=frame,group=k)
     hexcol=data['chains'][bind[v,k]]['color']
     pb['art_rgb']=[int(hexcol[t:t+2],16)/255 for t in (1,3,5)]
     pb.keyframe_insert('["art_rgb"]',frame=frame,group=k)
    pb.bone['art_'+v]=bind[v,k]
    pb.bone['order_'+v]=int(next(r['index'] for r in rank if r['view']==v and r['lock']==bind[v,k]))
   base=pb.bone.matrix_local.to_quaternion()
   delta=(parent@base).inverted()@(world(w)-world(u))
   rot=Vector((0,1,0)).rotation_difference(delta.normalized())
   pb.rotation_mode='QUATERNION';pb.rotation_quaternion=rot
   pb.keyframe_insert('rotation_quaternion',frame=frame,group=k)
   parent=parent@base@rot@base.inverted()
# Interpolate global bone directions, then convert to local rotations.
angles=list(poses.values())
for degree in range(5,360,5):
 if degree%45==0:continue
 i=degree//45;t=(degree%45)/45
 t=t*t*(3-2*t)
 for k,chain in angles[i].items():
  u=degree%45/45
  if (k,i) in [('B2',1),('B9',6)]:
   u+=(-.62 if i==1 else .62)*u*(1-u)
  blend=u*u*(3-2*u)
  other=angles[(i+1)%8][k]
  if chain==other:continue
  parent=Quaternion()
  for j in range(1,17):
   pb=obj.pose.bones[f'{k}_{j:02}']
   base=pb.bone.matrix_local.to_quaternion()
   a=world(chain[j])-world(chain[j-1]);b=world(other[j])-world(other[j-1])
   delta=(parent@base).inverted()@a.lerp(b,blend)
   rot=Vector((0,1,0)).rotation_difference(delta.normalized())
   pb.rotation_quaternion=rot
   pb.keyframe_insert('rotation_quaternion',frame=degree+1,group=k)
   parent=parent@base@rot@base.inverted()
guides={(r['lock'],r['view'],int(r['node'])):(float(r['dx']),float(r['dy'])) for r in csv.DictReader(open('guide.csv'))}
names=sorted(set(k for k,v,j in guides))
views=list(poses)
for k in names:
 curve=bpy.data.curves.new('Guide_'+k,'CURVE');curve.dimensions='3D';curve.bevel_depth=.00075
 ob=bpy.data.objects.new(curve.name,curve);scene.collection.objects.link(ob)
 ob.show_in_front=True
 line=curve.splines.new('POLY');line.points.add(16)
 for deg in range(0,361,5):
  scene.frame_set(deg+1)
  i=deg//45%8;u=deg%45/45;u=u*u*(3-2*u)
  for j,pt in enumerate(line.points,0):
   def offset(n):
    x,y=guides.get((k,views[n%8],j),(0,0))
    return world((x*math.cos(n*math.pi/4),84+y,-x*math.sin(n*math.pi/4)))
   pos=(obj.pose.bones[f'{k}_{j:02}'].tail if j else obj.pose.bones[k+'_01'].head)+offset(i).lerp(offset(i+1),u)
   pt.co=(*pos,1);pt.keyframe_insert('co',frame=deg+1)
scene.frame_set(1)
for a in bpy.context.screen.areas:
 if a.type=='VIEW_3D':
  r=a.spaces.active.region_3d;r.view_distance=1.05;r.view_location=(0,0,-.37);r.view_rotation=(.70710678,.70710678,0,0);r.view_perspective='ORTHO'
  a.spaces.active.overlay.show_floor=False
  a.spaces.active.overlay.show_axis_x=False;a.spaces.active.overlay.show_axis_y=False
bpy.ops.wm.save_as_mainfile(filepath=str(Path("nagi-hair-v19.blend").resolve()),compress=True)
bpy.ops.wm.open_mainfile(filepath=str(Path("nagi-hair-v19.blend").resolve()))
a=bpy.data.armatures['Nagi Hair 19'];assert len(a.bones)==385
with open('length-check.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['bone','rest_mm','reloaded_mm','gap_mm','error_mm'])
 for r in csv.DictReader(open('../hair-skeleton-v1/bones.csv')):
  b=a.bones[r['bone']];assert b.parent.name==r['parent']
  err=abs(b.length-float(r['length'])*scale)*1000
  gap=0 if b.parent.name=='Scalp' else (b.head_local-b.parent.tail_local).length*1000
  assert err<.001 and gap<.001
  w.writerow([b.name,float(r['length'])*scale*1000,b.length*1000,gap,err])
print('384 verified')

obj=bpy.data.objects['Nagi Hair 19']
scene=bpy.context.scene
with open('reload.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['view','bone','lengthErrorMM','headErrorMM','tipErrorMM','gapMM'])
 for frame,(v,chains) in enumerate(poses.items(),1):
  scene.frame_set((frame-1)*45+1)
  for k,xyz in chains.items():
   for j,(u,t) in enumerate(zip(xyz,xyz[1:]),1):
    b=obj.pose.bones[f'{k}_{j:02}']
    errors=[1000*abs((b.tail-b.head).length-scale*data['chains'][k]['lengths'][j-1]),1000*(b.head-world(u)).length,1000*(b.tail-world(t)).length,1000*(b.head-b.parent.tail).length if j>1 else 0]
    w.writerow([v,b.name,*errors])
    assert max(errors)<.01,(v,b.name,errors)
print('3072 verified')
pivot=bpy.data.objects['Orbit']
previous=None
planes=[];lastZ={}
with open('turn.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow(['degree','mix','deltaMix','maxLengthErrorMM','gapMM','maxTailStepMM','maxProjectedStepPx','minVerticalStepPx'])
 for degree in range(361):
  scene.frame_set(degree+1)
  assert abs(pivot.rotation_euler.z-math.radians(degree))<1e-5
  mix=obj['mirror_mix']
  assert 0<=mix<=1
  pts={};err=gap=step=pix=0;dy=999
  for b in obj.pose.bones:
   if b.name=='Scalp':continue
   k,j=b.name.split('_')
   err=max(err,abs((b.tail-b.head).length-scale*data['chains'][k]['lengths'][int(j)-1])*1000)
   if int(j)>1:gap=max(gap,(b.head-b.parent.tail).length*1000)
   dy=min(dy,(b.head.z-b.tail.z)/scale)
   q=pivot.matrix_world.inverted()@b.tail
   if k.startswith('B'):
    physical=-q.y/scale
    draw=physical*(1-mix)+obj.pose.bones[k+'_01']['side_plane']
    if degree in (90,270):
     name='left90' if degree==90 else 'right90'
     assert abs(draw-(b.bone['order_'+name]-5.5)*20)<.001
    planes.append([degree,b.name,round(physical,5),round(draw,5),round(abs(draw-lastZ.get(b.name,draw)),5)])
    lastZ[b.name]=draw
   pts[b.name]=(b.tail.copy(),Vector((q.x,q.z))/scale)
   if previous:
    a,c=previous[b.name]
    step=max(step,(b.tail-a).length*1000);pix=max(pix,(pts[b.name][1]-c).length)
  w.writerow([degree,mix,abs(mix-last) if previous else 0,err,gap,step,pix,dy])
  assert err<.001 and gap<.001
  if not degree:first=pts
  previous=pts;last=mix
 assert max((first[k][0]-pts[k][0]).length for k in pts)<1e-6
print('360 steps verified')
with open('display.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow(['degree','bone','physicalZ','displayZ','step']);w.writerows(planes)
print('display',max(x[-1] for x in planes))
last={};start={}
with open('guide-turn.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['degree','lock','maxStepPx','minDownPx','anchorErrorPx'])
 for deg in range(361):
  scene.frame_set(deg+1)
  for k in names:
   points=[pivot.matrix_world.inverted()@Vector(p.co[:3])/scale for p in bpy.data.objects['Guide_'+k].data.splines[0].points]
   step=max(math.hypot(a.x-b.x,a.z-b.z) for a,b in zip(points,last.get(k,points)))
   down=min(a.z-b.z for a,b in zip(points,points[1:]))
   err=''
   if deg%45==0:
    v=views[deg//45%8];err=0
    for j,p in enumerate(points,0):
     q=pivot.matrix_world.inverted()@(obj.pose.bones[f'{k}_{j:02}'].tail if j else obj.pose.bones[k+'_01'].head)/scale
     dx,dy=guides.get((k,v,j),(0,0))
     err=max(err,math.hypot(p.x-q.x-dx,q.z-p.z-dy))
    assert err<.002
   if not deg:start[k]=points
   if deg==360:assert max((a-b).length for a,b in zip(points,start[k]))<.002
   assert down>0
   last[k]=points;w.writerow([deg,k,step,down,err])