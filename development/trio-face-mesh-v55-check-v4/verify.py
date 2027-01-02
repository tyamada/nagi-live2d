from pathlib import Path
import hashlib,csv,statistics as s
def read(f):
 with open(f+'.csv',encoding='utf8') as fp:return list(csv.DictReader(fp))
for m,n in [('turn',97),('mouth',63)]:
 a=read(m)
 assert [int(t['frame']) for t in a]==list(range(n))
 assert min(int(t['identicalSamples']) for t in a)>=2
 for i,t in enumerate(a):
  data=Path('raw',m+str(i)+'.bmp').read_bytes()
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
