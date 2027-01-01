from pathlib import Path
import csv,subprocess as sp
def read(p):return list(csv.DictReader(open(p)))
def write(p,z):
 with open(p,'w',newline='') as f:
  w=csv.DictWriter(f,z[0]);w.writeheader();w.writerows(z)
d=[]
for p in sorted(Path().glob('*-height.csv')):
 a=read(p);assert len(a)==511
 for r in a:
  for k in ('neck','band','hem'):r[k+'Offset']=round(float(r[k])-float(r[k+'Raw']),3)
  r['skirtSpan']=round(float(r['hem'])-float(r['band']),3)
  r['skirtSpanRaw']=round(float(r['hemRaw'])-float(r['bandRaw']),3)
  r['shirtSpan']=round(float(r['band'])-float(r['neck']),3)
  assert abs(float(r['torso3D'])-370.381402)<.00001
 d+=a
assert len(d)==3577
write('projection.csv',d)
z=read('../../Trio16/bindings.csv')
for r,x in zip(z,read('front-visible.csv'),strict=True):
 assert r['pose']==x['pose'];r.update(x)
write('front.csv',z)
for m in ['wave','explain','bow','shift','turn','mouth']:
 a=[r for r in d if r['view']=='left45' and r['pose'].startswith(m)]
 print(m,[(k,min(float(r[k]) for r in a),max(float(r[k]) for r in a)) for k in ['neckOffset','bandOffset','hemOffset','skirtSpan']])
 h=[r for r in z if r['pose'].startswith(m)]
 print('front',max(abs(float(r['beltDy'])) for r in h))
def run(a):sp.run(['ffmpeg','-y','-v','error',*a],check=True)
font="drawtext=fontfile='C\\:/Windows/Fonts/segoeui.ttf':fontcolor=white:fontsize=16:"
for k,(frames,labels) in enumerate([([0,9,18,399,476],['wave F0','wave F9','wave F18','turn F48','mouth F28']),([167,195,207,223,247],['bow F0','bow F28','bow F40','bow F56','bow F80'])]):
 args=[];f=[]
 for i,v in enumerate(['front','left45','right90']):
  args+=['-i','../'+v+'.mp4']
  sel='+'.join('eq(n,'+str(j)+')' for j in frames)
  fl=f"[{i}]select='{sel}',crop=480:640:{210 if i==2 else 140}:0,scale=288:384,tile=5x1,pad=1440:412:0:28:0x1c3040"
  for j,t in enumerate(labels):fl+=','+font+f'x={288*j+8}:y=5:text={v}   {t}'
  for y in ([397,573] if i==0 else [433,595]):fl+=f',drawbox=x=0:y={round(y*.6)+28}:w=iw:h=1:color=red@0.7:t=fill'
  f.append(fl+f'[v{i}]')
 run(args+['-filter_complex',';'.join(f)+';[v0][v1][v2]vstack=3','-frames:v','1',['lift.png','bow.png'][k]])
