import csv,json,math,cmath,sys
from pathlib import Path
def dump(file,data):
 Path(file).write_text(json.dumps(data,ensure_ascii=False,separators=(',',':'))+'\n',encoding='utf8')
s=Path(sys.argv[1])
bones=list(csv.DictReader((s/'bones.csv').open()))
scale=1442/1521
names=Path('names.txt').read_text().split()
inputs={t[0]:t for t in (l.split() for l in open('input.txt'))}
xy={};depth={};slides={}
for id,k,x,y,z,dx,dy in csv.reader(open('track.csv')):
 xy.setdefault(id,{})[k]=complex(float(x),float(y))
 depth.setdefault(id,{})[k]=float(z)
 slides.setdefault(id,{})[k]=complex(float(dx),float(dy))
assert len(xy)==511 and len(bones)==148
tree={'waist':('-','root',0)}
for b in bones:
 a,k=b['parent'],b['child']
 assert a in tree
 tree[k]=(a,b['group'],float(b['widthGuide'])*scale/2 or 4)
cloth={'Rbend':'Rsleeve','Rforearm':'ClothRbend','Rcuff':'ClothRforearm','Redge':'ClothRcuff'}
for k,p in cloth.items():tree['Cloth'+k]=(p,'cloth',tree[k][2])
for k,w in [('EyeR',23),('EyeL',23),('Lips',16),('Nose',5),('Chin',25),('EarR',10),('EarL',10)]:tree[k]=('head','face',w)
for id,row in xy.items():
 for k in cloth:row['Cloth'+k]=row[k]+slides[id][k]
 t=inputs[id]
 def delta(i):return complex(float(t[i]),-float(t[i+2]))*1442/169
 def point(k):return delta(13+3*names.index(k))
 for k in ['Eye.R','Eye.L','Ear.R','Ear.L','Chin']:row[k.replace('.','')]=row['head']+point(k)-point('Head')
 row['Lips']=row['head']-delta(7)*6.35-delta(10)*(5.65+float(t[2])*.48)
 row['Nose']=row['head']-delta(7)*9.52-delta(10)*3.1
frames=list(xy); nodes=[];ctrl={};values={}
def channel(k,arr):
 base=arr[0];span=max(abs(v-base) for v in arr)
 if span<.000003:return [base,0,'-']
 values[k]=[round((v-base)/span,9) for v in arr]
 ctrl[k]=[min(-.01,min(values[k])) if min(values[k])<0 else 0,max(.01,max(values[k])) if max(values[k])>0 else 0]
 return [base,span,k]
angles={}
for k,(p,g,w) in tree.items():
 vec=[r[k]-(r[p] if p!='-' else 0) for r in xy.values()]
 pivot=k in ['waist','seam0','pleat00Band'] or g=='face'
 ang=[0 if pivot else math.degrees(cmath.phase(z)) for z in vec]
 angles[k]=ang
 local=[(v-u+180)%360-180 for v,u in zip(ang,angles.get(p,[0]*511))]
 for i in range(1,511):local[i]+=360*round((local[i-1]-local[i])/360)
 assert max(abs(local[i]-local[i-1]) for i in range(1,511))<100,k
 coords=[v*cmath.exp(-1j*math.radians(u)) for v,u in zip(vec,ang)]
 gain=[float(inputs[id][3]) if k.startswith('Eye') else float(inputs[id][2]) if k=='Lips' else 0 for id in frames]
 nodes.append(dict(name=k,parent=p,group=g,pivot=int(pivot),width=w,
  angle=channel('Turn_'+k,local),x=channel('Span_'+k,[q.real for q in coords]),y=channel('Lift_'+k,[q.imag for q in coords]),shape=channel('Shape_'+k,gain)))
dump('rig.json',dict(size=[1184,1586],scale=scale,nodes=nodes,parameters=ctrl))
with open('build.txt','w') as file:
 for k,m in ctrl.items():print('P',k,*m,file=file)
 for n in nodes:print('N',*list(n.values())[:5],*(i for a in list(n.values())[5:] for i in a),file=file)
Path('motions').mkdir(exist_ok=True)
for m in dict.fromkeys(k.split('-')[0] for k in frames):
 idx=[i for i,id in enumerate(frames) if id.startswith(m+'-')]
 curves=[]
 for k,col in values.items():
  seq=[col[i] for i in idx]
  assert abs(seq[0])+abs(seq[-1])<.00001,(m,k,seq[0],seq[-1])
  seq[0]=seq[-1]=0
  if not any(seq):continue
  seg=[0,0]
  for i,y in enumerate(seq[1:],1):seg.extend([0,round(i/30,9),y])
  curves.append(dict(Target='Parameter',Id='ParamU_'+k,Segments=seg,FadeInTime=0,FadeOutTime=0))
 c,l=len(curves),len(idx)
 dump('motions/'+m+'.motion3.json',dict(Version=3,Meta=dict(Duration=round((l-1)/30,9),Fps=30,Loop=False,AreBeziersRestricted=True,CurveCount=c,TotalSegmentCount=c*(l-1),TotalPointCount=c*l,UserDataCount=0,TotalUserDataSize=0,FadeInTime=0,FadeOutTime=0),Curves=curves,UserData=[]))
 print(m,l,c)
dump('depth.json',dict(points=list(tree)[:149],frames={k:[v[n] for n in list(tree)[:149]] for k,v in depth.items()}))
dump('targets.json',{id:{n:[v.real,v.imag] for n,v in r.items()} for id,r in xy.items()})
print(len(nodes),len(ctrl))
