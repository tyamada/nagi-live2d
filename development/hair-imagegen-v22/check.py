from pathlib import Path
import csv,statistics as st,collections,sys
def read(f):return list(csv.DictReader(open(f,encoding='utf-8-sig')))
old=Path(sys.argv[1])/'hair-imagegen-v21'
q=read('images.csv');a=read(old/'images.csv');s=read('steps.csv');t=read(old/'steps.csv')
ids={int(r['id']) for r in read('delta.csv')}
assert len(q)==len(a)==3104 and len(s)==len(t)==2880 and len(read('views.csv'))==388
assert all(x['scan']==y['scan'] for x,y in zip(q,a) if int(x['id']) not in ids)
assert [x['id'] for x in q if not x['tip']]==[x['id'] for x in a if not x['tip']]
def left(r):
 return max(int(l.split('=')[0]) for l in r['scan'].split('|') if any(int(k.split(':')[0])<0 for k in l.split('=')[1].split('/')))
for i in [1614,1646,1678,1710,1742,1654,1686,1718,1750]:print(i,[(l[i-1]["torsoDiff"],l[i-1]['tip']) for l in [a,q]])
for m in ['explain']:
 for l in [a,q]:
  group=[r for r in l if int(r['id']) in ids and r['pose'].startswith(m)]
  print(m,len(group),max(abs(int(r['dx'])) for r in group),*[round(st.mean(float(r[k]) for r in group),3) for k in ['headDiff','torsoDiff','legDiff']])
for x in [t,s]:
 print([(r['prev'],r['pose'],r['part'],r['headShiftDiff']) for r in x if (r['view']=='left135' and r['pose'] in ['wave-034','wave-040']) or (r['view']=='right90' and r['pose']=='explain-056')])
print('max',max(abs(int(r['dx'])) for r in q),max(abs(int(r['headShiftDiff'])) for r in s),max(abs(int(r['widthDiff'])) for r in s))
print('area',max((abs(int(r['area'])-int(o['area'])),r['id']) for r,o in zip(q,a)))
print('tracks',sum(int(r['tracks']) for r in q))
for k in ['fringe','short','long','back']:
 print(k,sum(int(r['tracks']) for r in q if r['part']==k))
print('leg',sum(r['legDiff']!=o['legDiff'] for r,o in zip(q,a)))
with open('comparison.csv','w',newline='',encoding='utf8') as f:
 w=csv.writer(f,lineterminator='\n')
 keys='dx top tip span peakWidth area tone1 tone2 tone3 crown ear neck shoulder torso waist bodyOverlap headDiff torsoDiff legDiff'.split()
 w.writerow(['id','pose','view','part','changed']+['delta_'+k for k in keys])
 for r,o in zip(q,a):
  assert all(r[k]==o[k] for k in ['pose','view','part','id'])
  w.writerow([r['id'],r['pose'],r['view'],r['part'],int(int(r['id']) in ids)]+[round(float(r[k])-float(o[k]),3) if r[k] and o[k] else '' for k in keys])
for k in ['span','peakWidth','tip','torsoDiff']:
 print(k,max((abs(float(r[k])-float(o[k])),r['id']) for r,o in zip(q,a) if r[k] and o[k]))
