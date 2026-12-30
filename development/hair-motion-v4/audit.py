from pathlib import Path
import sys
exec(Path('motion.py').read_text(encoding='utf-8-sig').split("tab=writer")[0])
log=writer('continuous','motion frame view bone tipStep maxNodeStep tipSecondDiff lengthError rootStep')
peak=0
for m,seq in frames['out'].items():
 for v in views:
  for k in keys:
   prev=delta=None
   for i,f in enumerate(seq):
    p=run(seq,i,k,v);a=rest[v][k]
    if i==0:assert max(dist(u,w) for u,w in zip(p,a))<1e-7
    gap=max(abs(dist(u,w)-l) for u,w,l in zip(p,p[1:],lens[k]['lengths']))
    assert gap<1e-7
    if prev:
     u=sub(p[-1],prev[-1]);e=dist(delta,u) if delta else 0;step=max(dist(z,w) for z,w in zip(p,prev))
     log.writerow([m,i,v,k,round(hypot(*u),5),round(step,5),round(e,5),gap,dist(p[0],prev[0])])
     delta=u
    prev=p
    if i==len(seq)-1:peak=max(peak,max(dist(x,y) for x,y in zip(p,a)))
print('end residual',peak)
del log
z=read(Path('continuous.csv'))
for key in ['tipStep','maxNodeStep','tipSecondDiff']:print(max(z,key=lambda r:float(r[key])))
registered={(r['pose'],r['view'],r['joint']):(float(r['x']),float(r['y'])) for r in read(b/'projection.csv')}
anchors='Head Crown Ear.R Ear.L Neck Shoulder.R Shoulder.L'.split()
errs=[]
for row in manifest:
 name=row['pose'];m,i=name.split('-');f=frames['out'][m][int(i)];v=row['view'];a=views.index(v)*pi/4
 for k in anchors:
  x,y,z=joint(f,k);errs.append(dist((592+x*cos(a)-z*sin(a),y),registered[name,v,k]))
print('joint verification',len(errs),max(errs))
for k in anchors:
 r=min((r for r in read(Path('relations.csv')) if r['landmark']==k),key=lambda r:float(r['gap3D']));print(r['landmark'],r['pose'],r['view'],r['lock'],r['gap3D'])
sh=read(Path('shape.csv'));print('outside',sum(int(r['boneInside'])==0 for r in sh))
q=writer('changes','start end view lock frames areaChange visibleChange lengthChange widthErrorChange')
sh.sort(key=lambda r:(r["pose"],r["view"],r["lock"]))
for i,r in enumerate(sh):
 if i<192:continue
 t=sh[i-192]
 if r['pose'].split('-')[0]!=t['pose'].split('-')[0]:continue
 assert t['view']==r['view'] and t['lock']==r['lock']
 q.writerow([t['pose'],r['pose'],r['view'],r['lock'],int(r['pose'][-3:])-int(t['pose'][-3:]),*[round(float(r[j])-float(t[j]),4) for j in ['area','visible','projectedLength','meanWidthError']]])
del q
q=read(Path('changes.csv'));print(len(q));print(max(q,key=lambda r:abs(float(r['visibleChange']))/int(r['frames'])))
