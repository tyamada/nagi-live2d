import csv,sys,zipfile,base64,re,hashlib
from pathlib import Path
d=Path(sys.argv[1])
idx={r['sha256']:r for r in csv.DictReader(open('../INDEX.csv',encoding='utf-8-sig'))}
z={};dest=Path('art');dest.mkdir(exist_ok=True)
for m in 'wave explain shift turn mouth bow'.split():
 for r in csv.DictReader(open('refs/'+m+'/views.csv',encoding='utf-8-sig')):
  a=int(r['angle']);f=int(r.get('frame',r.get('motionFrame')))
  if not a or not r['hash']:continue
  v=('left' if a<0 else 'right')+str(abs(a))
  p=dest/f'{v}-{m}-{f:03}.png'
  if p.exists():continue
  x=idx.get(r['hash'])
  if not x:print('missing',r['path']);continue
  i=int(x['part'])
  if i not in z:z[i]=zipfile.ZipFile('../nagi-%03d.zip'%i)
  b=z[i].read(x['entry']);assert hashlib.sha256(b).hexdigest()==r['hash'];p.write_bytes(b)
for p in (d/'hair-bow-imagegen-v16/aligned').glob('F*.svg'):
 f,v=p.stem[1:].split('-')
 if v=='front':continue
 a=p.read_text();(dest/f'{v}-bow-{int(f):03}.png').write_bytes(base64.b64decode(a.split('base64,')[1].split('"')[0]))
print(len(list(dest.glob('*.png'))))
