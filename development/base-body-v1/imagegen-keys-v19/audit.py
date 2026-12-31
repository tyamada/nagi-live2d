from manifest import *
from collections import Counter
import math,json
def blobs(s):return [list(map(float,k.split(':'))) for k in s.split('|') if k]
def index(rs):return {(r['pose'],r['view']):r for r in rs}
R=K.parent/'imagegen-review-v1'
a=read('manifest.csv');raw=read('raw.csv');bands=read('bands.csv');regions=read('regions.csv')
prev=index(read(K/'raw.csv'));art=index(read(V/'views.csv'));hands={r['pose']:r for r in read(K/'palms.csv')}
assert len(index(a))==len(a)==len(raw)==len(regions)==len(bands)==776
views=[];steps=[];summary=[];palms=[]
for i,(z,r,b,d) in enumerate(zip(a,raw,bands,regions)):
 p,v=z['pose'],z['view'];j=i%8;m=p.split('-')[0];k=p,v
 assert all((x['pose'],x['view'])==k for x in (r,b,d))
 ref=art.get(k,{})
 if i>=8:assert (V/'full'/f'{p}-{v}.png').is_file() and ref
 dots=blobs(r['dots']);feet=[q for q in blobs(r['skin']) if q[1]>290 and q[2]>85]
 row=dict(pose=p,view=v,change=z['method'],ref=ref.get('guideFrame',''),scope=ref.get('scope',''),headRatio=round(320/int(r['neckMin']),2) if m!='bow' else '',headX=r['headX'],headWidth=r['headWidth'],footSpan=r['footSpan'],feet='|'.join(':'.join(map(str,q)) for q in feet),holes=b['holes'])
 for name,lo,hi in [('shoulder',54,83),('elbow',92,125),('wristOrHip',129,169),('knee',197,245),('ankle',275,300)]:
  row[name]='|'.join(f'{x}:{y}' for x,y,n,w,h,t in dots if lo<=y<=hi and w<=11 and h<=11)
 if v=='left45' and p in ('wave-041','wave-042','wave-043'):
  # Elevated wrist falls in the normal shoulder search band.
  row['shoulder']='|'.join(q for q in row['shoulder'].split('|') if float(q.split(':')[0])>-38)
 row['raisedWristR']='|'.join(f'{x}:{y}' for x,y,n,w,h,t in dots if -62<x<-38 and 61<y<81 and max(w,h)<=8) if v=='left45' and p in ('wave-041','wave-042','wave-043') else ''
 for side in 'RL':
  pairs=[b[x+side] for x in ('hip','knee','ankle')]
  for t,u,h in [('thigh',0,1),('shin',1,2)]:row[t+side]=int(pairs[h])-int(pairs[u]) if pairs[h] and pairs[u] else ''
  chain=[]
  for xx,yy,dx,dy in [(26,64,6,6),(31,110,8,6),(41,150,9,6)]:
   sign=-1 if side=='R' else 1
   chain.append(min([(x,y) for x,y,n,w,h,t in dots if abs(x*sign-xx)<dx and abs(y-yy)<dy and max(w,h)<=9 and min(w,h)>=3 and j==0 and m!='bow' and not(side=='R' and m in ('wave','explain'))],key=lambda q:math.dist(q,(xx*sign,yy)),default=None))
  for h,name in enumerate(('upper','fore')):row[name+side]=round(math.dist(*chain[h:h+2]),1) if all(chain[h:h+2]) else ''
 for field in ('tealX','purpleX','blueX','redX','eyeDarkX','eyeDarkN','lipRedN'):row[field]=d[field]
 for field in ('handX','handY','axis'):row['ref'+field]=ref.get(field,'')
 row['sideFlag']=''
 for c,l,h in [('leg','tealX','purpleX'),('arm','blueX','redX')]:
  if j not in (2,6) and d[l] and d[h] and (float(d[l])-float(d[h]))*(1 if j in (0,1,7) else -1)>3:row['sideFlag']+=c
 views.append(row)
 if d['handROI']:
  old=hands[p];x,y=map(float,d['handROI'].split(':'));t=float(d['armSkinAxis'])
  palms.append(dict(pose=p,refFrame=old['refFrame'],refX=old['refX'],refY=old['refY'],refAxis=old['refAxis'],x=x,y=y,axis=t,before=old['after'],after=round(math.dist((x,y),(float(old['refX']),float(old['refY']))),1),oldAngle=old['angle'],angle=round(abs((t-float(old['refAxis'])+90)%180-90),1)))
 if r['armDelta']:
  prior=a[i-8];steps.append(dict(prev=prior['pose'],pose=p,view=v,frames=int(p.split('-')[1])-int(prior['pose'].split('-')[1]),repeat=int(prior['sha256']==z['sha256']),**{prefix+h:float(q[h+'Delta']) for prefix,q in [('old',prev[k]),('new',r)] for h in ('head','arm','leg')}))
 if j==7:
  group=views[-8:];assert len({x['view'] for x in group})==8 and all(x['pose']==p for x in group)
  ratios=[x['headRatio'] for x in group if x['headRatio']]
  summary.append(dict(pose=p,ref=group[0]['ref'],changes=sum(bool(q['change']) for q in group),sideFlags=sum(bool(q['sideFlag']) for q in group),minRatio=min(ratios,default=''),maxRatio=max(ratios,default=''),peakArm=max((x['newarm'] for x in steps[-8:] if x['pose']==p),default='')))
assert len(steps)==720
for name,data in [('views',views),('steps',steps),('poses',summary),('palms',palms)]:save(name,data)
print(Counter(x['pose'].split('-')[0] for x in a if x['method']),sum(int(q['holes']) for q in views),Counter(x['sideFlag'] for x in views),sum(x['repeat'] for x in steps),sum(q['ref']!=str(int(q['pose'].split('-')[1])) for q in summary[1:]))
print([(q['pose'],q['before'],q['after'],q['angle']) for q in palms if float(q['before'])<q['after'] or q['pose'][-3:] in ['039','062','020','025']])
for m in ['wave','explain','bow','shift','turn','mouth']:
 s=[q for q in steps if q['pose'].startswith(m)]
 print(m,[(u,round(sum(x[u] for x in s)/len(s),2)) for u in ['oldarm','newarm']],max(s,key=lambda x:x['newarm']))
Path('index.html').write_text(Path('template.txt').read_text(encoding='utf-8-sig').replace('DATASET',json.dumps(a)),encoding='utf8')
