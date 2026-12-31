from pathlib import Path
import csv, sys, statistics as st,collections
D=Path(sys.argv[1])
def read(f):return list(csv.DictReader(open(f,encoding="utf-8-sig")))
old=D/'uniform-imagegen-v8'
a,b=read(old/'images.csv'),read('images.csv')
diff=dict(csv.reader(open('changes.csv')))
def save(f,rows):
 with open(f+'.csv','w',newline='') as o:
  w=csv.DictWriter(o,fieldnames=rows[0],lineterminator='\n');w.writeheader();w.writerows(rows)
assert len(a)==len(b)==3880
for x,y in zip(read(old/'manifest.csv'),read('manifest.csv'),strict=True):
 assert (x['sha256']!=y['sha256'])==(y['id'] in diff)
for x,y in zip(a,b):
 assert x['hem']==y['hem']
 if y['id'] not in diff:assert x['profile']==y['profile']
prior={}
rows=[]
for i in range(0,len(a),5):
 x,y=a[i],b[i]
 code=y['id']
 val=lambda r:float(r['upperDiff'])
 med=st.median(map(val,b[i+1:i+5]))
 key=y['pose'].split('-')[0],y['view']
 if val(x)>=20:
  rows.append(dict(id=code,pose=y['pose'],view=y['view'],changed=int(code in diff),before=val(x),after=val(y),otherMedian=med,shared=int(med>=20),prev=prior.get(key,''),hem=y['hem'],markers=y['matched']))
 prior[key]=y['pose']
assert len(rows)==95
save('priority',rows)
for group in [lambda r:r['changed'],lambda r:r['changed'] and r['view']=='right90',lambda r:r['changed'] and r['view']!='right90',lambda r:not r['changed']]:
 t=list(filter(group,rows))
 print(len(t),st.mean(r['before'] for r in t),st.mean(r['after'] for r in t),max(r['after'] for r in t),sum(r['shared'] for r in t))
print(sorted((r for r in rows if not r['changed']),key=lambda r:-r['after'])[:3])
print([r for r in rows if r['id'] in ['1311','591','631','2711']])
print('issues',sum(bool(r['flags']) for r in b),'matches',sum(int(r['matched']) for r in b))
print('width',max(abs(int(r['width'])) for r in read('steps.csv') if r['part']=='shirt'))
print('belt',[r for r in read('belts.csv') if int(r['gold'])<10])
print('changed',collections.Counter((r['view'],r['pose'].split('-')[0]) for r in rows if r['changed']))
