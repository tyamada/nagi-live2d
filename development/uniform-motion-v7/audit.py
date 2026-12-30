from pathlib import Path
import json,csv,sys,math,collections,statistics,hashlib
src=Path(sys.argv[1])
views='front left45 left90 left135 back right135 right90 right45'.split()
names=['あいさつ','説明','お礼','左右の重心移動','顔の左右往復','口の開閉']
keys={}
for r in csv.DictReader((src/'manifest.csv').open()):
 if r['view']=='front':keys.setdefault(r['pose'].split('-')[0],[]).append(r['pose'])
assert sum(map(len,keys.values()))==96
Path('index.html').write_text(Path('viewer.txt').read_text(encoding='utf8').replace('KEYS',json.dumps(keys)).replace('VIEWS',json.dumps(views)),encoding='utf8')
def join(tag,header,expect):
 a=[]
 for view in views:
  for row in csv.reader(open(view+'-'+tag+'.csv')):
   assert len(row)==len(header.split(',')) and row[1]==view
   a.append(row)
 if expect:assert len(a)==expect
 with open(tag+'.csv','w',newline='') as fp:
  w=csv.writer(fp,lineterminator='\n');w.writerow(header.split(','));w.writerows(a)
 return a
steps=join('steps','pose,view,maxLengthError,maxGap,hem,step3D,fastest,deltaStep3D,peakChange,maxIdleOffset',4088)
assert max(float(r[2]) for r in steps)<1e-6 and max(float(r[3]) for r in steps)<1e-5
assert all(float(r[4])==140 for r in steps)
parts=join('parts','pose,view,part,x,y,width,height,nearMinCm,nearMaxCm,area,visible,priorOverlap',3072)
assert all(0<int(r[10])<=int(r[9]) for r in parts)
checks=join('check','pose,view,centersOutside2px,maxBodyDisplacementDifference,point',768)
issues=join('issues','pose,view,bone,outsideSamples',None)
xyz=join('xyz','pose,view,point,x,y,z,imageX,imageY,depth',114432)
print('issues',collections.Counter((r[1],r[2],r[3]) for r in issues),'outside',sum(int(r[2]) for r in checks))
xyzMap={(r[0],r[1],r[2]):tuple(map(float,r[3:6])) for r in xyz}
print('cross-view max',max((math.dist(v,xyzMap[k,'front',j]),j) for (k,w,j),v in xyzMap.items()))
table=[]
with open('intervals.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('motion view start end maxStep node frame maxDelta node frame'.split())
 for title,(name,poses) in zip(names,keys.items()):
  a=[r for r in steps if r[0].startswith(name+'-')]
  c=[r for r in checks if r[0].startswith(name+'-')]
  last=len(a)//8-1
  for v in views:
   t=[r for r in a if r[1]==v]
   assert float(t[0][-1])<1e-5 and float(t[-1][-1])<1e-5
   start=0
   for end in [int(k.split('-')[1]) for k in poses]+[last]:
    z=t[start+1:end+1]
    if not z:continue
    h=max(z,key=lambda x:float(x[5]));j=max(z,key=lambda x:float(x[7]))
    w.writerow([name,v,start,end,h[5],h[6],h[0],j[7],j[8],j[0]])
    start=end
  h=max(a,key=lambda x:float(x[5]));j=max(a,key=lambda x:float(x[7]));u=max(c,key=lambda x:float(x[3]))
  table.append(f'|{title}|{len(poses)}|{len(poses)*8}|{float(h[5]):.2f} ({h[0]})|{float(j[7]):.2f} ({j[0]})|{u[3]} ({u[0]} / {u[1]} / {u[4]})|')
print(*table,sep='\n')
Path('report.txt').write_text('\n'.join(table),encoding='utf8')
with open('manifest.csv','w',newline='') as fp:
 w=csv.writer(fp,lineterminator='\n');w.writerow(['pose','seconds','view','file','sha256'])
 for poses in keys.values():
  for k in poses:
   for v in views:
    for kind,ext in [('art','png'),('parts','jpg'),('bones','jpg')]:
     path=Path(kind)/(k+'-'+v+'.'+ext)
     w.writerow([k,round(int(k.split('-')[1])/30,6),v,path.as_posix(),hashlib.sha256(path.read_bytes()).hexdigest()])
