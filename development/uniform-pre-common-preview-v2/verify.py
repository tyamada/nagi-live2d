from pathlib import Path
import csv,collections,statistics as st,sys,json,hashlib,gzip
d=Path(sys.argv[1])
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
def output(name,fields,rows):
 with open(name,'w',newline='') as f:
  w=csv.writer(f);w.writerow(fields.split());w.writerows(rows)
def motion(r):return r['pose'].split('-')[0]
mesh=read('mesh.csv');belt=read('belt.csv')
assert len(mesh)==len(belt)==511
assert all(r['hemExposed']==r['inverted']==r['clipped']=='0' for r in mesh)
assert all(len(r['bandRunsAtX592'].split())==1 for r in belt)
for r in read(d/'uniform-imagegen-v11/manifest.csv'):
 assert hashlib.sha256((d/'uniform-imagegen-v11'/r['file']).read_bytes()).hexdigest()==r['sha256']
bones=[]
for f in sorted(Path('.').glob('*-bones.csv')):
 a=read(f);assert [r['pose'] for r in a]==[r['pose'] for r in mesh]
 bones.extend([r.values() for r in a])
assert len(bones)==4088
output('bones.csv','pose view maxBoneError hemLength',bones)
print(max(float(r['maxBoneError']) for r in read('bones.csv')))
views='front left45 left90 left135 back right135 right90 right45'.split()
a=[]
for v in views:
 with gzip.open(v+'.gz') as f,gzip.open('../Audit/'+v+'.gz') as old:
  for m in read('motions.csv'):
   before=[];after=[]
   for i in range(int(m['count'])):
    x=f.read(83200);y=old.read(83200)
    assert len(x)==len(y)==83200
    if i in (0,int(m['count'])-1):assert x==y,(v,m,i)
    before.append(hashlib.sha256(y).digest());after.append(hashlib.sha256(x).digest())
   a.append([v,m['motion'],len(set(before)),len(set(after))])
output('motion.csv','view motion distinctV1 distinctV2',a)
print(a[:6])
t=read('transitions.csv');f=read('frames.csv')
assert len(t)==20200 and len(f)==20440 and sum(r['offset']=='0' for r in f)==3840
def delta(folder):
 rows=read(folder+'transitions.csv')
 data=collections.defaultdict(list)
 for r in rows:data[motion(r),r['view'],r['part']].append((int(r['maskChange']),r['pose'],int(r['refChange']),int(r['refChanged'])))
 return data
old=delta('../Audit/');new=delta('')
out=[]
for k,l in new.items():
 a=old[k]
 def scores(z):
  dif=[abs(x-y) for x,_,y,ch in z if ch]
  return [*max(z)[:2],round(st.mean(x[0] for x in z),2),round(st.mean(dif),2)]
 out.append([*k,*scores(a),*scores(l)])
output('continuity.csv','motion view part v1Max v1At v1Mean v1KeyDelta v2Max v2At v2Mean v2KeyDelta',out)
for r in out:
 if r[1]=='front' and r[2]=='shirt':print(r)
for r in read('summary.csv'):
 if r['motion']=='all' and r['view']=='front':print(*r.values())
src=read(d/'uniform-imagegen-v11/images.csv')
prev=read('../Audit/frames.csv')
changes=[];lengths=[]
for v in views:
 a=[x for x in f if x['view']==v and x['part']=='skirt']
 with gzip.open('ref.gz') as z,gzip.open(v+'.gz') as q,gzip.open('../Audit/'+v+'.gz') as u:
  last=None
  for i,x in enumerate(a):
   s=q.read(83200);o=u.read(83200)
   if x['offset']!='0':continue
   idx=int(x['id'])-1
   z.seek(idx//5*83200);r=z.read(83200)
   def mask(data):
    return [int.from_bytes(data.translate(bytes(int(bool(k&1<<p)) for k in range(256))),'little') for p in range(5)]
   now=[mask(h) for h in (r,o,s)]
   if last and motion(x)==motion(last):
    for j,p in enumerate('shirt skirt ribbon socks shoes'.split()):
     changes.append([v,last['pose'],x['pose'],p,*[(aa[j]^bb[j]).bit_count() for aa,bb in zip(oldkey,now)]])
   oldkey=now;last=x
   def bottom(b):
    for y in range(319,-1,-1):
     if sum(bool(c&2) for c in b[y*260:y*260+260])>=3:return y
   y=int(src[idx]['hem'])
   lengths.append([v,x['pose'],y,bottom(o),bottom(s)])
output('keyframes.csv','view start end part reference v1 v2',changes)
output('hem.csv','view pose reference v1 v2',lengths)
assert len(changes)==3600
for v in views:
 print(v,*[round(st.mean(abs(x[2]-x[i]) for x in lengths if x[0]==v),2) for i in (3,4)])
print('key diff',*[round(st.mean(abs(x[4]-x[i]) for x in changes),2) for i in (5,6)])
