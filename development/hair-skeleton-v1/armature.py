import bpy,csv,json,math
from pathlib import Path
from mathutils import Vector
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.context.preferences.filepaths.save_version=0
scene=bpy.context.scene
scene.unit_settings.system='METRIC'
data=json.load(open('skeleton.json'))
# Positive up, front toward negative Y. Artwork scale estimated from crown and sole.
scale=1.69/(1516-84)
def world(p):return Vector((p[0],-p[2],84-p[1]))*scale
arm=bpy.data.armatures.new('Nagi Hair 01')
obj=bpy.data.objects.new('Nagi Hair 01',arm)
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
for a in bpy.context.screen.areas:
 if a.type=='VIEW_3D':
  r=a.spaces.active.region_3d;r.view_distance=1.05;r.view_location=(0,0,-.37);r.view_rotation=(.70710678,.70710678,0,0);r.view_perspective='ORTHO'
  a.spaces.active.overlay.show_floor=False
  a.spaces.active.overlay.show_axis_x=False;a.spaces.active.overlay.show_axis_y=False
bpy.ops.wm.save_as_mainfile(filepath=str(Path("nagi-hair-v1.blend").resolve()),compress=True)
bpy.ops.wm.open_mainfile(filepath=str(Path("nagi-hair-v1.blend").resolve()))
a=bpy.data.armatures['Nagi Hair 01'];assert len(a.bones)==385
with open('length-check.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['bone','rest_mm','reloaded_mm','gap_mm','error_mm'])
 for r in csv.DictReader(open('bones.csv')):
  b=a.bones[r['bone']];assert b.parent.name==r['parent']
  err=abs(b.length-float(r['length'])*scale)*1000
  gap=0 if b.parent.name=='Scalp' else (b.head_local-b.parent.tail_local).length*1000
  assert err<.001 and gap<.001
  w.writerow([b.name,float(r['length'])*scale*1000,b.length*1000,gap,err])
print('384 verified')
