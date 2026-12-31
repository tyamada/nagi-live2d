from pathlib import Path
import sys,csv,json,math,statistics,collections,subprocess
d=Path(sys.argv[1]);b=d/'base-body-v1'
def load(p):return json.loads(Path(p).read_text())
def read(p):return list(csv.DictReader(open(p)))
orig=load(d/'base-mesh18-motion-v1/motion.json')
doc=load('motion.json')
names=doc['names'];j=load(b/'skeleton-v5/skeleton.json')['j']
assert orig['names']==names and len(names)==91 and set(j)==set(names)
assert Path('idle.png').read_bytes()==(b/'mesh-v17/idle.png').read_bytes()
def xyz(row):return {n:row[11+i*3:14+i*3] for i,n in enumerate(names)}
def length(p,n):return math.dist(p[n],p[j[n]['parent']])
rest={n:j[n]['p'] for n in names}
tr=read('temporal.csv');r=read('frames.csv');old=read(d/'base-mesh18-motion-v1/frames.csv')
mesh=read('mesh.csv');points=read('joints.csv')
assert len(mesh)==512 and len(r)==len(old)==511 and len(tr)==505 and len(points)==511*17
assert not any(int(z['inversions']) for z in mesh)
assert int(subprocess.check_output('ffprobe -v error -select_streams v:0 -count_frames -show_entries stream=nb_read_frames -of csv=p=0 compare.mp4'.split()))==511
k=0;mx=0;err=0
for m,frames in doc['out'].items():
 ref=orig['out'][m];assert ref[0]==frames[0] and ref[-1]==frames[-1]
 for i,row in enumerate(frames):
  a=xyz(row);o=xyz(ref[i])
  assert row[:11]==ref[i][:11] and all(math.isfinite(x) for x in row[11:])
  mx=max(mx,max(abs(length(a,n)-length(rest,n)) for n in names[1:]))
  err=max(err,max(abs(length(a,n)-length(o,n)) for n in names[1:]))
  if i:
   t=tr[k];k+=1
   assert t['to']==m+'-%03d'%i and t['from']==m+'-%03d'%(i-1)
   for key,v,prev in [('base',o,xyz(ref[i-1])),('new',a,xyz(frames[i-1]))]:
    step,node=max((math.dist(v[n],prev[n]),n) for n in names)
    t[key+'StepCm']=round(step,6);t[key+'Joint']=node
print('rest and original length error',mx,err)
assert k==505 and err<1e-9
with open('steps.csv','w',newline='') as f:
 w=csv.DictWriter(f,tr[0],lineterminator='\n');w.writeheader();w.writerows(tr)
for u,v in zip(old,r):
 assert u['pose']==v['pose'] and u['reference']==v['reference']
 v['before']=u['xorPct'];v['delta']=round(float(v['xorPct'])-float(v['before']),2)
with open('delta.csv','w',newline='') as f:
 w=csv.DictWriter(f,r[0],lineterminator='\n');w.writeheader();w.writerows(r)
ex=[v for v in r if v['reference']==v['pose']]
print('keys',len(ex),[(v['pose'],v['delta']) for v in ex if v['delta']>=0], 'medians',*[statistics.median(float(v[n]) for v in ex) for n in ['before','xorPct']])
print('support',collections.Counter(t['point'] for t in points if int(t['supportPx'])!=0))
print('peak',max(tr,key=lambda t:float(t['videoChangePct'])),max(tr,key=lambda t:t['newStepCm']))
print('seams',max(mesh,key=lambda t:int(t['small'])),max(mesh,key=lambda t:int(t['largest'])))
