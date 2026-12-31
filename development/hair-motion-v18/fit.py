import csv,sys,itertools,collections,gzip,math
from pathlib import Path
base=Path('depth.txt')
old=iter(map(float,base.read_text().splitlines())) if base.exists() else None
D={};sgn={}
for k,g in itertools.groupby(csv.DictReader(open('contact.csv')),lambda r:(r['pose'],r['view'],r['bone'])):
 p,v,b=k
 sign=1 if v in ('back','left135','right135','right90') else -1
 if b=='B6' and v.endswith('90'):sign=-sign
 sgn[k]=sign
 g=list(g)
 if len(g)==129:
  def combined(i):
   return {field:max(float(r[field]) for r in g[max(i-1,0):i+2]) for field in ['minus','plus']}
  g=[combined(i) for i in range(0,129,2)]
 a=[]
 for r in g:
  x=float(r['plus' if sign>0 else 'minus'])
  a.append((abs(next(old)) if old else 0)+(x+1.7 if x else 0))
 assert len(a)==65
 D[k]=a
def envelope(a,s):
 n=len(a)
 return [max(0,max(a[j]-s*abs(i-j)**1.45 for j in range(max(0,i-10),min(n,i+11)))) for i in range(n)]
def soften(a):
 b=[a[0]]*2+a+[a[-1]]*2
 return [max(x,(b[i]+4*b[i+1]+6*x+4*b[i+3]+b[i+4])/16) for i,x in enumerate(a)]
if 'ear' in sys.argv:
 import json
 data=json.load(open(Path(sys.argv[1])/'base-body-v1/motion-v5/frames.json'))
 ix=11+3*data['names'].index('Ear.R')
 for line in open('grid.txt'):
  id,v,b,j,y,l,u,z=line.split()
  if v!='left90' or b!='B2':continue
  m,i=('wave',0) if id=='idle' else (id.split('-')[0],int(id[-3:]))
  f=data['out'][m][i];x=f[ix];ey=1529-f[ix+2]*1442/169
  a=D[id,v,b];j=int(j)
  if abs(float(y)-ey)<39:a[j]=max(a[j],float(z)-(x-2.4)*1442/169)
for k,a in D.items():D[k]=soften(soften(envelope(a,2.5)))
for v,b in set(k[1:] for k in D):
 for m in ('turn','bow','wave','shift','explain','mouth'):
  keys=sorted(k for k in D if k[1:]==(v,b) and k[0].startswith(m))
  for j in range(65):
   vals=[D[k][j] for k in keys]
   frames=[int(k[0][-3:]) for k in keys]
   for r in (range(1,len(keys)),range(len(keys)-2,-1,-1)):
    for i in r:
     a=i-r.step;vals[i]=max(vals[i],vals[a]-2*abs(frames[i]-frames[a]))
   vals=soften(soften(vals))
   for k,t in zip(keys,vals):D[k][j]=t
with base.open('w') as f:
 for k,a in D.items():
  for val in a:print(round(val*sgn[k],5),file=f)
print(len(D),max(max(a) for a in D.values()))
