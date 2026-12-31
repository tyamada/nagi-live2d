import csv,sys,statistics as st,collections,math,hashlib
from pathlib import Path
D=Path(sys.argv[1])
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
def save(p,a):
 with open(p+'.csv','w',encoding='utf8',newline='') as f:
  w=csv.DictWriter(f,fieldnames=a[0],lineterminator='\n');w.writeheader();w.writerows(a)
u=D/'component-imagegen-v1';b=D/'base-body-v1/imagegen-keys-v47'
m=read(u/'uniform/manifest.csv');q=read('metrics.csv');base=read(b/'manifest.csv')
assert len(m)==len(q)==3880 and len(base)==776
for folder,items in [(u,m),(b,base)]:
 for r in items:assert hashlib.sha256((folder/r['file']).read_bytes()).hexdigest()==r['sha256']
changes=dict(csv.reader(open('changes.csv')))
manifest=[]
v2=read(D/'uniform-imagegen-v10/manifest.csv')
for i,a in enumerate(m,1):
 f=Path('tiles',str(i)+'.png')
 assert f.exists()==(str(i) in changes)
 o=v2[i-1]
 src=o['file'] if o['file'].startswith('../') else '../uniform-imagegen-v10/'+o['file']
 assert hashlib.sha256((D/src[3:]).read_bytes()).hexdigest()==o['sha256']
 manifest.append(dict(id=i,pose=a['pose'],view=a['view'],part=a['part'],file=f.as_posix() if f.exists() else src,sha256=hashlib.sha256(f.read_bytes()).hexdigest() if f.exists() else o['sha256'],source=src,change=changes.get(str(i),'')))
save('manifest',manifest)
sides={r['id']:r for r in read('side.csv')}
dots=lambda s:[tuple(map(int,x.split(':'))) for x in s.split('|') if x]
steps=[];prev={};views=[];issues=collections.Counter()
for i,(a,r) in enumerate(zip(m,q)):
 t=base[i//5];p,v,k=a['pose'],a['view'],a['part']
 assert int(r['id'])==i+1 and (p,v)==(t['pose'],t['view'])
 z=sides.get(r['id'],{}).get('order','');flags=[]
 if z in ('BR','RB') and not v.endswith('90') and z!=('RB' if v.endswith('135') or v=='back' else 'BR'):flags.append('colorOrder')
 if k=='ribbon' and v=='back' and int(r['area'])>150:flags.append('rearBow')
 if abs(int(r['headDx']))>=6:flags.append('head')
 if float(r['upperDiff'])>=20:flags.append('upper')
 if float(r['lowerDiff'])>=30:flags.append('lower')
 if k=='skirt' and int(r['gold'])<10:flags.append('belt')
 if a['edge']:flags.append('edge')
 pairs=sorted((math.dist(x,y),x,y) for x in dots(r['bodyDots']) for y in dots(r['dots']))
 A=set();B=set();dist=[];links=[]
 for d,x,y in pairs:
  if d>15 or x in A or y in B:continue
  A.add(x);B.add(y);dist.append(d);links.append('%d:%d>%d:%d'%(*x,*y))
 issues.update(flags)
 r.update(pose=p,view=v,part=k,order=z,matched=len(dist),medianPx=round(st.median(dist),2) if dist else '',markers='|'.join(links),flags='|'.join(flags),image=manifest[i]['file'],body='../base-body-v1/imagegen-keys-v47/'+t['file'],viewer='../component-imagegen-v1/index.html#%d,%d,%d'%(i//40,i//5%8,4+i%5))
 key=(p.split('-')[0],v,k)
 if key in prev:
  o=prev[key];f=[]
  diff=lambda field:int(r[field])-int(o[field])
  if {z,o['order']}=={'BR','RB'} and not v.endswith('90'):f.append('swap')
  if k=='ribbon' and (int(r['area'])>=100)!=(int(o['area'])>=100):f.append('colorChange')
  if abs(diff('headDx'))>=6:f.append('head')
  if abs(diff('width'))>=16:f.append('width')
  steps.append(dict(id=i+1,prev=o['pose'],pose=p,view=v,part=k,frames=int(p[-3:])-int(o['pose'][-3:]),head=diff('headDx'),width=diff('width'),area=diff('area'),hem=diff('hem'),flags='|'.join(f)))
 prev[key]=r
for i in range(0,3880,40):
 for j in range(5):
  a=q[i+j:i+40:5];assert len(set(r['view'] for r in a))==8
  views.append(dict(pose=a[0]['pose'],part=a[0]['part'],**{f:'|'.join(str(r[f]) for r in a) for f in ['headDx','area','width','span','hem','order','matched']},flags=';'.join(r['view']+'='+r['flags'] for r in a if r['flags'])))
assert len(steps)==3600
save('images',q);save('views',views);save('steps',steps)
print(issues)
for j in range(5):
 a=q[j::5];print(a[0]['part'],sum(r['matched'] for r in a),sum(not r['matched'] for r in a),st.median(r['medianPx'] for r in a if r['matched']),collections.Counter(x for r in steps[j::5] for x in r['flags'].split('|') if x),collections.Counter(r['pose'].split('-')[0] for r in a if 'colorOrder' in r['flags']))
print('rear',[(r['pose'],r['id']) for r in q if 'rearBow' in r['flags']])
print('upper',[(r['pose'],r['id']) for r in q[40:] if 'upper' in r['flags']][:25])
print('hem',sum(int(a['hem'])<=int(c['top']) for a,c in zip(q[0::5],q[1::5])))
print('lower',sum('lower' in r['flags'] for r in q[:40]))
