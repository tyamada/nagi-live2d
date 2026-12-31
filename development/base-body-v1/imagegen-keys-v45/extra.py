from manifest import *
import tempfile,subprocess,math
root=Path.cwd()
keys={(r['pose'],r['view']):r['file'] for r in read('manifest.csv')}
out=[]
for v,l,h in [('left45',60,69),('right90',13,26)]:
 with tempfile.TemporaryDirectory() as temp:
  path=Path(temp)
  items=[]
  for f in range(l,h+1):
   name=f'wave-{f:03}'
   file=keys.get((name,v),f'between/{name}-{v}.png')
   p=(K/file if file.startswith('../') else root/file).resolve()
   items.append(dict(pose=name,view=v,file=p.as_posix(),sha256=sha(p)))
  with open(path/'manifest.csv','w',newline='') as file:
   w=csv.DictWriter(file,fieldnames=items[0]);w.writeheader();w.writerows(items)
  for cls in ['Inspect','Bands','Detail']:
   subprocess.run(['java','-cp',str(root),cls,str(K),'single'],cwd=temp,check=True)
  data=[read(path/(n+'.csv')) for n in ('raw','bands','regions')]
  last=None
  for row,r,b,d in zip(items,*data):
   x=dict(pose=r['pose'],view=v,sha256=row['sha256'],kind='key' if (r['pose'],v) in keys else 'between',ratio=round(320/int(r['neckMin']),2))
   for q in (r,b,d):x.update({k:t for k,t in q.items() if not k.endswith('Delta')})
   dots=[list(map(float,p.split(':'))) for p in r['dots'].split('|') if p]
   for k,lo,hi in [('shoulder',54,83),('elbow',92,125),('wristOrHip',129,169),('knee',197,245),('ankle',275,300)]:
    x[k]=sum(lo<=y<=hi and max(w,t)<=11 for _,y,n,w,t,a in dots)
   for side in 'RL':
    for k,i,j in [('thigh','hip','knee'),('shin','knee','ankle')]:
     x[k+side]=int(b[j+side])-int(b[i+side]) if b[i+side] and b[j+side] else ''
   for key in ('head','arm','leg'):x[key+'Delta']=r[key+'Delta']
   out.append(x)
save('extra',out)
