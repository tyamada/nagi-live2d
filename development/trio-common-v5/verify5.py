from align import *
base2=d/'trio-common-v4'
for nm in ['fit.csv','expression.csv','profile.csv']:assert (base2/nm).read_text()==Path(nm).read_text()

with tempfile.TemporaryDirectory() as td:
 t=Path(td)
 for n in ['graph.json','sources.csv']:shutil.copy(v/n,t)
 shutil.copytree(v/'tracks',t/'tracks')
 subprocess.run([sys.executable,'-B',v/'verify.py',d],cwd=t,check=True)
 for n in ['frames.csv','connections.csv','intervals.csv','summary.csv']:
  assert (t/n).read_text()==(v/n).read_text(),n
def table(name,rows):
 with open(name+'.csv','w',newline='') as f:
  w=csv.DictWriter(f,list(rows[0]),lineterminator='\n');w.writeheader();w.writerows(rows)
data={}
for a,b,c,*x in list(csv.reader(open('fit.csv')))[1:]:
 assert c not in data.setdefault((a,b),{})
 data[a,b][c]=V(map(float,x))
assert len(data)==4096
frames=[];steps=[];bindings=[]
for view in g['views']:
 prev=prev2=None
 for k,q,expected in poses(view):
  p=data[view,k]
  assert p.keys()==expected.keys() and all(math.dist(p[n],expected[n])<1e-9 for n in p)
  if k=='idle':rest=p
  delta={n:p[n]-q['U/'+n] for n in cloth}
  for s in 'RL':
   for n in ['yoke','sleeve']:
    delta[s+n]=p[s+n]-q['U/'+s+n]
    assert math.dist(delta[s+n],p['Shoulder.'+s]-q['U/'+s+'shoulder'])<1e-8
  off=max(math.dist(delta[n],delta['knot']) for n in cloth)
  assert off<1e-8
  r=dict(view=view,pose=k,headOld=math.dist(q['U/head'],p['Head']),neckOld=math.dist(q['U/neck'],p['Neck']),shoulderOld=max(math.dist(q['U/'+s+'shoulder'],p['Shoulder.'+s]) for s in 'RL'),bodyError=max(math.dist(p[n],q['B/'+n]) for n in body),neckFit=math.dist(p['Neck'],p['neckline']),collarKnot=math.dist(p['neckline'],p['knot']),chinKnot=math.dist(p['Chin'],p['knot']),ribbonError=off,returnCm=max(math.dist(p[n],rest[n]) for n in p))
  assert abs(r['neckFit']-math.hypot(1.5,1.3))<1e-8 and abs(r['collarKnot']-math.hypot(13,7.1))<1e-8
  r['faceShiftCm']=p['faceShift'][2]
  r['displayChinKnot']=math.dist(p['Chin']+p['faceShift'],p['knot'])
  pt=dict(p)
  for n in ['Head','Chin','Eye.R','Eye.L','Ear.R','Ear.L']:pt[n]=p[n]+p['faceShift']
  pt.update({'d'+a:x for a,x in delta.items()})
  frames.append(r)
  if k=='idle' or k.endswith('-000'):
   prev2=None
  else:
   row=dict(view=view,start=last,end=k)
   for group,ns in [('head',body[:1]),('faceShift',['faceShift']),('face',body[5:]),('shoulder',body[1:5]),('collar',['neckline','Rlapel','Llapel']),('ribbon',cloth[:1]+[n for n in cloth if not n.endswith('lapel')]),('offset',list(delta))]:
    for order in [1,2]:
     if order==2 and not prev2:val,n='',''
     else:
      val,n=max((math.hypot(*(pt[j]-prev[j] if order==1 else pt[j]+prev2[j]-prev[j]*2)),j) for j in [('d'+a if group=='offset' else a) for a in ns])
     row[group+str(order)]=val;row[group+str(order)+'At']=n
   steps.append(row)
  prev2,prev=prev,pt
  last=k
assert len(steps)==4040
for a in csv.DictReader(open(v/'bindings.csv')):
 n=a['point'][2:]
 a['display']=('fit/'+n if a['point'].startswith('U/') and n in delta else a['point'])
 a['shift']='faceShift' if (a['point'].startswith(('face/','B/Ear')) or a['point']=='B/Crown' and a['mesh'] not in ['V2NeckBase','ArtCranium','V2DomeTone']) else ''
 bindings.append(a)
assert len(bindings)==256
table('bindings',bindings);table('checks',frames);table('steps',steps)
for key in ['head1','face1','shoulder1','collar1','ribbon1','offset1','offset2','ribbon2']:
 a=max(steps,key=lambda r:r[key] or 0);print(key,a['view'],a['start'],a[key],a[key+'At'])
