"""Body v5 space: centimetres, X right on screen, Y away from viewer, Z up."""
from pathlib import Path
import csv,json,math,sys,gzip,itertools,struct,bisect,collections,hashlib
from math import dist,hypot
K=1442/169
H=1432/169
views='front left45 left90 left135 back right135 right90 right45'.split()
def read(p):
 with p.open(encoding='utf-8-sig') as f:return list(csv.DictReader(f))
def js(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def save(path,x):Path(path).write_bytes((json.dumps(x,ensure_ascii=False,indent=1)+'\n').encode('utf8'))
def table(name,rows):
 with open(name+'.csv','w',newline='',encoding='utf8') as f:
  w=csv.DictWriter(f,rows[0],lineterminator='\n');w.writeheader()
  for row in rows:w.writerow({k:round(v,9) if isinstance(v,float) else v for k,v in row.items()})
def add(a,b):return a[0]+b[0],a[1]+b[1],a[2]+b[2]
def sub(a,b):return a[0]-b[0],a[1]-b[1],a[2]-b[2]
def mul(a,t):return a[0]*t,a[1]*t,a[2]*t
def unit(a):return mul(a,1/hypot(*a))
def dot(a,b):return a[0]*b[0]+a[1]*b[1]+a[2]*b[2]
def local(a,f):return dot(a,f[2:5]),dot(a,f[5:8]),dot(a,f[8:11])
def world(a,f):return tuple(a[0]*f[j]+a[1]*f[j+3]+a[2]*f[j+6] for j in (2,3,4))
def haircm(a,head):
 # motion-v17 translates the pivot in body pixels, but lengths use the Blender v24 unit.
 return ((a[0]-head[0]*K)/H,(-a[2]-head[1]*K)/H,(1529-a[1]-head[2]*K)/H)
def hairpx(p,head):
 x,y,z=add(mul(sub(p,head),H),mul(head,K));return x,1529-z,-y
def slope(x,y,z,s,t):
 a=(y-x)/s;b=(z-y)/t
 return 0 if a*b<=0 else 3*(s+t)/((s+2*t)/a+(2*s+t)/b)
def curves(track):
 # Monotone cubic slopes in head-local space; zero tangent at rest.
 keys=sorted(track);m={}
 for j,k in enumerate(keys):
  if j==0 or j==len(keys)-1:m[k]=[(0,0,0)]*16;continue
  a,b=keys[j-1],keys[j+1]
  m[k]=[tuple(slope(x,y,z,k-a,b-k) for x,y,z in zip(u,v,w)) for u,v,w in zip(track[a],track[k],track[b])]
 def at(i):
  if i in track:return track[i]
  j=bisect.bisect(keys,i);a,b=keys[j-1:j+1];h=b-a;t=(i-a)/h
  u=t*t*(3-2*t);v=h*t*(1-t)**2;w=-h*t*t*(1-t)
  return [add(add(mul(x,1-u),mul(y,u)),add(mul(s,v),mul(r,w))) for x,y,s,r in zip(track[a],track[b],m[a],m[b])]
 return at
def main(d):
 base=d/'base-body-v1';source=js(base/'motion-v5/frames.json');sk=js(base/'skeleton-v5/skeleton.json')['j']
 names=source['names'];motions=source['out']
 ids={'idle':motions['wave'][0]}
 for m,seq in motions.items():
  for i,f in enumerate(seq):ids[f'{m}-{i:03}']=f
 bodies={k:{n:tuple(f[i:i+3]) for n,i in zip(names,range(11,len(f),3))} for k,f in ids.items()}
 assert len(ids)==512 and all(len(p)==91 for p in bodies.values())
 b0=bodies['idle']
 assert max(dist(b0[k],sk[k]['p']) for k in names)<1e-6
 cloth=read(d/'uniform-skeleton-v16/bones.csv')
 links={r['joint']:r['bodyPoint'] for r in read(d/'uniform-motion-v16/joints.csv')}
 assert len(links)==20 and links['waist']=='Pelvis'
 hair=js(d/'hair-skeleton-v1/skeleton.json')['chains']
 rest=js(d/'hair-skeleton-v24/poses.json')
 art={(r['view'],r['bone']):r['art'] for r in read(d/'hair-skeleton-v24/binding.csv')}
 tags=collections.defaultdict(dict)
 with gzip.open(d/'hair-motion-v17/bones.csv.gz','rt') as g:
  for (k,v,n),rows in itertools.groupby(csv.DictReader(g),lambda r:(r['pose'],r['view'],r['bone'])):
   pts=list(rows);assert [int(r['node']) for r in pts]==list(range(17)) and pts[0]['art']==art[v,n]
   tags[v,n][k]=[tuple(float(r[c]) for c in 'xyz') for r in pts]
 assert sum(map(len,tags.values()))==21264
 layout=[];edges=[]
 def insert(name,parent,length,group):
  if parent:edges.append([parent,name,length,group])
  layout.append(name)
 for n in names:
  r=sk[n];insert('B/'+n,'B/'+r['parent'] if r['parent'] else None,r.get('cm'), 'body')
 insert('U/waist',None,None,'root')
 for r in cloth:insert('U/'+r['child'],'U/'+r['parent'],float(r['length'])/9,r['group'])
 for n,a in hair.items():
  insert('H/'+n+'/0',None,None,'root')
  for i,t in enumerate(a['lengths']):insert(f'H/{n}/{i+1}',f'H/{n}/{i}',t/H,'hair')
 assert len(set(layout))==len(layout)==648 and len(edges)==622
 joints=[['U/'+s+a,'U/'+s+b] for s in 'RL' for a,b in [('bend','elbow'),('ankle','hose'),('toe','sockToe')]]
 graph=dict(version=1,units='cm',axes=['screen-right','away','up'],origin='floor',fps=30,views=views,
  poses=list(ids),layout=layout,edges=edges,coincident=joints,
  authority={'face':'B/Head','eyes':['B/Eye.R','B/Eye.L'],'chin':'B/Chin','collar':'U/collar','ribbon':'U/knot','waistMotion':'B/Pelvis','waistLandmark':'B/Lumbar'},
  files='tracks/{view}.bin.gz',encoding='frame-major xyz float64 little endian',attachments={})
 aux=js(d/'uniform-rig-v1/rig.json')['nodes']
 graph['uniformAux2D']=[dict(name=a['name'],parent=a['parent'],group=a['group']) for a in aux[149:]]
 graph['reference']={'hairSurface':['hair-motion-v18/ribbons.csv.gz','hair-motion-v19/offsets.bin.gz','hair-motion-v19/contact.csv'],'preservedMeshes':['base-body-v1/mesh-v17','uniform-mesh-v6'],'guideImages':['base-body-v1/imagegen-keys-v47','hair-imagegen-v22','uniform-imagegen-v11']}
 graph['motionChannels']={k:f[:11] for k,f in ids.items()}
 Path('tracks').mkdir(exist_ok=True)
 sourcekeys=[]
 graph['bindings']={'body':'base-body-v1/rig-v1','uniform':'uniform-rig-v1','meshes':'trio-anchor-audit-v1/layers.csv','displayOverrides':'trio-color-review-v2/Update.java'}
 graph['hairLengthsPerCm']=H
 graph['bodyPixelsPerCm']=K
 graph['uniformUnitsPerCm']=9
 graph['sourceHash']={}
 for name in ['base-body-v1/skeleton-v5/skeleton.json','base-body-v1/motion-v5/frames.json','uniform-skeleton-v16/combined/coordinates.csv','uniform-skeleton-v16/bones.csv','uniform-motion-v16/Wardrobe.java','uniform-motion-v16/xyz.csv','hair-skeleton-v24/poses.json','hair-skeleton-v24/binding.csv','hair-skeleton-v1/skeleton.json','hair-motion-v17/bones.csv.gz',*graph['reference']['hairSurface'],'trio-anchor-audit-v1/layers.csv','trio-color-review-v2/Update.java']:
  graph['sourceHash'][name]=hashlib.sha256((d/name).read_bytes()).hexdigest()
 for v in views:
  with open('scratch/'+v+'.csv') as handle:
   u={k:{a[1]:tuple(map(float,a[2:])) for a in t} for k,t in itertools.groupby(csv.reader(handle),lambda a:a[0])}
  u['idle']=u['wave-000']
  attachments=graph['attachments'][v]={}
  for a,c in links.items():
   attachments['U/'+a]=dict(driver='B/'+c,restOffset=sub(u['idle'][a],b0[c]),mode='pelvis+v16' if a=='waist' else 'v16 support')
  attachments['U/waist']['bowOverride']='B/Lumbar + v16 depth-dependent lift'
  for n in hair:
   attachments['H/'+n+'/0']=dict(driver='B/Head',restOffset=haircm(rest[v][n][0],b0['Head']),mode='head-local',art=art[v,n])
  with open('tracks/'+v+'.bin.gz','wb') as raw,gzip.GzipFile(filename='',fileobj=raw,mode='wb',mtime=0,compresslevel=4) as out:
   for m,seq in motions.items():
    samplers={}
    for n in hair:
     track={}
     for i in range(len(seq)):
      k=f'{m}-{i:03}';pts=tags[v,n].get(k)
      if pts is None and i not in (0,len(seq)-1):continue
      if pts is None:pts=rest[v][n]
      loc=[local(haircm(q,bodies[k]['Head']),seq[i]) for q in pts]
      track[i]=[unit(sub(q,p)) for p,q in zip(loc,loc[1:])]
     samplers[n]=curves(track)
    for k in (['idle'] if m=='wave' else [])+[f'{m}-{i:03}' for i in range(len(seq))]:
     f=ids[k];i=0 if k=='idle' else int(k[-3:]);body=bodies[k];head=body['Head']
     q={'B/'+n:p for n,p in body.items()}
     # v16 support bones already computed from body v5 in Export.java.
     # Use shared pivots and native segment lengths to rebuild the clothing tree.
     move=sub(body['Pelvis'],b0['Pelvis'])
     if m=='bow':
      x,y,z=sub(body['Lumbar'],b0['Lumbar'])
      move=x,y,z*(1.12-.27*min(1,abs(y)/6.06)**4)
     q['U/waist']=add(add(b0['Pelvis'],attachments['U/waist']['restOffset']),move)
     for a in cloth:
      x,y=a['parent'],a['child']
      q['U/'+y]=add(q['U/'+x],mul(unit(sub(u[k][y],u[k][x])),float(a['length'])/9))
     uerr=max(dist(q['U/'+a],p) for a,p in u[k].items())
     herr=0;used=[]
     for n in hair:
      p=add(head,world(attachments['H/'+n+'/0']['restOffset'],f))
      q['H/'+n+'/0']=p;src=tags[v,n].get(k)
      if src:used.append(n)
      for j,(vec,t) in enumerate(zip(samplers[n](i),hair[n]['lengths'])):
       p=add(p,mul(unit(world(vec,f)),t/H));q[f'H/{n}/{j+1}']=p
      if src:
       herr=max(herr,max(dist(hairpx(q[f'H/{n}/{j}'],head),a) for j,a in enumerate(src)))
     assert uerr<1e-5 and herr<1e-4,(v,k,uerr,herr)
     sourcekeys.append(dict(view=v,pose=k,uniformCm=uerr,hairPx=herr,sourceCount=len(used),sourceBones=' '.join(used)))
     out.write(struct.pack('<1944d',*(x for name in layout for x in q[name])))
  print(v,'ready',flush=True)
 save('graph.json',graph);table('sources',sourcekeys)
if __name__=='__main__':main(Path(sys.argv[1]))
