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
 goal=art[-1].copy()
 front=k.startswith('F')
 if not front:goal[1]=min(goal[1],p[-1,1]+6)
 yy=np.arange(np.ceil(p[0,1]),goal[1]+1)
 xx=np.array([profiles[vs[i],k].get(y,goal[0]) for y in yy])
 reg=10 if front else 14
 def residual(d):
  q=chain(d);a=proj(q)
  return np.concatenate([(a[-1]-goal)*[3,3],(reg*(d-ref)).ravel(),(3*reg*np.diff(d-ref,axis=0)).ravel(),(.20*(q[1:]-p[1:])).ravel(),100*np.minimum(d[:,1]-.17,0),.65*(np.interp(yy,a[:,1],a[:,0])-xx),4*np.maximum(abs(q[:,0]-p[:,0])-9,0),6*np.maximum(abs(q[:,2]-p[:,2])-(12 if front else 5),0)])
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
baseline=json.load(open('../hair-skeleton-v2/poses.json'))
profiles={(v,k):{} for v in vs for k in data['chains']}
for row in csv.DictReader(open('../hair-model-v60/audit-v60/profiles.csv')):
 profiles[row['view'],row['id']][int(row['y'])]=(int(row['left'])+int(row['right']))/2
poses={};checks=[]
for i,v in enumerate(vs):
 poses[v]={}
 for k,c in data['chains'].items():
  p=np.array(baseline[v][k]);r=[x for x in old if x['view']==v and x['lock']==k]
  a=np.array([[float(x['artX']),float(x['artY'])] for x in r])
  q=p
  if (k in ('B5','B6') and i in (0,4)) or (i in (2,6) and k in ('F1','F6')):q=fit(p,a,i,k)
  ds=np.diff(q,axis=0);gap=max(abs(np.linalg.norm(ds,axis=1)-c['lengths']))
  assert gap<1e-8 and (q[0]==p[0]).all() and min(ds[:,1])>0
  poses[v][k]=q.tolist()
  checks.append([v,k,gap,np.max(np.linalg.norm(q-p,axis=1)),np.max(np.degrees(np.arccos(np.clip(np.sum(ds*np.diff(p,axis=0),axis=1)/np.array(c['lengths'])**2,-1,1))))])
write('fixed','view lock maxLengthError maxMove maxRotationDeg',checks)
json.dump(poses,open('poses.json','w',newline='\n'),indent=1)
