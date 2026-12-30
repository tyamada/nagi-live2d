import sys, csv, re,struct,hashlib
from pathlib import Path
d=Path(sys.argv[1])
import zipfile
idx={r['path'][12:]:r for r in csv.DictReader(open('../INDEX.csv',encoding='utf-8-sig')) if r['path'].startswith('development/')}
refs={};zips={};root=Path('refs');root.mkdir(exist_ok=True)

with open('map.csv','w',newline='') as out:
 w=csv.writer(out);w.writerow(['motion','localFrame','sourceFrame','lag','image'])
 for name,n in zip('wave explain bow shift turn mouth'.split(),[82,85,81,103,97,63]):
  if name=='explain':
   p=d/'nagi-fullbody-new-art-v3-explain-midpoints-v1'
   files=[(int(l.split('|')[3])-6,p/m) for l in (p/'README.md').read_text().splitlines() if re.match(r'^\| \d',l) for m in re.findall(r'\]\(([^)]+\.png)\)',l)]
  else:
   p=d/'fullbody-rebuild-v1/artwork'/(name+'-v1')
   files=[(int(a['frame']),p/a['path']) for a in csv.DictReader(open(p/'front.csv'))]
  print(name,len(files),len(set(i for i,f in files)),len(set(f for i,f in files)))
  for i,f in files:
   key=f.resolve().relative_to(d).as_posix()
   if not f.exists():
    j=idx[key];part=int(j['part'])
    if part not in zips:zips[part]=zipfile.ZipFile('../nagi-%03d.zip'%part)
    data=zips[part].read(j['entry'])
   else:data=f.read_bytes()
   if key in idx:assert hashlib.sha256(data).hexdigest()==idx[key]['sha256']
   f=root/key;f.parent.mkdir(exist_ok=True,parents=True);f.write_bytes(data)
   refs[f.resolve()]=struct.unpack('>IIBB',f.read_bytes()[16:26])
  for i in range(n):
   t,q=min(files,key=lambda a:(abs(i-a[0]),'intermediate' in str(a[1]),'tracking' in str(a[1])))
   w.writerow([name,i,t,i-t,q.resolve().relative_to(d).as_posix()])
from collections import Counter
print(Counter(refs.values()))