ends={x['end'] for x in steps}-{x['start'] for x in steps}
assert len(ends)==6 and max(x['returnCm'] for x in frames if x['pose'] in ends or x['pose'].endswith('-000'))<1e-7
from layer import front_frames
assert sum(1 for k,q in front_frames() if len(q)==256 and all(math.isfinite(z) for t in q.values() for z in t))==512
print('max shift step',max(x['faceShift1'] for x in steps))

art=list(csv.DictReader(open('head.csv')))
assert len(art)==288
pairs=[]
for a,b,c in zip(art[::3],art[1::3],art[2::3]):
 assert a['id']==b['id']==c['id']
 if a['scope']=='body':
  x,y,z=[float(t['blueCenter720']) for t in (a,b,c)]
  pairs.append(dict(pose=a['id'],referenceFrame=a['guide'],art=x,before=y,aligned=z,errorBefore=abs(y-x),errorAfter=abs(z-x)))
assert len(pairs)==85
table('ribbon',pairs)

for n in ['bindings.csv','checks.csv','steps.csv']:
 assert Path(n).read_text()==(base2/n).read_text()
controls={r[0]:list(map(float,r[1:])) for r in list(csv.reader(open('profile.csv')))[1:]}
assert list(controls)==g['poses'] and all(len(x)==7 and all(map(math.isfinite,x)) for x in controls.values())
assert all(not any(x) for k,x in controls.items() if k=='idle' or k.endswith('-000') or k in ends)
cols='lid chinCm sidePx fringePx cheekGain jawGain cheekHairPx'.split()
rates=[]
for row in steps:
 if row['view']!='front':continue
 a,b=row['start'],row['end']
 rates.append(dict(start=a,end=b,**{n:y-x for n,x,y in zip(cols,controls[a],controls[b])}))
assert len(rates)==505
table('rates',rates)
for c in cols:print(c,max(abs(r[c]) for r in rates))

def readrows(name):
 with open(name) as f:return list(csv.DictReader(f))
expr={a['pose']:a for a in readrows('expression.csv')}
assert list(expr)==g['poses']
features='skin eyeR eyeL browR browL nose lips'.split()
allrows=[];changes=[];stats=[];restDiff=[]
for view in g['views']:
 rows=readrows(view+'-portrait.csv')
 assert [r['pose'] for r in rows]==g['poses'][1:]
 idle=dict(rows[0],pose='idle')
 allrows.extend([idle]+rows)
 for r in rows:
  k=r['pose']
  for n in ['open','blink']:assert abs(float(r[n])-float(expr[k][n]))<1e-6
  for n in features:assert 0<=int(r[n+'Seen'])<=int(r[n])
  assert math.isfinite(float(r['shadeSD'])) and int(r['skin'])>0
  if k.endswith('-000') or k in ends:
   assert all(r[n]==idle[n] for n in idle if n not in ['deltaRGB','pose'] and not n.endswith('Seen')),(view,k)
   restDiff.append(dict(view=view,pose=k,**{n:int(r[n+'Seen'])-int(idle[n+'Seen']) for n in features}))
  if not k.endswith("-000"):
   row=dict(view=view,start=last['pose'],end=k,deltaRGB=float(r['deltaRGB']))
   for n in ['open','blink','shadeMean','shadeSD','cx','cy','left','top','right','bottom']+features+[n+'Seen' for n in features]:
    row[n]=round(float(r[n])-float(last[n]),7)
   changes.append(row)
  last=r
 for m in 'wave explain bow shift turn mouth'.split():
  sub=[a for a in changes if a['view']==view and a['start'].startswith(m)]
  a=max(sub,key=lambda r:r['deltaRGB'])
  stats.append(dict(view=view,motion=m,frames=len(sub)+1,intervals=len(sub),maxRGB=a['deltaRGB'],start=a['start'],end=a['end'],peakOpen=max(abs(r['open']) for r in sub),peakBlink=max(abs(r['blink']) for r in sub)))
assert len(changes)==4040 and len(allrows)==4096
table('endpoints',restDiff);table('faces',allrows);table('transitions',changes);table('peaks',stats)
for r in stats[:6]:print(r['start'],r['maxRGB'])
print('peak',max(stats,key=lambda r:r['maxRGB']))
print('minimum turn',min((int(a[n+'Seen'])/int(a[n]),a['pose'],n) for a in allrows if a['view']=='front' and a['pose'].startswith('turn') for n in ['eyeR','eyeL']))
print('back',max(int(r[n+'Seen']) for r in allrows if r['view']=='back' for n in features[1:]))
