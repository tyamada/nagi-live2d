import csv,sys,math,statistics as st,collections
from pathlib import Path
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
J=collections.defaultdict(dict)
for r in read(Path(sys.argv[1])/'projection.csv'):
 J[r['pose'],r['view']][r['joint']]=float(r['x']),float(r['y'])
def axis(a,b):return round(abs((a-b+90)%180-90),1)
def hand(r):
 if not r['pose'].startswith(('wave','explain')):return []
 s=[list(map(float,x.split(':'))) for x in r['skin'].split('|') if x]
 return sorted([x for x in s if 53<x[1]<202 and 65<x[2]<1100 and (x[1]>72 or abs(x[0])>25)],key=lambda x:x[1])
rows=read('raw.csv');result=[];steps=[];last={}
for r in rows:
 k,v=r['pose'],r['view'];m,num=k.split('-');f=int(num)
 if v=='guide':ref=hand(r);continue
 if v=='front':front=hand(r)
 h=hand(r);j=J[k,v];x,y=j['Palm.R'];tx,ty=j['MiddleTip.R'];wx,wy=j['Wrist.R']
 angle=math.degrees(math.atan2(ty-wy,tx-wx))
 vals=dict(pose=k,view=v,source=r['source'],scope=r['scope'],guideFrame=r['ref'],skirtX=r['skirtX'],topDark=r['darkTop'],midDark=r['darkMid'],headVsGuide=r['headRef'])
 vals.update(dict.fromkeys('handX handY axis dyGuide dyFront axisVsGuide axisVsPose'.split(),''))
 if h:
  a,b,c,u=h[0];vals.update(handX=a,handY=b,axis=u,axisVsPose=axis(u,angle))
  if ref:vals.update(dyGuide=round(b-ref[0][1],1),axisVsGuide=axis(u,ref[0][3]))
  if front:vals.update(dyFront=round(b-front[0][1],1))
 if (m,v) in last:
  prev,pf,old=last[m,v];both=prev['scope']==r['scope']=='body'
  step=dict(motion=m,view=v,start=pf,end=f,frames=f-pf,changeSource=int(r['source']!=prev['source']),changeScope=int(r['scope']!=prev['scope']),head=r['headStep'],upper=r['armStep'] if both else '',waist=r['waistStep'] if both else '',legs=r['legStep'] if both else '',dx='',dy='',dAxis='')
  if old and h:step.update(dx=round(a-old[0][0],1),dy=round(b-old[0][1],1),dAxis=axis(u,old[0][3]))
  steps.append(step)
 last[m,v]=r,f,h
 result.append(vals)
def write(n,t):
 with open(n+'.csv','w',newline='') as out:
  w=csv.DictWriter(out,fieldnames=t[0].keys());w.writeheader();w.writerows(t)
write('views',result);write('steps',steps)
assert len(steps)==720 and len(result)==768
for m in 'wave explain bow shift turn mouth'.split():
 z=[r for r in result if r['pose'].startswith(m)];t=[r for r in steps if r['motion']==m]
 print(m,'crop',sum(r['scope']=='crop' for r in z),'switch',sum(r['changeScope'] for r in t))
 if m in ['wave','explain']:
  for col in ['dyFront','axisVsPose']:
   a=[r for r in z if r[col]!='' and r['view']!='front']
   print(col,len(a),round(st.median(abs(r[col]) for r in a),1),[(r['pose'],r['view'],r[col]) for r in sorted(a,key=lambda r:-abs(r[col]))[:4]])
  for col in ['dx','dy','upper']:
   print(col,[(r['view'],r['end'],r[col]) for r in sorted([r for r in t if r['frames']==1 and r[col]!=''],key=lambda r:-abs(float(r[col])))[:5]])
 if m=='shift':print([(r['pose'],r['view'],r['skirtX']) for r in z if r['view'] in ('front','back')])
 if m in ['turn','mouth']:print(sorted([(float(r['head']),r['view'],r['start'],r['end']) for r in t],reverse=True)[:4])
