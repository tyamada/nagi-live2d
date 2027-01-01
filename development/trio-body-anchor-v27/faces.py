import csv,subprocess as sp
rows=list(csv.DictReader(open('poses.csv')))
v='front left45 left90 left135 back right135 right90 right45'.split()
keys=['wave-000','wave-034','explain-013','bow-040','bow-056','shift-015','turn-024','turn-048','turn-072','mouth-013','mouth-028']
args=[];filters=[]
for j,k in enumerate(v):
 r=[a for a in rows if a['view']==k and a['kind']!='idle']
 sel='+'.join('eq(n,'+str(i)+')' for i,a in enumerate(r) if a['pose'] in keys)
 data=sp.check_output(['ffmpeg','-v','error','-i',k+'.mp4','-vf',"select='"+sel+"'",'-fps_mode','passthrough','-pix_fmt','rgb24','-f','rawvideo','-'])
 assert len(data)==len(keys)*760*1016*3
 sheet=bytearray()
 for i,a in enumerate(a for a in r if a['pose'] in keys):
  assert keys[i]==a['pose']
  x=int(float(a['headX'])*760/1184)-100
  y=max(0,int(float(a['headY'])*1016/1586)-111)
  for h in range(y,y+203):
   z=((i*1016+h)*760+x)*3
   sheet.extend(data[z:z+600])
 sp.run(['ffmpeg','-y','-v','error','-f','rawvideo','-pix_fmt','rgb24','-s','200x2233','-i','-','col'+str(j)+'.png'],input=sheet,check=True)
 args+=['-i','col'+str(j)+'.png']
font="drawtext=fontfile='C\\:/Windows/Fonts/segoeui.ttf':fontcolor=white:fontsize=17:"
vf='hstack=8,pad=1740:2268:140:35:0x172d3e'
for i,s in enumerate(v):vf+=','+font+f'x={150+i*200}:y=7:text={s}'
for i,s in enumerate(keys):vf+=','+font+f'x=8:y={120+i*203}:text={s}'
sp.run(['ffmpeg','-y','-v','error',*args,'-filter_complex',vf,'faces.png'],check=True)
