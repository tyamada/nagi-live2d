import bpy,csv,math,os
from mathutils import Vector
def read(s):return list(csv.DictReader(open(s+'.csv')))
def vec(p):return Vector((p[0],-p[2],p[1]))/100
def pos(r):return vec([float(r[k]) for k in ['x','y','z']])
bpy.ops.wm.read_factory_settings(use_empty=True)
scene=bpy.context.scene
scene.render.fps=30
scene.frame_start=-8;scene.frame_end=96
def add(n,d):
 o=bpy.data.objects.new(n,d);scene.collection.objects.link(o);return o
anchor=add('HeadAnchor',None);anchor.empty_display_size=.12
rig=add('Nagi_Temple_v14',bpy.data.armatures.new('T1_T2'))
rig.parent=anchor;rig.show_in_front=True;rig.data.display_type='OCTAHEDRAL'
rig['unit']='100 reference pixels per Blender unit. No metric calibration.'
bpy.context.view_layer.objects.active=rig;rig.select_set(True)
bpy.ops.object.mode_set(mode='EDIT')
chains={}
for h in ['T1','T2']:
 rows=[r for r in read('nodes') if r['strand']==h]
 points=[pos(r) for r in rows];chains[h]=rows
 for j in range(16):
  b=rig.data.edit_bones.new(h+'_%02d'%(j+1));b.head=points[j];b.tail=points[j+1]
  if j:b.parent=prev;b.use_connect=True
  prev=b
bpy.ops.object.mode_set(mode='OBJECT')
for h,rows in chains.items():
 mesh=bpy.data.meshes.new(h+'_width')
 verts=[]
 for r in rows:
  half=vec([float(r['width'+k]) for k in 'XYZ'])*float(r['width'])/2
  verts.extend([pos(r)-half,pos(r)+half])
 mesh.from_pydata(verts,[],[(i,i+1,i+3,i+2) for i in range(0,32,2)]);mesh.update()
 obj=add(h+'_guide',mesh);obj.parent=rig
 mat=bpy.data.materials.new(h);mat.diffuse_color=(.02,.65,.62,1) if h=='T1' else (.4,.09,.85,1)
 obj.color=mat.diffuse_color;mesh.materials.append(mat)
 for i in range(16):
  g=obj.vertex_groups.new(name=h+'_%02d'%(i+1))
  for j in (i,i+1):g.add([2*j,2*j+1],1 if j in [0,16] else .5,'REPLACE')
 obj.modifiers.new('Armature','ARMATURE').object=rig

from mathutils import Quaternion
keys=read('keys')
for h in chains:
 obj=bpy.data.objects[h+'_guide']
 obj.shape_key_add(name='Basis')
 for name in ['guard','profile','oblique','frontL','frontR','left','back','right','crossing']+(['approach','turnIn','turnOut','release84','peakRoot','recover','sweep','far16','far31'] if h=='T2' else ['near60','clearance','rim','arc','entry','returning','outgoing','incoming','exitView'])+sorted({k['key'] for k in keys if k['strand']==h and k['key'].startswith('ease')}):
  block=obj.shape_key_add(name=name)
  for k in keys:
   if k['strand']==h and k['key']==name:block.data[int(k['index'])].co=pos(k)
patch=read('profile')
for h,frame in [('T1',-2),('T2',-6)]:
 mesh=bpy.data.meshes.new(h+'_behindEar')
 points=[pos(p) for p in patch if p['strand']==h]
 mesh.from_pydata(points,[],[(i,i+1,i+3,i+2) for i in range(0,len(points)-2,2)])
 mesh.update()
 obj=add(mesh.name,mesh);obj.parent=rig
 mesh.materials.append(bpy.data.materials[h])
 for f in (frame-1,frame,frame+1):
  obj.scale=(float(f==frame),)*3
  obj.keyframe_insert('scale',frame=f)
