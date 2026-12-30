import csv,gzip,sys,json,hashlib,struct
from math import *
from pathlib import Path
from statistics import mean
from collections import defaultdict
d=Path(sys.argv[1]);s=d/'hair-skeleton-v24';b=d/'base-body-v1/motion-v5'
def rows(n):return list(csv.DictReader(open(n+'.csv')))
def out(n,h):
 w=csv.writer(open(n+'.csv','w',newline=''),lineterminator='\n');w.writerow(h.split());return w
def key(r):return (r['pose'],r['view'],r['lock'])
views='front left45 left90 left135 back right135 right90 right45'.split()
sh=rows('shape');length=rows('lengths');re=rows('relations');it=rows('intervals')
assert len(set(map(key,sh)))==len(sh)==len(length)==18432 and len(re)==129024 and len(it)==19584
print('missing',sum(int(r['missingRows']) for r in sh),'gaps',sum(int(r['rearPixels']) for r in rows('spaces')))
print('peak',max(float(r['maxErrorPx']) for r in length))
mm={r['bone']:float(r['rest_mm']) for r in csv.DictReader(open(s/'length-check.csv'))}
xyz=defaultdict(list);err=0;xyzerr=0;count=0
with gzip.open('bones.csv.gz','rt') as f:
 for r in csv.DictReader(f):
  j=int(r['node']);k=r['bone'];v=r['view'];a=views.index(v)*pi/4
  p=tuple(float(r[x]) for x in ('x','y','z'));x,y,z=p
  assert hypot(592+x*cos(a)-z*sin(a)-float(r['screenX']),y-float(r['screenY']))<.0001
  if j:
   assert prev==(r['pose'],v,k,j-1)
   err=max(err,abs(dist(p,last)*1690/1432-mm[f'{k}_{j:02}']));count+=1
  prev=(r['pose'],v,k,j);last=p
  xyz[r['pose'],k,j].append(p)
assert count==294912
print('mm',err)
cross=out('directions','pose bone rootSpan3D maxSpan3D tipSpan3D')
poses=list(dict.fromkeys(r['pose'] for r in sh))
for name in poses:
 for k in sorted(set(r['bone'] for r in length[:24])):
  gaps=[]
  for j in range(17):
   a=xyz[name,k,j];assert len(a)==8;gaps.append(max(dist(p,q) for u,p in enumerate(a) for q in a[:u]))
  cross.writerow([name,k,*[round(g,5) for g in (gaps[0],max(gaps),gaps[-1])]])
del cross
print('cross',max(rows('directions'),key=lambda r:float(r['maxSpan3D'])))
print('landmarks',[(a,min(float(r['gap3D']) for r in re if r['landmark']==a)) for a in ['Head','Ear.R','Ear.L','Neck','Shoulder.R','Shoulder.L']])
for mark in ('Ear.R','Shoulder.R'):print(min([r for r in re if r['landmark']==mark],key=lambda r:float(r['gap3D'])))
print('hidden',sum(int(r['visible'])==0 for r in sh))
for k in ('meanCenterError','meanWidthError','depthConflictPairs'):print(max(sh,key=lambda r:float(r[k])))
summary=out('summary','motion poses images meanCenter peakMeanCenter meanWidth peakTipStep peakStep2 hidden reversed')
for m in ('wave','explain','bow','shift','turn','mouth'):
 a=[r for r in sh if r['pose'].startswith(m)];t=[r for r in it if r['start'].startswith(m)]
 line=[m,len(a)//192,len(a)//24,round(mean(float(r['meanCenterError']) for r in a),2),max(float(r['meanCenterError']) for r in a),round(mean(float(r['meanWidthError']) for r in a),2),*[max(float(r[k]) for r in t) for k in ('maxStep3D','maxSecondDiff3D')],sum(int(r['visible'])==0 for r in a),sum(int(r['depthConflictPairs']) for r in a)]
 print(line);summary.writerow(line)
w=out('manifest','pose seconds view path sha256')
for pose in poses:
 for view in views:
  for z in ['art','bones']:
   p=Path(z)/(pose+'-'+view+'.png');data=p.read_bytes();assert struct.unpack('>II',data[16:24])==(1184,1586) and data[-8:-4]==b'IEND'
   w.writerow([pose,round(int(pose.split('-')[1])/30,6),view,p.as_posix(),hashlib.sha256(data).hexdigest()])
del summary,w
