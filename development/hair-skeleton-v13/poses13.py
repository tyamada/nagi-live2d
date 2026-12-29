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
baseline=json.load(open('../hair-skeleton-v12/poses.json'))
profiles={(v,k):{} for v in vs for k in data['chains']}
hidden={k:set() for k in profiles}
for row in csv.DictReader(open('../hair-model-v60/audit-v60/profiles.csv')):
 if not int(row['fullWidth']):hidden[row['view'],row['id']].add(int(row['y']))
 profiles[row['view'],row['id']][int(row['y'])]=(int(row['left'])+int(row['right']))/2
poses={};checks=[]
for i,v in enumerate(vs):
 poses[v]={}
 for k in sorted(data['chains'],key=lambda k:k=='B9'):
  c=data['chains'][k]
  p=np.array(baseline[v][k]);r=[x for x in old if x['view']==v and x['lock']==k]
  if i in (2,6) and k.startswith('B'):
   label='B'+str(11-int(k[1:]))
   r=[x for x in old if x['view']==v and x['lock']==label]
  else:label=k
  a=np.array([[float(x['artX']),float(x['artY'])] for x in r])
  q=p
  ds=np.diff(q,axis=0);gap=max(abs(np.linalg.norm(ds,axis=1)-c['lengths']))
  assert gap<1e-8 and (q[0]==p[0]).all() and min(ds[:,1])>0
  poses[v][k]=q.tolist()
  checks.append([v,k,gap,np.max(np.linalg.norm(q-p,axis=1)),np.max(np.degrees(np.arccos(np.clip(np.sum(ds*np.diff(p,axis=0),axis=1)/np.array(c['lengths'])**2,-1,1))))])
write('fixed','view lock maxLengthError maxMove maxRotationDeg',checks)
json.dump(poses,open('poses.json','w',newline='\n'),indent=1)