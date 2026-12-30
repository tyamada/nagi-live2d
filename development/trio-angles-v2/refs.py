import csv,zipfile,hashlib,sys
from pathlib import Path
d=Path(sys.argv[1]);a=list(csv.DictReader(open('../INDEX.csv',encoding='utf-8-sig')))
z={}
for n in ['turn','mouth','wave','explain','shift','bow']:
 for x in a:
  k=x['path']
  if '/artwork/'+n+'-v'+('3' if n=='explain' else '1')+'/' not in k or ('/art/' not in k and not k.endswith(('views.csv','README.md'))):continue
  p=Path('refs')/n/Path(k).name;p.parent.mkdir(exist_ok=True,parents=True)
  i=int(x['part'])
  if i not in z:z[i]=zipfile.ZipFile('../nagi-%03d.zip'%i)
  b=z[i].read(x['entry']);assert hashlib.sha256(b).hexdigest()==x['sha256'];p.write_bytes(b)
 print(n,(p.parent/'views.csv').read_text(encoding='utf-8-sig')[:210])
