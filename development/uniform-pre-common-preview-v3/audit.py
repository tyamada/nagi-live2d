from pathlib import Path
import sys,gzip,csv,statistics as st,collections,json
d=Path(sys.argv[1])
def rows(f):return list(csv.DictReader(open(f,encoding='utf-8-sig')))
parts='shirt skirt ribbon socks shoes'.split()
views='front left45 left90 left135 back right135 right90 right45'.split()
n=260*320
poses=[r['pose'] for r in rows('belt.csv')]
ref={};tabs=[bytes(int(bool(x&1<<i)) for x in range(256)) for i in range(5)]
def stats(data):
 a=[]
 for tab in tabs:
  s=data.translate(tab);u=int.from_bytes(s,'little')
  a.append(u)
 res=[]
 for i,u in enumerate(a):
  s=u.to_bytes(n,'little');r=[]
  for j in range(0,n,260):
   line=s[j:j+260];k=line.count(1)
   if k>=3:r.append((j//260,k,(line.index(1)+line.rindex(1))/2))
  area=u.bit_count()
  if not r:res.append(None);continue
  top,bottom=r[0][0],r[-1][0]
  other=[1,0,0,4,3][i]
  res.append((sum(x*k for y,k,x in r)/sum(k for y,k,x in r),(top+bottom)/2,bottom-top+1,max(k for y,k,x in r),area,(u&a[other]).bit_count()))
 return res,a
def fmt(x):return round(x,3)
refs=rows(d/'uniform-imagegen-v11/images.csv')
with gzip.open('ref.gz') as stream:
 for i in range(0,len(refs),5):
  row=refs[i];data=stream.read(n)
  ref[row['pose'],row['view']]=data
  for j in range(5):assert data.translate(tabs[j]).count(1)==int(refs[i+j]['area']),(i,j)
assert len(ref)==776
group=collections.defaultdict(list);sample={}
with open('frames.csv','w',newline='') as out,open('transitions.csv','w',newline='') as step:
 w=csv.writer(out);h=csv.writer(step)
 names='cx cy height width area overlap'.split()
 w.writerow(['pose','view','part','ref','id','offset','status',*names,*['ref_'+k for k in names],*['delta_'+k for k in names],'iou'])
 h.writerow('pose view part maskChange refChange refChanged'.split())
 for v in views:
  cache={};prev=None
  with gzip.open(v+'.gz') as f:
   for p in poses:
    m,t=p.split('-');t=int(t)
    key=min((k for k,z in ref if z==v and k.startswith(m+'-')),key=lambda k:abs(int(k.split('-')[1])-t))
    off=int(key.split('-')[1])-t
    if key not in cache:cache[key]=stats(ref[key,v])
    r,b=cache[key];data=f.read(n);s,a=stats(data)
    if p in ('bow-016','bow-028','bow-040','bow-056','bow-064') and (v=='front' or p=='bow-040'):sample[p,v]=data,ref[key,v]
    for j,part in enumerate(parts):
     u,q=s[j],r[j];status='both' if u and q else 'model_only' if u else 'ref_only' if q else 'neither'
     dif=[fmt(x-y) for x,y in zip(u,q)] if u and q else ['']*6
     iou=fmt((a[j]&b[j]).bit_count()/(a[j]|b[j]).bit_count()) if u and q else ''
     w.writerow([p,v,part,key,refs[5*list(ref).index((key,v))+j]['id'],off,status,*[fmt(x) for x in u or []],*(['']*6 if not u else []),*[fmt(x) for x in q or []],*(['']*6 if not q else []),*dif,iou])
     if not off:
      for g in (m,'all'):group[g,v,part].append([status,*dif,iou])
     if t:h.writerow([p,v,part,(prev[0][j]^a[j]).bit_count(),(prev[1][j]^b[j]).bit_count(),int(prev[2]!=key)])
    prev=a,b,key
   assert not f.read()
with open('summary.csv','w',newline='') as out:
 w=csv.writer(out);w.writerow('motion view part total both modelOnly refOnly neither meanDx meanDy meanDh meanDw meanAreaDiff meanOverlapDiff meanIoU'.split())
 for k,l in sorted(group.items()):
  z=[x[1:] for x in l if x[0]=='both']
  w.writerow([*k,len(l),len(z),*[sum(x[0]==t for x in l) for t in ('model_only','ref_only','neither')],*[fmt(st.mean(c)) for c in zip(*z)]])
with open('bow.rgb','wb') as out:
 for t in (16,28,40,56,64):
  u,r=sample['bow-%03d'%t,'front']
  for y in range(38,156):
   for a in [r,u]:
    for c in a[y*260+66:y*260+194]:out.write(bytes((235,94,60) if c&4 else (34,60,115) if c&2 else (130,202,218) if c&1 else (250,250,250)))