pivot=-float(read('anchor')[0]['pivotZ'])/100
joint=rig.pose.bones['T1_09']
base=joint.bone.matrix_local.to_quaternion()
motion=read('motion')
for f in range(-8,97):
 yaw=[0,-45,-90,-135,180,135,90,45][f+8] if f<0 else float(motion[f]['degrees'])
 anchor.location.y=pivot if f>=0 else 0
 rig.location.y=-anchor.location.y
 for obj in [rig,anchor]:obj.keyframe_insert('location',index=1,frame=f)
 anchor.rotation_euler.z=math.radians(yaw)
 anchor.keyframe_insert('rotation_euler',index=2,frame=f)
 angle=float(motion[f]['bend']) if f>=0 else 0
 joint.rotation_quaternion=base.inverted()@Quaternion((0,-1,0),math.radians(angle))@base
 joint.keyframe_insert('rotation_quaternion',frame=f)
 for h in chains:
  obj=bpy.data.objects[h+'_guide']
  for block in list(obj.data.shape_keys.key_blocks)[1:]:
   block.value=float(motion[f][block.name]) if block.name in ('approach','turnIn','turnOut','near60','release84','peakRoot','recover','crossing','sweep','clearance','rim','arc','entry','returning','outgoing','incoming','exitView','far16','far31') and f>=0 else int(block.name=={-7:'frontL',-1:'frontR',-5:'left',-4:'back',-3:'right'}.get(f))
   if block.name=='guard':
    block.value=float(motion[f]['guard'+h[-1]]) if f>=0 else int(f==-8)
   if block.name=='profile':block.value=int(f==(-2 if h=='T1' else -6))
   if block.name=='oblique':block.value=int(f==(-1 if h=='T1' else -7))
   if block.name.startswith('ease'):block.value=int((0 if f==-8 else f)==int(block.name[4:]))
   block.keyframe_insert('value',frame=f)
 if f<0 or f in [0,12,23,24,36,48,60,72,84,96]:scene.timeline_markers.new('View '+str(yaw) if f<0 else 'F'+str(f),frame=f)
for act in bpy.data.actions:
 for layer in act.layers:
  for strip in layer.strips:
   for bag in strip.channelbags:
    for curve in bag.fcurves:
     for key in curve.keyframe_points:key.interpolation='CONSTANT' if key.co.x<0 else 'LINEAR'
# Root-only correction curves. The other shape keys and yaw remain linear.
# Compute one-sided derivatives in rotating head coordinates.
data=read('vertices')
root=bpy.data.objects['T2_guide']
def world(f,j):return pos(data[(97+f)*34+j])
def yaw(f):return math.radians(float(motion[f]['degrees']))
def local(f,p):return Quaternion((0,0,1),-yaw(f))@(p-Vector((0,pivot,0)))
def tangent(f,j,d):
 p=world(f,j)
 r=local(f,p)
 w=(yaw(f+d)-yaw(f))/d
 return (local(f+d,world(f+d,j))-r)/d+Vector((-r.y,r.x,0))*w
for j in range(2):
 for k in range(3):
  block=root.shape_key_add(name='Turn_%d_%d'%(j,k),from_mix=False)
  block.data[j].co[k]+=.1
  block.slider_min=-1
  for f in range(18,31):
   block.value=0
   block.keyframe_insert('value',frame=f)
  action=root.data.shape_keys.animation_data.action
  curve=next(c for layer in action.layers for strip in layer.strips for bag in strip.channelbags for c in bag.fcurves if c.data_path==block.path_from_id('value'))
  for key in curve.keyframe_points:
   f=int(key.co.x)
   key.interpolation='BEZIER'
   key.handle_left_type=key.handle_right_type='FREE'
   if f in (18,30):
    vel=tangent(f,j,-1 if f==18 else 1)
   else:
    a=world(f,j)-world(f-1,j);b=world(f+1,j)-world(f,j)
    v=Vector([2*x*y/(x+y) if x*y>0 else 0 for x,y in zip(a,b)])
    if f==23:v.x=-.0249;v.z=.015
    if f in (24,25):v.x=v.z=0
    vel=Quaternion((0,0,1),-yaw(f))@v
   for d in [-1,1]:
    handle=(f+d/3,d*(vel-tangent(f,j,d))[k]/.3)
    if d<0:key.handle_left=handle
    else:key.handle_right=handle
  curve.update()
scene.frame_set(0)
for area in bpy.context.screen.areas:
 if area.type=='VIEW_3D':
  v=area.spaces.active;v.shading.color_type='MATERIAL';rv=v.region_3d;rv.view_distance=5;rv.view_location=(0,0,-1.6);rv.view_rotation=(.70710678,.70710678,0,0);rv.view_perspective='ORTHO'
