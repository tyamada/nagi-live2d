import csv,sys,math,json
from pathlib import Path
d=Path(sys.argv[1])
def read(p):return list(csv.DictReader(open(p)))
prior=read(d/'hair-motion-v12/outline.csv');new=read('outline.csv')
with open('regression.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator=chr(10));w.writerow('pose view art v11published v12published v12paired v13paired'.split())
 rows=[]
 for a,b in zip(prior,new):
  assert all(a[k]==b[k] for k in ['pose','view','art'])
  if float(a['oldEdgePx'])<float(a['newEdgePx']):
   z=[float(r[k]) for r in (a,b) for k in ('oldEdgePx','newEdgePx')]
   rows.append(z);w.writerow([a['pose'],a['view'],a['art'],*z])
 print(len(rows),[sum(q)/len(q) for q in zip(*rows)])
 assert len(rows)==27 and all(z<min(x,y,r) for x,y,r,z in rows)
for name in ['v12cm','v13cm']:
 a=[r for r in read('curve.csv') if 1<=int(r['station'])<=6]
 print(name,sum(float(r[name]) for r in a)/len(a),max(math.hypot(float(r[name]),float(r['dxCm']) if name=='v13cm' else 0) for r in a))
print('better',sum(float(r['newEdgePx'])<float(r['oldEdgePx']) for r in new))
print('worse width',[(r['view'],r['art'],r['pose'],float(r['newWidthPx'])-float(r['oldWidthPx'])) for r in new if float(r['newWidthPx'])>float(r['oldWidthPx'])])
print('max step acc',*[max(float(r[k]) for r in read('verify.csv') if r[k]) for k in ('maxStepPx','maxAccPx')])
s=Path('index.html').read_text(encoding='utf8');D,C,B=json.loads(s.split('const [D,C,B]=')[1].split(';')[0])
assert len(D)==80 and len(C)==400
for k,v in D.items():
 assert len(v)==18 and all(len(a)==9 for a in v)
 for t in ['016','028','040','056','064']:
  view=k.split('-')[0]
  assert len(C[view+'-'+B[k]+'-bow-'+t])==6
  for folder in ['art','bones']:assert Path(folder+'/bow-'+t+'-'+view+'.png').stat().st_size
