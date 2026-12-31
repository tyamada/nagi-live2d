from pathlib import Path
import csv,sys,statistics as st,collections
def read(p):return list(csv.DictReader(open(p,encoding='utf8')))
d=Path(sys.argv[1])/'uniform-imagegen-v2'
old=read(d/'images.csv');new=read('images.csv')
for a,b in zip(old,new):
 assert all(a[k]==b[k] for k in ['pose','part','view','id'])
 if a['part']=='shirt':assert a['hem']==b['hem'],a['id']
for arr in [old,new]:
 print('flags',sum(bool(x['flags']) for x in arr))
 for a in [arr[:40],arr, [x for x in arr if x['id'] in ['384','424','464','504','2094']]]:
  print(len(a),[round(st.mean(float(r[k]) for r in a),2) for k in ['upperDiff','lowerDiff']])
 print('back',collections.Counter(r['order'] for r in arr if r['part'] in ('shoes','socks') and r['view'] in ('left135','back','right135')))
print('added',[(a['id'],b['flags']) for a,b in zip(old,new) if b['flags'] and not a['flags']][:30])
print('step',sum(bool(r['flags']) for r in read('steps.csv')))
with open('delta.csv','w',newline='') as f:
 w=csv.writer(f);keys='headDx upperDiff lowerDiff hem area width matched flags'.split()
 w.writerow(['id','pose','view','part']+[k+v for k in keys for v in ('V2','V3')])
 for a,b in zip(old,new):w.writerow([a[k] for k in ['id','pose','view','part']]+[r[k] for k in keys for r in (a,b)])
