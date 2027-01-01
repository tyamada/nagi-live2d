import bpy,csv,math,os
from mathutils import Vector
def read(s):return list(csv.DictReader(open(s+'.csv')))
def vec(p):return Vector((p[0],-p[2],p[1]))/100
def pos(r):return vec([float(r[k]) for k in ['x','y','z']])
bpy.ops.wm.read_factory_settings(use_empty=True)
scene=bpy.context.scene
scene.render.fps=30
scene.frame_start=0;scene.frame_end=96
def add(n,d):
 o=bpy.data.objects.new(n,d);scene.collection.objects.link(o);return o
anchor=add('HeadAnchor',None);anchor.empty_display_size=.12
rig=add('Nagi_Temple_v1',bpy.data.armatures.new('T1_T2'))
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
pivot=-float(read('anchor')[0]['pivotZ'])/100
anchor.location.y=pivot;rig.location.y=-pivot
for r in read('motion'):
 anchor.rotation_euler.z=math.radians(float(r['degrees']))
 anchor.keyframe_insert('rotation_euler',index=2,frame=int(r['frame']))
scene.frame_set(0)
for area in bpy.context.screen.areas:
 if area.type=='VIEW_3D':
  v=area.spaces.active;v.shading.color_type='MATERIAL';rv=v.region_3d;rv.view_distance=5;rv.view_location=(0,0,-1.6);rv.view_rotation=(.70710678,.70710678,0,0);rv.view_perspective='ORTHO'
bpy.context.preferences.filepaths.save_version=0
path=os.path.abspath('nagi-temple-v1.blend')
bpy.ops.wm.save_as_mainfile(filepath=path)
bpy.ops.wm.open_mainfile(filepath=path)
rig=bpy.data.objects['Nagi_Temple_v1'];assert len(rig.pose.bones)==32
data=read('poses');lens=read('bones')
with open('verified.csv','w',newline='') as log:
 w=csv.writer(log);w.writerow(['frame','maxPointError','maxLengthError','maxJoinGap','maxGuideError'])
 for f in range(97):
  bpy.context.scene.frame_set(f);dg=bpy.context.evaluated_depsgraph_get();r=rig.evaluated_get(dg)
  errors=[0.]*4
  for k,h in enumerate(['T1','T2']):
   pts=[pos(data[(k*97+f)*17+j]) for j in range(17)]
   obj=bpy.data.objects[h+'_guide'].evaluated_get(dg);vs=obj.data.vertices
   for j in range(17):
    center=obj.matrix_world@((vs[j*2].co+vs[j*2+1].co)*.5)
    errors[3]=max(errors[3],100*(center-pts[j]).length)
   for j in range(16):
    b=r.pose.bones[h+'_%02d'%(j+1)];p=r.matrix_world@b.head;q=r.matrix_world@b.tail
    errors[0]=max(errors[0],100*(p-pts[j]).length,100*(q-pts[j+1]).length)
    errors[1]=max(errors[1],abs(100*(q-p).length-float(lens[k*16+j]['restLength'])))
    if j:errors[2]=max(errors[2],100*(p-last).length)
    last=q
  assert max(errors)<.002,errors
  w.writerow([f,*errors])
print('97 frames verified')
