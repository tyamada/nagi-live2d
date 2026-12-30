from pathlib import Path
import csv,gzip,hashlib,math,json,sys
d=Path(sys.argv[1])/'hair-motion-v14'
def read(p):return list(csv.DictReader(open(p)))
assert read('spaces.csv')==read(d/'spaces.csv')
assert read('shape.csv')==read(d/'shape.csv')
for f in ['body.csv','verify.csv']:
 data=read(f)
 assert len(data)==12880 and len({(r['view'],r['bone'],r['frame'],r['next']) for r in data})==12880
 assert sum(r['frame']==r['next'] for r in data)==6480
 assert min(float(r[k]) for r in data for k in (['torsoLowerCm'] if f=='body.csv' else list(r)[4:12]))>0
rows=read('outline.csv')
print('worse',*[sum(float(r['old'+c])<float(r['new'+c]) for r in rows) for c in ('EdgePx','CenterPx','WidthPx')])
print('worst',max(rows,key=lambda r:float(r['newEdgePx'])))
with open('manifest.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator=chr(10));w.writerow(['path','sha256'])
 for folder in ['art','bones']:
  files=sorted(Path(folder).glob('*.png'));assert len(files)==40
  for p in files:w.writerow([p.as_posix(),hashlib.sha256(p.read_bytes()).hexdigest()])
D={}
for r in read('curve.csv'):
 key=r['view']+'-'+r['bone']
 D.setdefault(key,[[] for _ in range(18)])[int(r['station'])].append([round(float(r[a]),4) for a in ['v14cm','v15cm']])
print('curved',sum(any(max(t[1] for t in l)-min(t[1] for t in l)>.01 for l in data[1:7]) for data in D.values()))
C={r['view']+'-'+r['art']+'-'+r['pose']:[round(float(r[c]),2) for c in list(r)[4:10]] for r in rows}
binding={r['view']+'-'+r['bone']:r['art'] for r in read(d.parent/'hair-skeleton-v24/binding.csv')}
Path('index.html').write_text(Path('viewer.html').read_text(encoding='utf-8-sig').replace('DATA_HERE',json.dumps([D,C,binding],separators=(',',':'))),encoding='utf8')
