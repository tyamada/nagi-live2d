import csv,hashlib,math,statistics as st
from pathlib import Path
def read(name):
 return list(csv.DictReader(open(name+'.csv',encoding='utf-8-sig')))
src=read('refs');runs=read('runs')
def digest(p):return hashlib.sha256(Path(p).read_bytes()).hexdigest()
# Visually picked apex of the ear on the same side. Omitted if hidden.
ears=[((90,256),(354,256)),(None,(316,249)),(None,(246,253)),(None,(103,245)),((358,255),(84,254)),((316,242),None),((183,238),None),((116,253),None),((86,251),(346,246)),(None,(311,243)),(None,(314,245)),((87,249),(346,244)),((91,245),(354,242)),((104,239),(364,247)),((126,238),None),((101,241),(355,246))]
angles=[0,-45,-90,-135,180,135,90,45,-12,-31,-31.2,-15,0,16,31,13]
metrics={}
with open('manifest.csv','w',newline='') as mf,open('shapes.csv','w',newline='') as sf:
 m=csv.writer(mf);m.writerow(['id','pose','view','nominalAngle','file','sheet','row','column','sha256','bodyV47','fringeV22'])
 s=csv.writer(sf);s.writerow('id,pose,view,lock,visible,area,rootX,rootY,midX,midY,tipX,tipY,height,arc2D,maxWidth,curveX,earX,earY,tipDxEar,tipDyEar'.split(','))
 for i,x in enumerate(src):
  f='art/'+x['pose']+'-'+x['view']+'.png'
  m.writerow([i,x['pose'],x['view'],angles[i],f,'idle.png' if i<8 else 'turn.png',i%8//4,i%4,digest(f),x['base'],x['fringe']])
  for n,t in enumerate(['T1','T2']):
   r=[z for z in runs if int(z['id'])==i and z['hair']==t];e=ears[i][n];key=[i,x['pose'],x['view'],t]
   if not r:s.writerow(key+[0,0]+['']*14);continue
   y=[int(z['y']) for z in r];assert len(y)==y[-1]-y[0]+1
   mid=[(int(z['left'])+int(z['right']))/2 for z in r]
   def center(j):return st.mean(mid[max(0,j-2):j+3])
   p=[(center(j),y[j]) for j in range(0,len(y)-1,4)]+[(center(len(y)-1),y[-1])]
   start,end=p[0],p[-1];w=max(int(z['count']) for z in r)
   curve=center(len(y)//2)-(start[0]+end[0])/2
   a=sum(int(z['count']) for z in r);length=sum(math.dist(u,v) for u,v in zip(p,p[1:]))
   metrics[i,t]=(start,end,w,length,a)
   s.writerow(key+[1,a]+[round(k,2) for k in [*start,center(len(y)//2),y[len(y)//2],*end,len(y),length,w,curve]]+([*e,round(end[0]-e[0],2),end[1]-e[1]] if e else ['']*4))
with open('intervals.csv','w',newline='') as fp:
 w=csv.writer(fp);w.writerow(['from','to','lock','frames','rootDistance','tipDistance','tipPerFrame','deltaWidth','deltaArc','deltaArea'])
 for i in range(8,15):
  for t in ['T1','T2']:
   a,b=metrics[i,t],metrics[i+1,t];dt=int(src[i+1]['pose'][-3:])-int(src[i]['pose'][-3:])
   z=math.dist(a[1],b[1]);w.writerow([src[i]['pose'],src[i+1]['pose'],t,dt]+[round(k,3) for k in (math.dist(a[0],b[0]),z,z/dt,b[2]-a[2],b[3]-a[3],b[4]-a[4])])
assert len(metrics)==28 and len(set(x['sha256'] for x in read('manifest')))==16
