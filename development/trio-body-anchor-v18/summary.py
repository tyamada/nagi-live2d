import csv,sys,math,statistics as st
from pathlib import Path
d=Path(sys.argv[1]);v16=d/'trio-body-anchor-v16'
def rows(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
def write(p,r):
 with open(p,'w',newline='') as f:
  w=csv.DictWriter(f,list(r[0]));w.writeheader();w.writerows(r)
views='front left45 left90 left135 back right135 right90 right45'.split()
rowsHeader=list(rows('left45.csv')[0])[1:]
a=[];b=[];s=[]
refs={(r['pose'],r['view']):r for r in rows(d/'trio-key-art-v6/views.csv')}
front=[]
for r,t in zip(rows(v16/'review.csv'),rows(v16/'track.csv')[::2],strict=True):
 p=r['pose'];h=rows(v16/'frames.csv')[int(p[-3:])] if p.startswith('turn-') else {}
 front.append(dict(pose=p,headX=t['headX'],headY=t['headY'],hairHead=r['hairHead'],hairSuit=r['hairUniform'],suitBody=r['uniformBody'],hairVisible=r['visibleHair'],T1=h.get('T1area',0),T2=h.get('T2area',0)))
for v in views:
 rr=rows(v+'-audit.csv');data=front if v=='front' else rows(v+'.csv')
 assert len(rr)==512 and len(data)==511
 prev=None
 for i,r in enumerate(rr):
  q=data[max(0,i-1)]
  assert not i or q['pose']==r['pose']==front[i-1]['pose']
  assert math.isfinite(float(r['headDx'])) and int(r['edge'])==0,(v,r)
  if i and r['offset']=='0':assert (r['pose'],v) in refs
  if v!='front':
   assert abs(float(q['tuck'])-140)<1e-6 and float(q['boneError'])<1e-6
  g=refs.get((r['ref'],v),{})
  z=dict(view=v,**r,guide=g.get('guideFrame',''),kind='idle' if i==0 else 'key' if r['offset']=='0' else 'nearest')
  for k in rowsHeader:
   z[k]=q.get(k,'')
  if r['xor']:
   assert prev['pose'].split('-')[0]==r['pose'].split('-')[0]
   h=dict(view=v,start=prev['pose'],end=r['pose'],xor=r['xor'],rgb=r['rgbChange'],headStep=r['headStep'],refFrom=prev['ref'],refTo=r['ref'])
   for k in ['hairHead','hairSuit','suitBody','hairVisible','T1','T2']:h[k+'Delta']=int(z[k])-int(prev[k])
   h['headMove']=round(math.hypot(*(float(z[k])-float(prev[k]) for k in ['headX','headY'])),4)
   b.append(h)
  prev=z;a.append(z)
 t=[r for r in a if r['view']==v and r['kind']=='key'];assert len(t)==96
 for m in rows('motions.csv'):
  k=m['motion']+'-';u=[r for r in t if r['pose'].startswith(k)];e=[r for r in b if r['view']==v and r['end'].startswith(k)]
  assert len(e)==int(m['count'])-1
  lo=min(u,key=lambda r:float(r['iou']));hi=max(e,key=lambda r:float(r['rgb']))
  s.append(dict(view=v,motion=m['motion'],keys=len(u),median=round(st.median(float(r['iou']) for r in u),4),low=lo['pose'],iou=lo['iou'],hairMedian=round(st.median(float(r['hairIOU']) for r in u),4),peakEnd=hi['end'],peakRGB=round(float(hi['rgb']),3)))
 print(v,'idle',rr[0]['iou'],'body median',round(st.median(float(x['iou']) for x in t if x['scope']=='body'),3),'fragments',sum(int(x['fragments'])>1 for x in rr),'max',max(int(x['fragments']) for x in rr))
assert len(a)==4096 and len(b)==4040
write('poses.csv',a);write('steps.csv',b);write('summary.csv',s)
for scope in ['body','crop']:
 t=[r for r in a if r['kind']=='key' and r['scope']==scope]
 print(scope,len(t),st.median(float(r['iou']) for r in t),[(x['pose'],x['view'],x['iou']) for x in sorted(t,key=lambda x:float(x['iou']))[:4]])
print('rgb',[(x['view'],x['end'],round(float(x['rgb']),3)) for x in sorted(b,key=lambda x:-float(x['rgb']))[:6]])

pairs=[r for v in views for r in rows(v+'-pairs.csv')]
assert len(pairs)==720 and sum(int(x['span'])==1 for x in pairs)==504
write('pairs.csv',pairs)
for k in ['Top','Upper','Hip','Leg']:
 print(k,sorted([(round(abs(float(x['art'+k])-float(x['model'+k])),3),x['view'],x['start'],x['end']) for x in pairs if x['art'+k] and x['span']=='1'],reverse=True)[:2])
print('edge',sum(int(x['edge']) for x in a),'frag',set(x['fragments'] for x in a))
