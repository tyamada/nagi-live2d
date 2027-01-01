from pathlib import Path
import csv,math,json,hashlib,base64,sys
D=Path(sys.argv[1])
S=D/'trio-temple-skeleton-v14'
A=D/'trio-temple-imagegen-v5'
def read(p):return list(csv.DictReader(p.open(encoding='utf-8-sig')))
def write(n,head,rows):
 with open(n+'.csv','w',newline='') as f:
  w=csv.writer(f);w.writerow(head.split());w.writerows(rows)
def rot(p,a):
 c,s=math.cos(a),math.sin(a)
 return [c*p[0]-s*p[1],s*p[0]+c*p[1]]
def sub(p,q):return [x-y for x,y in zip(p,q)]
def mix(p,q,t):return [x*(1-t)+y*t for x,y in zip(p,q)]
def pt(r):return [221+float(r['x']),38-float(r['y'])]
v=read(S/'vertices.csv')
b=read(S/'poses.csv')
yaw=read(S/'motion.csv')
assert len(v)==6596 and len(b)==3298
rig=dict(format='NagiTempleRig-1',fps=30,origin=[221,38],yaw=[float(r['degrees']) for r in yaw],parts={},turn=[[float(r['screenX']),float(r['screenY'])] for r in read(S/'subframes.csv')])
checks=[]
for k,h in enumerate(['T1','T2']):
 keys=[]
 rig['parts'][h]=dict(parent='HeadAnchor',order=['root','rotation','warp3x4','edgeDelta'],keys=keys)
 for f in range(97):
  i=(k*97+f)*34
  raw=[pt(r) for r in v[i:i+34]]
  assert all(r['strand']==h and int(r['frame'])==f and int(r['index'])==j for j,r in enumerate(v[i:i+34]))
  bone=pt(b[i//2])
  mid=[mix(p,q,.5) for p,q in zip(raw[::2],raw[1::2])]
  target=[]
  flips=0
  for j,(x,y) in enumerate(mid):
   dx=raw[2*j+1][0]-raw[2*j][0]
   flips+=dx*(-1 if k==0 else 1)<0
   w=max(.05,abs(dx))
   l,r=sorted(raw[j*2:j*2+2])
   kY=min(1,max(0,(w-.15)/1.5))
   target.extend([[x-w/2,y+(l[1]-y)*kY],[x+w/2,y+(r[1]-y)*kY]])
  root=mid[0]
  d=sub(mid[-1],root)
  a=math.atan2(-d[0],d[1])
  local=[rot(sub(p,root),-a) for p in target]
  grid=[mix(local[j],local[j+1],c/3) for j in range(0,34,8) for c in range(4)]
  simple=[mix(grid[(j//4)*4+u],grid[min(4,j//4+1)*4+u],(j%4)/4) for j in range(17) for u in [0,3]]
  delta=[sub(x,y) for x,y in zip(local,simple)]
  err=max(math.dist(p,q) for j in range(17) for p,q in zip(sorted(raw[j*2:j*2+2]),target[j*2:j*2+2]))
  keys.append([sub(bone,rig['origin']),sub(root,bone),a,grid,delta])
  checks.append([h,f,flips,math.degrees(a),max(math.hypot(*p) for p in delta),err,min(target[j+1][0]-target[j][0] for j in range(0,34,2))])
write('frames','strand frame reversedRows rotationDeg gridOnlyMaxError edgeMaxError minWidth',checks)
print('flips',[(h,[r[1] for r in checks if r[0]==h and r[2]]) for h in rig['parts']])
print('max',*[max(r[j] for r in checks) for j in (4,5)])
def trim(v):
 if isinstance(v,float):return round(v,9)
 if isinstance(v,list):return list(map(trim,v))
 if isinstance(v,dict):return {k:trim(q) for k,q in v.items()}
 return v
data=json.dumps(trim(rig),separators=(',',':'))
Path('rig.json').write_text(data)
art={}
for r in read(A/'manifest.csv'):
 if int(r['id']) in range(1,8):continue
 p=(A/r['file']).read_bytes()
 assert hashlib.sha256(p).hexdigest()==r['sha256']
 art[0 if r['pose']=='idle' else int(r['pose'][-3:])]='data:image/png;base64,'+base64.b64encode(p).decode()
assert len(art)==9
Path('preview.html').write_text(Path('template.html').read_text(encoding='utf-8-sig').replace('/*DATA*/',data).replace('/*ART*/',json.dumps(art)).replace('/*ENGINE*/',Path('rig.js').read_text(encoding='utf-8-sig')),encoding='utf8')
