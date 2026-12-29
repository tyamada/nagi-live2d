from pathlib import Path
import numpy as np,json,csv,math
prev=Path('../hair-skeleton-v1')
data=json.load(open(prev/'skeleton.json'))
def read(name):return list(csv.DictReader(open(prev/(name+'.csv'))))
def write(name,cols,rs):
 with open(name+'.csv','w',newline='') as f:
  w=csv.writer(f,lineterminator='\n');w.writerow(cols.split());w.writerows(rs)
old=read('projection')
vs=list(dict.fromkeys(r['view'] for r in old))
def fit(p,art,i,k):
 # Unit directions in tangent coordinates. Normalize on each iteration.
 t=i*math.pi/4;u=np.array([math.cos(t),0,-math.sin(t)]);m=np.array([u,[0,1,0]])
 def proj(q):return q@m.T+[496,0]
 orig=np.diff(p,axis=0);lengths=np.linalg.norm(orig,axis=1)[:,None]
 ref=orig/lengths;unit=ref.copy()
 def chain(d):return np.vstack([p[0],p[0]+np.cumsum(d*lengths,axis=0)])
 weights=np.tile([1.,.14],(16,1));target=art[1:].copy()
 weights[-1]=[1,1]
 if k.startswith('F'):
  weights[-1]=[3,2.6];weights[:,1]*=.8
  # Bound shortening and avoid a hooked tip.
  target[-1,1]=max(target[-1,1],p[-1,1]-19)
  target[-1,0]=np.clip(target[-1,0],proj(p)[-1,0]-10,proj(p)[-1,0]+10)
 elif i in (0,4):
  weights[-1]=[1.5,4]
  target[-1,1]=p[-1,1]+12
 elif i in (2,6):
  weights[-1]=[1.5,.3]
 else: weights[-1]=[1.6,.5]
 if i==2 and k=='F6':weights[-1]=[2.5,1.4];target[-1,1]=p[-1,1]-14
 reg=12 if k.startswith('F') else 31
 smooth=reg*1.75
 def residual(d):
  q=chain(d)
  return np.concatenate([((proj(q)[1:]-target)*weights).ravel(),(reg*(d-ref)).ravel(),(smooth*np.diff(d-ref,axis=0)).ravel(),(.24*(q[1:]-p[1:])).ravel(),100*np.minimum(d[:,1]-.17,0)])
 def norm(d):return d/np.linalg.norm(d,axis=1)[:,None]
 for _ in range(15):
  r=residual(unit)
  jac=np.column_stack([(residual(norm(unit+e.reshape(16,3)*1e-5))-r)/1e-5 for e in np.eye(48)])
  step=np.linalg.solve(jac.T@jac+np.eye(48)*10,-jac.T@r).reshape(16,3)
  for rate in (1,.5,.25,.125,.0625):
   cand=norm(unit+rate*step)
   if min(cand[:,1])>.115 and np.linalg.norm(residual(cand))<np.linalg.norm(r):unit=cand;break
  else:break
 return chain(unit)
poses={};checks=[]
for i,v in enumerate(vs):
 poses[v]={}
 for k,c in data['chains'].items():
  p=np.array(c['xyz']);r=[x for x in old if x['view']==v and x['lock']==k]
  a=np.array([[float(x['artX']),float(x['artY'])] for x in r])
  q=p
  if (k in ('B5','B6') and i in (0,4)) or (i in (2,6) and k in ('F1','F6')) or (k.startswith('B') and i in (1,2,6)):q=fit(p,a,i,k)
  ds=np.diff(q,axis=0);gap=max(abs(np.linalg.norm(ds,axis=1)-c['lengths']))
  assert gap<1e-8 and (q[0]==p[0]).all() and min(ds[:,1])>0
  poses[v][k]=q.tolist()
  checks.append([v,k,gap,np.max(np.linalg.norm(q-p,axis=1)),np.max(np.degrees(np.arccos(np.clip(np.sum(ds*np.diff(p,axis=0),axis=1)/np.array(c['lengths'])**2,-1,1))))])
write('fixed','view lock maxLengthError maxMove maxRotationDeg',checks)
json.dump(poses,open('poses.json','w'),indent=1)




