import csv
def read(n):return list(csv.DictReader(open(n+'.csv')))
old=read('surface16');new=read('surface17')
key={(r['pose'],r['view'],r['bone']) for r in read('check')}
assert len(old)==len(new) and len(key)==18624
for scope in ['main','focus']:
 a=[]
 for p,q in zip(old,new):
  tag=tuple(q[k] for k in ['pose','view','bone'])
  assert tag==tuple(p[k] for k in ['pose','view','bone'])
  if scope=='main' and tag not in key:continue
  if scope=='focus' and not (tag[0].startswith(('bow','turn')) and tag[-1] in ['B2','B6']):continue
  a.append((p,q))
 print(scope,len(a))
 for h in list(old[0])[3:]:
  vals=[(float(p[h]),float(q[h])) for p,q in a]
  print(h,sum(x>0 for x,y in vals),sum(y>0 for x,y in vals),max(x for x,y in vals),max(y for x,y in vals),sum(x==0<y for x,y in vals))
 for i in [0,1]: print('any',sum(any(float(r[i][h])>0 for h in list(old[0])[3:-1]) for r in a))
