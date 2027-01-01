from validate import *
import sys
base=dict(waist='Pelvis',shirtHem='Pelvis',tuck='Lumbar',chest='Chest',neck='Neck',head='Head',collar='Neck',knot='Chest')
for side in 'RL':
 for k in ['shoulder','elbow','wrist','ankle','knee','hip']:
  base[side+k]=k.title()+'.'+side
rr=[]
for row in csv.reader(open(Path(sys.argv[1])/'uniform-skeleton-v16/combined/coordinates.csv')):
 v,k=row[:2]
 if v in views and k in base:
  x,y,z=map(float,row[2:5])
  d=[a-b for a,b in zip((x/9,-z/9,(1525-y)/9),xyz(T[0],base[k]))]
  rr.append(dict(view=v,part=k,body=base[k],dx=d[0],dy=d[1],dz=d[2]))
assert len(rr)==8*len(base)
put('rest.csv',rr)
for k in ['Head','Pelvis','Chest','Neck']:
 a=[(xyz(r,k)[0],r[0]) for r in T if r[0].startswith('shift')]
 print(k,min(a),max(a))
for k in set(t['scope'] for t in key):
 print(k,[st.median(float(t[s]) for t in key if t['scope']==k) for s in ['iou20','iou21']])
print('bone',max(float(r['boneError'] or 0) for r in rows))
