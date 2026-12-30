from pathlib import Path
import csv,hashlib,statistics as st
old=Path('../Angles7')
def key(r):return (r['motion'],r['frame'],r['view'])
before={key(r):r for r in csv.DictReader(open(old/'frames.csv'))}
after={key(r):r for r in csv.DictReader(open('frames.csv')) if None not in r.values()}
def val(r,c):return float(r[c])
print('frames',len(after))
for m in 'wave explain bow shift turn mouth'.split():
 group=[k for k in after if k[0]==m and k in before and after[k]['frame']==after[k]['artFrame']]
 if not group:continue
 def avg(t):return round(st.mean(t),2)
 print(m,len(group),[(c,avg(val(before[k],c) for k in group),avg(val(after[k],c) for k in group)) for c in ['artXor','artMAE']])
 for k in sorted(group,key=lambda k:val(after[k],'artXor')-val(before[k],'artXor'))[::max(1,len(group)-1)]:print(k[1:],before[k]['artXor'],after[k]['artXor'])
if len(after)!=4088:quit()
with open('delta.csv','w',newline='') as output:
 w=csv.writer(output);w.writerow(['motion','frame','view','referenceFrame','oldXor','newXor','deltaXor','oldParts','newParts','deltaParts'])
 for k,a in before.items():
  b=after[k];assert a['artFrame']==b['artFrame'] and a['partsFrame']==b['partsFrame']
  row=[*k,a['artFrame']]
  for c in ['artXor','partsXor']:row+=[a[c],b[c],round(val(b,c)-val(a,c),3) if a[c] else '']
  w.writerow(row)
with open('bones.csv','w',newline='') as out:
 w=csv.writer(out);w.writerow(['id','view','maxBoneDrift','jointGap','hem','maxStep','stepPoint','maxAcceleration','accelerationPoint','restDeviation','sameAsV1'])
 for v in 'left45 right45 left90 right90 left135 right135 back'.split():
  rows=list(csv.reader(open(v+'-steps.csv')));assert len(rows)==511
  for r in rows:
   p=Path(v,r[0]+'.png')
   same=p.read_bytes()==(old/p).read_bytes()
   if r[0].endswith('-000'):assert same,r
   w.writerow(r+[int(same)])
  print(v,max(float(r[2]) for r in rows),max(float(r[3]) for r in rows),set(r[4] for r in rows))
