import csv,json,statistics,math,collections,sys
from pathlib import Path
D=Path(sys.argv[1])
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
box={int(r['id']):[float(r[x]) for x in 'xywh'] for r in read('bounds.csv')}
assert len(box)==4656
rows=[];prior=read(D/'uniform-imagegen-v10/images.csv')
steps={int(r['id']):r for r in read('steps.csv')}
with open('alignment.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('id pose view part markers shiftX shiftY beforePX afterPX flags'.split())
 for i,(a,b) in enumerate(zip(read('images.csv'),prior,strict=True),1):
  p,v,k=[a[x] for x in ('pose','view','part')]
  assert (p,v,k)==(b['pose'],b['view'],b['part'])
  lo,hi={'shirt':(50,155),'ribbon':(48,90),'skirt':(120,175),'socks':(185,308),'shoes':(255,308)}[k]
  pts=[]
  for m in a['markers'].split('|'):
   if not m:continue
   x,y,u,z=map(int,m.replace('>',':').split(':'))
   if lo<=y<=hi and lo<=z<=hi:pts.append((x-u,y-z))
  def score(x,y):return sum(math.hypot(u-x,z-y) for u,z in pts)/max(1,len(pts))
  old=score(0,0);new=old;dx=dy=0
  if len(pts)>=2 and p!='idle':
   fit,x,y=min((score(x,y)+.12*math.hypot(x,y),x,y) for x in range(-4,5) for y in range(-3,4))
   if old-fit>.28 and all(math.hypot(u-x,z-y)<=math.hypot(u,z)+1 for u,z in pts):
    dx,dy=x,y;new=score(x,y)
  flags=list(filter(None,a['flags'].split('|')))
  if steps.get(i,{}).get('flags'):flags.append('step')
  if dx or dy:flags.append('move')
  if k=='shirt' and 'upper' in flags:flags.append('sleeve')
  w.writerow([i,p,v,k,len(pts),dx,dy,round(old,3) if pts else '',round(new,3) if pts else '','|'.join(flags)])
  rows.append([p,v,k,a['image'],a['body'],box[i],box[-((i-1)//5+1)],dx,dy,a['upperDiff'],a['lowerDiff'],len(pts),flags])
a=read('alignment.csv')
for k in ['shirt','skirt','ribbon','socks','shoes']:
 q=[r for r in a if r['part']==k and 'move' in r['flags']]
 print(k,len(q),*[round(sum(float(r[t]) for r in q)/max(1,len(q)),2) for t in ('beforePX','afterPX')])
print(collections.Counter(t for r in rows for t in r[-1]),collections.Counter(r[0].split('-')[0] for r in rows if 'sleeve' in r[-1]))
Path('index.html').write_text(Path('template.txt').read_text(encoding='utf-8-sig').replace('DATASET',json.dumps(rows,separators=(',',':'))),encoding='utf8')
