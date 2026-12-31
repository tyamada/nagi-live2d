import csv,collections,statistics as st,sys,json,hashlib
from pathlib import Path
d=Path(sys.argv[1])
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
f=read('frames.csv');t=read('transitions.csv');assert len(f)==20440 and len(t)==20200 and len(read('decoded.csv'))==511
assert sum(r['offset']=='0' for r in f)==3840
print('offset',max(abs(int(r['offset'])) for r in f))
for v in 'front left45 left90 left135 back right135 right90 right45'.split():
 print(v,*[a['meanIoU'] or '-' for a in read('summary.csv') if a['motion']=='all' and a['view']==v])
with open('drivers.csv','w',newline='') as g:
 w=csv.writer(g);w.writerow(['motion','uniformFrames','distinctImages','tracks','parameters'])
 for m in 'wave explain bow shift turn mouth'.split():
  ids=[a['rgbaHash'] for a in read('../review.csv') if a['id'].startswith(m)]
  params=[a['Id'] for a in json.loads((d/'uniform-rig-v1/motions'/(m+'.motion3.json')).read_text())['Curves']]
  w.writerow([m,len(ids),len(set(ids)),len(params),' '.join(params)])
for r in read(d/'uniform-imagegen-v11/manifest.csv'):
 assert hashlib.sha256((d/'uniform-imagegen-v11'/r['file']).read_bytes()).hexdigest()==r['sha256']
print('verified')
