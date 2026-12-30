from pathlib import Path
import math,csv,statistics
names=Path('names.txt').read_text().split()
raw={a[0]:list(map(float,a[13:])) for a in map(str.split,open('input.txt'))}
xyz={(r['pose'],r['view'],r['point']):tuple(float(r[c]) for c in 'xyz') for r in csv.DictReader(open('xyz.csv'))}
def add(a,b):return tuple(x+y for x,y in zip(a,b))
def sub(a,b):return tuple(x-y for x,y in zip(a,b))
def mul(a,k):return tuple(x*k for x in a)
def dot(a,b):return sum(x*y for x,y in zip(a,b))
def move(k,j):
 i=3*names.index(j)
 x,y,z=sub(raw[k][i:i+3],raw['wave-000'][i:i+3])
 return mul((x,-z,-y),9)
def guide(k,v,j,target):
 p=xyz[k,v,j]
 e=sub(add(xyz['mouth-009',v,j],move(k,target)),p)
 b,w=[xyz[k,v,h] for h in ('Relbow','Rwrist')]
 axis=mul(sub(w,b),1/math.dist(b,w))
 goals=[add(xyz['mouth-009',v,h],move(k,t)) for h,t in [('Relbow','Elbow.R'),('Rwrist','Wrist.R')]]
 excess=math.dist(*goals)-math.dist(b,w)
 lateral=.75*(1-math.exp(-(math.hypot(*e)/6)**2))
 slide=(1-lateral)*(1-math.exp(-(excess/8)**2))*.72
 return add(mul(e,lateral),mul(axis,dot(e,axis)*slide))
rows=[]
for r in csv.DictReader(open('sleeve.csv')):
 k,v=r['pose'],r['view']
 b,w,e=[xyz[k,v,j] for j in ['Relbow','Rwrist','Redge']]
 db,dw=guide(k,v,'Relbow','Elbow.R'),guide(k,v,'Rwrist','Wrist.R')
 end=add(e,dw)
 axis=sub(end,add(b,db))
 length=math.hypot(*axis)
 axis=mul(axis,1/length)
 along=dot(sub(end,w),axis)
 lateral=math.hypot(*sub(sub(end,w),mul(axis,along)))
 cuff=.19*math.dist(b,e)
 assert 0<along<cuff and lateral<2.55*9
 rows.append([k,v,round(length,4),round(cuff,4),round(along,4),round(lateral,4)])
assert len(rows)==248
with open('fit.csv','w',newline='') as f:
 writer=csv.writer(f,lineterminator='\n')
 writer.writerow('pose view sleeveSpan cuffLength wristInset wristRadialDistance'.split())
 writer.writerows(rows)
for c in list(zip(*rows))[2:]:print(min(c),max(c))
