from verify import *
import math
v14=dev/'trio-body-anchor-v14'
for n in ['surface.csv','crown.csv','ear.csv','review.csv','frames.csv','mask.csv']:
 a=rows(n)
 b=rows((v14 if n in ['frames.csv','mask.csv'] else old)/n)
 if n=='review.csv':
  data={r['pose']:r for r in turn(v14/n)}
  b=[data.get(r['pose'],r) for r in b]
 print(n,len(a),len(b),sum(x!=y for x,y in zip(a,b)),{k for x,y in zip(a,b) for k in x if x[k]!=y[k]})
 assert a==b,n
track=rows('track.csv')
assert len(track)==1022 and all(float(t['boneError'])<1e-8 and 0<=int(t['blocked'])<=int(t['footprint']) for t in track)
assert not any(int(r['hiddenPixels']) for r in rows('surface.csv'))
out=[];diff=[]
keys='hairHead hairUniform uniformBody visibleHair'.split()
for i,r in enumerate(rows('review.csv')):
 p=r['pose'];m,f=p.split('-');f=int(f)
 t=track[i*2:i*2+2]
 h=frames[f] if m=='turn' else {}
 row=dict(pose=p,pitch=t[0]['pitch'],yaw=t[0]['yaw'],**{k:r[k] for k in keys})
 for j,x in enumerate(t):
  k='T'+str(j+1)
  assert x['pose']==p and x['strand']==k
  if not h:assert all(float(x[q])==0 for q in ('skinCandidate','fade','cover','yaw'))
  row[k+'area']=h.get(k+'area',0)
  row[k+'blockedRatio']=x['mask']
 assert not(int(row['T1area']) and int(row['T2area']))
 if f:
  a=out[-1];assert a['pose']==r['previous']==f'{m}-{f-1:03}'
  d={'from':a['pose'],'to':p}
  for q in keys+['T1area','T2area','T1blockedRatio','T2blockedRatio','yaw','pitch']:
   d[q+'Delta']=round(float(row[q])-float(a[q]),6)
  for j,x in enumerate(t):
   for q in ['head','root','tip']:
    d[('' if q=='head' else x['strand'])+q+'Move']=round(math.hypot(*(float(x[q+c])-float(track[i*2+j-2][q+c]) for c in 'XY')),4)
  diff.append(dict(d,**{q:r[q] for q in ['bodyXor','suitXor','hairXor','meanRGBChange']}))
 out.append(row)
assert len(out)==511 and len(diff)==505
for name,rr in [('all-frames',out),('steps',diff)]:
 with open(name+'.csv','w',newline='') as fp:
  w=csv.DictWriter(fp,list(rr[0]));w.writeheader();w.writerows(rr)
for m in rows('motions.csv'):
 a,n=int(m['start']),int(m['count'])
 assert [r['pose'] for r in out[a:a+n]]==[m['motion']+'-%03d'%i for i in range(n)]
 print(m['motion'],[max((abs(float(r[q])),r['to']) for r in diff if r['to'].startswith(m['motion'])) for q in ['headMove','meanRGBChange','T1areaDelta','T2areaDelta']])
