from pathlib import Path
import hashlib,csv,statistics as s
def read(f):
 with open(f+'.csv',encoding='utf8') as fp:return list(csv.DictReader(fp))
base=Path('../trio-face-mesh-v55-check-v4')
if not base.exists():
 import sys
 base=Path(sys.argv[1])
for m,n in [('turn',97),('mouth',63)]:
 a=read(str(base/m))
 assert [int(t['frame']) for t in a]==list(range(n))
 assert min(int(t['identicalSamples']) for t in a)>=2
 for i,t in enumerate(a):
  data=(base/'raw'/(m+str(i)+'.bmp')).read_bytes()
  assert len(data)==750054 and data[28:34]==bytes([24,0,0,0,0,0]) and hashlib.sha256(data).hexdigest()==t['sha256']
 for f,start in [('frames',0),('intervals',1)]:
  rows=read(f)
  for key in ('face','eye','ear','earCore','still','brow','altSkin'):
   g=[t for t in rows if t['motion']==m and t['region']==key]
   if key in ('face','eye','ear','still'):assert [int(t['end']) for t in g]==list(range(start,n))
   if not g:continue
   print(m,f,key,len(g),*[round(s.mean(float(t[k]) for t in g),5) for k in ('aa','matched')],max(float(t.get('viewerChange',0)) for t in g))
g=read('gap')
assert len(g)==294
for z in range(3):
 a=[r for r in g if int(r['zoom'])==z]
 assert len({(t['x'],t['y']) for t in a})==98
 for key in ('art','viewer','custom','aa'):
  found={(int(t['x']),int(t['y'])) for t in a if t[key]=='true'}
  print(z,key,len(found))
  assert found=={(254,346),(253,352)}|{(x,351) for x in range(249,255)}

old=base.with_name('trio-face-mesh-v55-check-v68')
for f in ('frames','intervals'):
 a,b,c=read(str(old/f)),read('base-'+f),read(f)
 assert len(a)==len(b)==len(c)
 for r,t,u in zip(a,b,c):
  assert all(r[k]==t[k] for k in ('motion','end','region','n','matched','peak','x','y'))
  assert all(r[k]==u[k] for k in ('motion','end','region','n'))
  assert float(u['peak'])<=float(t['peak'])
  assert float(u['matched'])<=float(t['matched'])
  assert 0<=int(u['over10'])<=int(u['n'])
  if f=='intervals':assert r['viewerChange']==u['viewerChange']
 for m in ('turn','mouth'):
  for region in ('face','eye','ear','L_IrisRim','R_IrisRim'):
   def metrics(rows):
    g=[r for r in rows if r['motion']==m and r['region']==region]
    return round(s.mean(float(r['matched']) for r in g),5),max((float(r['peak']),r['end']) for r in g),sum(int(r['over10']) for r in g)
   print(m,f,region,metrics(b),metrics(c))
 for pose,region,k in ([(83,'face','peak'),(83,'ear','peak'),(75,'eye','peak')] if f=='frames' else [(75,'face','peak'),(34,'ear','peak'),(22,'eye','peak')]):
  t,u=next((t,u) for t,u in zip(b,c) if t['motion']=='turn' and t['end']==str(pose) and t['region']==region)
  assert float(u[k])<float(t[k])
  print('focus',pose,t[k],u[k])
a,c=read(str(old/'iris')),read('iris')
assert len(a)==len(c)
for r,u in zip(a,c):
 assert all(r[k]==u[k] for k in ('motion','end','region','n','travel','viewerChange'))
 assert float(u['tracked'])<=float(r['tracked'])
print("iris tracked differences" ,sum(r['tracked']!=u['tracked'] for r,u in zip(a,c)))
assert len(list(Path('renders').glob('*.png')))==160
for z,digest in zip((1,2,4),['2d9b072e5027ff150cc3c244412129905361feecb1a701f4a2f35381b7835c75', 'c5341dfd14392224a844412243f22ae7853c9424578eb68e384ff19f45bcb3af', 'acf603f5b2f840a99fb6ffde0f381bfca57a4e7223fdf27eed3fbf555b14eb6b']):
 assert hashlib.sha256((base/'raw'/f'zoom{z}.bmp').read_bytes()).hexdigest()==digest

def identical(p):
 return p.read_bytes()==(old/p).read_bytes()
for m,n in [('turn',97),('mouth',63)]:
 changed=[i for i in range(n) if not identical(Path('renders')/f'{m}-{i:03}.png')]
 print(m,'changed PNGs',changed)
 if m=='mouth': assert not changed

registration=read(str(old/'gap'))
assert len(g)==len(registration)
for r,t in zip(g,registration):
 assert all(r[k]==t[k] for k in ('zoom','k','u','v','x','y','art','viewer','viewerY','custom'))
print('F72 registration and skin mask match v68')
