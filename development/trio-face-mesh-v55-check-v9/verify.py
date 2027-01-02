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
import sys,csv,statistics as st
from pathlib import Path

for f in ['frames','intervals','iris']:
 def table(p):return list(csv.DictReader((p/(f+'.csv')).open()))
 old,new=table(base.with_name('trio-face-mesh-v55-check-v8')),table(Path('.'))
 assert len(old)==len(new)>0
 for a,b in zip(old,new):
  assert all(a[k]==b[k] for k in ['motion','end','region','n']+(['travel','viewerChange','aaTracked'] if f=='iris' else ['aa']))
 for r in ['L_IrisRim','R_IrisRim','eye','ear','face']:
  k='tracked' if f=='iris' else 'matched'
  pairs=[(float(a[k]),float(b[k])) for a,b in zip(old,new) if a['motion']=='turn' and a['region']==r]
  if pairs:print(f,r,*[round(st.mean(x),5) for x in zip(*pairs)],'worse',sum(b>a for a,b in pairs))
 assert all(a==b for a,b in zip(old,new) if a['motion']=='mouth')
 checks={'iris':[(81,'L_IrisRim'),(80,'L_IrisRim'),(33,'R_IrisRim'),(77,'L_IrisRim'),(76,'L_IrisRim'),(65,'L_IrisRim')],'intervals':[(81,'eye'),(81,'L_IrisRim'),(18,'R_IrisRim'),(32,'R_IrisRim'),(80,'L_IrisRim'),(63,'eye'),(65,'L_IrisRim')]}
 for end,region in checks.get(f,[]):
  (a,b),=[(a,b) for a,b in zip(old,new) if a['motion']=='turn' and int(a['end'])==end and a['region']==region]
  print(f,end,region,a[k],b[k])
  if end in (80,81):
   assert float(b[k])<=float(a[k])
   if end==80 and f=="intervals" and region=="L_IrisRim":
    assert a['n']==b['n']=='16' and float(b['peak'])<min(.8965,float(a['peak']))
    print("F79-80 peak",a['peak'],b['peak'],b['x'],b['y'])
  else:
   assert a==b
 assert all(a==b for a,b in zip(old,new) if a['region'] in ('R_IrisRim','ear','earCore'))
 for a,b in zip(old,new):
  if "Iris"  in a["region"] and float(a[k])<float(b[k]):print(f,a["region"],a["end"],a[k],b[k])

assert (base.with_name('trio-face-mesh-v55-check-v8')/'gap.csv').read_text()==(base/'gap.csv').read_text()
assert (base/"gap.csv").read_text()==Path("gap.csv").read_text()

assert len(list(Path('renders').glob('*.png')))==160
for z,digest in zip((1,2,4),['2d9b072e5027ff150cc3c244412129905361feecb1a701f4a2f35381b7835c75', 'c5341dfd14392224a844412243f22ae7853c9424578eb68e384ff19f45bcb3af', 'acf603f5b2f840a99fb6ffde0f381bfca57a4e7223fdf27eed3fbf555b14eb6b']):
 assert hashlib.sha256((base/'raw'/f'zoom{z}.bmp').read_bytes()).hexdigest()==digest
row=next(r for r in table(Path('.')) if r['motion']=='turn' and r['end']=='77' and r['region']=='L_IrisRim')
assert row['n']=='42' and float(row['tracked'])<0.98214
previous=base.with_name('trio-face-mesh-v55-check-v8')
changed=[p.name for p in Path('renders').glob('*.png') if p.read_bytes()!=(previous/p).read_bytes()]
print('Changed PNGs',changed)
assert set(changed)<={'turn-080.png'}