bpy.context.preferences.filepaths.save_version=0
path=os.path.abspath('nagi-temple-v14.blend')
bpy.ops.wm.save_as_mainfile(filepath=path)
bpy.ops.wm.open_mainfile(filepath=path)
rig=bpy.data.objects['Nagi_Temple_v14'];assert len(rig.pose.bones)==32
data=read('poses');lens=read('bones')

vertices=read('vertices');bands=read('bands');proj=read('projection')
ids={f:i for i,f in enumerate(list(range(-8,0))+[12,23,24,36,48,60,72,84])}
with open('verified.csv','w',newline='') as log:
 w=csv.writer(log);w.writerow(['frame','maxPointError','maxLengthError','maxJoinGap','maxGuideProjectionError','motionGuide3D'])
 for f in range(-8,97):
  bpy.context.scene.frame_set(f);dg=bpy.context.evaluated_depsgraph_get();r=rig.evaluated_get(dg)
  errors=[0.,0.,0.,0. if f in ids else -1.,0. if f>=0 else -1.]
  for k,h in enumerate(['T1','T2']):
   tail=bpy.data.objects[h+'_behindEar'].evaluated_get(dg)
   active=f==(-2 if h=='T1' else -6)
   assert tail.scale.x==int(active)
   if active:
    for p,v in zip([p for p in patch if p['strand']==h],tail.data.vertices,strict=True):
     pt=tail.matrix_world@v.co
     errors[3]=max(errors[3],math.hypot((183 if h=='T1' else 246)+100*pt.x-float(p['screenX']),38-100*pt.z-float(p['screenY'])))
   if f>=0:pts=[pos(data[(k*97+f)*17+j]) for j in range(17)]
   else:
    cx={2:246,6:183}.get(ids[f],221)
    pts=[vec([float(t['x'])-cx,38-float(t['y']),float(t['depth'])]) for t in proj if t['strand']==h and int(t['id'])==ids[f]]
   obj=bpy.data.objects[h+'_guide'].evaluated_get(dg);vs=obj.data.vertices
   if f>=0:
    for j,v in enumerate(vs):
     errors[4]=max(errors[4],100*(obj.matrix_world@v.co-pos(vertices[(k*97+f)*34+j])).length)
   if f in ids:
    cx={2:246,6:183}.get(ids[f],221)
    for j in range(17):
     line=bands[(ids[f]*2+k)*17+j]
     for n in range(2):
      pt=obj.matrix_world@vs[j*2+n].co
      errors[3]=max(errors[3],math.hypot(cx+100*pt.x-float(line['x'+str(n+1)]),38-100*pt.z-float(line['y'+str(n+1)])))
   for j in range(16):
    b=r.pose.bones[h+'_%02d'%(j+1)];p=r.matrix_world@b.head;q=r.matrix_world@b.tail
    errors[0]=max(errors[0],100*(p-pts[j]).length,100*(q-pts[j+1]).length)
    errors[1]=max(errors[1],abs(100*(q-p).length-float(lens[k*16+j]['restLength'])))
    if j:errors[2]=max(errors[2],100*(p-last).length)
    last=q
  assert max(errors)<.002,errors
  w.writerow([f,*errors])
print('8 views + 97 frames verified')

scene=bpy.context.scene
samples=[]
for n in range(18*16,30*16+1):
 f,t=divmod(n,16)
 scene.frame_set(f,subframe=t/16)
 dg=bpy.context.evaluated_depsgraph_get()
 obj=bpy.data.objects['T2_guide'].evaluated_get(dg)
 a,b=[obj.matrix_world@obj.data.vertices[j].co for j in (0,1)]
 mid=(a+b)*.5
 samples.append((n/16,221+100*mid.x,38-100*mid.z,-100*mid.y,100*(b.x-a.x)))
with open('subframes.csv','w',newline='') as fp:
 w=csv.writer(fp);w.writerow(['frame','screenX','screenY','depth','width','step2D','second2D'])
 for i,row in enumerate(samples):
  p=row[1:3]
  step=math.dist(p,samples[i-1][1:3]) if i else None
  acc=math.hypot(*(x-2*y+z for x,y,z in zip(samples[i-1][1:3],p,samples[i+1][1:3]))) if 0<i<len(samples)-1 else None
  w.writerow([*row,step,acc])
  if i:
   for k in [1,2]:
    assert (row[k]-samples[i-1][k])*(1 if row[0]>24 else -1)>-.00012,row
  assert row[4]>.9
