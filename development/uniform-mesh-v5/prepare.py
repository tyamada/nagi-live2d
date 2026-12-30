import sys,json,struct,csv
from pathlib import Path
dev=Path(sys.argv[1])
p=dev/'uniform-parts-v1'
g=dev/'uniform-rig-v1'
f=(p/'NagiUniformParts-v1.psd').open('rb')
def read(fmt):
 t=struct.Struct('>'+fmt)
 return t.unpack(f.read(t.size))
assert read('4sH6xHIIHH')==(b'8BPS',1,4,1586,992,8,3)
assert read('II')==(0,0)
assert read('IIh')[2]==-64
rows=list(csv.DictReader((p/'layers.csv').open()))
for r in rows:
 y,x,b,a,n=read('iiiiH')
 assert n==4 and [x,y,a-x,b-y]==[int(r[k]) for k in ('left','top','width','height')]
 for c in [0,1,2,-1]:assert read('hI')==(c,2+(a-x)*(b-y))
 assert read('8sI')==(b'8BIMnorm',0xff000800)
 size=read('I')[0]
 extra=f.read(size)
 assert extra[9:9+extra[8]].decode()==r['name']
with open('pixels.bin','wb') as out:
 for r in rows:
  count=int(r['width'])*int(r['height'])
  for _ in range(4):
   assert read('H')==(0,)
   out.write(f.read(count))
params=json.loads((g/'rig.json').read_text())['parameters']
with open('poses.txt','w') as out:
 print(*['ParamU_'+k for k in params],file=out)
 for m in ['wave','explain','bow','shift','turn','mouth']:
  motion=json.loads((g/'motions'/(m+'.motion3.json')).read_text())
  n=round(motion['Meta']['Duration']*30)+1
  tracks={c['Id'][7:]:c['Segments'][1::3] for c in motion['Curves']}
  for i in range(n):print(m+'-%03d'%i,*(tracks[k][i] if k in tracks else 0 for k in params),file=out)
