import csv,sys,zlib,array,math,gzip,itertools,collections,statistics,concurrent.futures as cf
from pathlib import Path
views='front left45 left90 left135 back right135 right90 right45'.split()
parts='fringe short long back'.split()
names=[k+str(i+1) for k,n in zip('FSLB',[6,4,4,10]) for i in range(n)]
groups=[range(6),range(6,10),range(10,14),range(14,24)]
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
def refs(v):
 key={}
 for r in read(Path(sys.argv[1])/'hair-imagegen-v22/images.csv'):
  if r['view']!=v:continue
  p=r['pose'];a=key.setdefault(p,[{} for _ in parts])[parts.index(r['part'])]
  for l in r['scan'].split('|'):
   if not l:continue
   y,z=l.split('=');a[int(y)]=[(x+128,x+w+127) for x,w in (map(int,j.split(':')) for j in z.split('/'))]
 return key
def unpack(buf):
 a=array.array('I',buf);a.byteswap();s=[{} for _ in names]
 for y in range(200):
  for x,b in enumerate(a[256*y:256*y+256]):
   while b:
    t=b&-b;d=s[t.bit_length()-1];b-=t
    if y in d:d[y][1]=x
    else:d[y]=[x,x]
 return s
def pix(d):return {256*y+x for y,ls in d.items() for l,r in ls for x in range(l,r+1)}
def single(d):return {y:[r] for y,r in d.items()}
def avg(a):return round(sum(a)/len(a),3) if a else ''
def match(s,d):
 out={}
 for y,(x,z) in s.items():
  if y not in d:continue
  l,r=min(d[y],key=lambda a:abs(a[0]+a[1]-x-z))
  if max(l-z,x-r)<=4:out[y]=(l,r)
 return out
def arc(s,ys):
 return round(sum(math.hypot(y-x,(sum(s[y])-sum(s[x]))*.5) for x,y in zip(ys,ys[1:]) if y-x==1),2)
def stats(s,d,others):
 a=match(s,d);ys=sorted(a);out=[];bottom=max(s);top=min(s)
 for j in range(5):
  band=[y for y in ys if min(4,(y-top)*5//(bottom-top+1))==j]
  out.extend([avg([(sum(s[y])-sum(a[y]))*.5 for y in band]),avg([s[y][1]-s[y][0]-a[y][1]+a[y][0] for y in band])])
 return [min(s),max(s),len(ys),len(s),arc(s,sorted(s)),round(arc(s,ys)-arc(a,ys),2) if len(ys)>1 else '',avg([abs(sum(s[y])-sum(a[y]))*.5 for y in ys]),avg([abs(s[y][1]-s[y][0]-a[y][1]+a[y][0]) for y in ys]),*out]
def process(v):
 keys=refs(v);masks={p:[pix(d) for d in r] for p,r in keys.items()}
 seq=read(v+'.csv');assert len(seq)==511
 raw=zlib.decompress(Path(v+'.bin').read_bytes());size=256*200*4;assert len(raw)==511*size
 with gzip.open(v+'.gz','wt',newline='') as out,open(v+'-parts.csv','w',newline='') as g,open(v+'-over.csv','w',newline='') as h:
  w,b,c=map(csv.writer,(out,g,h))
  prev=None
  for i,r in enumerate(seq):
   m=r['motion'];f=int(r['f']);p=m+'-%03d'%f
   if f==0:
    end=max(int(x['f']) for x in seq if x['motion']==m)
    frames={int(k.split('-')[1]):k for k in keys if k.startswith(m+'-')};frames[0]=frames[end]='idle';prev=None
   lo=max(x for x in frames if x<=f);hi=min(x for x in frames if x>=f)
   s=unpack(raw[i*size:(i+1)*size]);sp=[pix(single(d)) for d in s]
   unions=[set.union(*(sp[k] for k in idx)) for idx in groups]
   for n in sorted({lo,hi}):
    label=frames[n];ref=masks[label];t=(1 if lo==hi else (hi-f if n==lo else f-lo)/(hi-lo))
    row=[v,m,f,'direct' if p in keys else 'idle' if lo==hi else 'bracket',label,round(t,6)]
    for j,u in enumerate(unions):
     a=ref[j]
     b.writerow(row+[parts[j],len(u),len(a),len(u&a),round(1-len(u&a)/len(u|a),5) if a and u else '',max(u)//256-max(a)//256 if a and u else '',min(u)//256-min(a)//256 if a and u else '',len(u^prev[j]) if prev else ''])
     other=set.union(*(unions[q] for q in range(4) if q!=j));o=set.union(*(ref[q] for q in range(4) if q!=j))
     for k in groups[j]:
      if not s[k]:w.writerow(row+[names[k]]+['']*20);continue
      z=sp[k]
      w.writerow(row+[names[k]]+stats(s[k],keys[label][j],None)+[len(z&other),len(z&a&o)])
    for j,k in itertools.combinations(range(4),2):c.writerow(row+[parts[j],parts[k],len(unions[j]&unions[k]),len(ref[j]&ref[k])])
   prev=unions
 print(v,flush=True)
if __name__=='__main__':
 with cf.ProcessPoolExecutor(4) as pool:list(pool.map(process,views))
 for tag,ext,cols in [('strands','.gz','strand top tip matched rows arc arcDelta xMAE widthMAE dx1 dw1 dx2 dw2 dx3 dw3 dx4 dw4 dx5 dw5 otherOverlap commonOverlap'),('parts','-parts.csv','part model ref intersection mismatch tipDelta rootDelta change'),('overlaps','-over.csv','A B model ref')]:
  with gzip.open(tag+'.csv.gz','wt',newline='') as f:
   csv.writer(f).writerow(('view motion frame type reference weight '+cols).split())
   for v in views:
    with (gzip.open if ext=='.gz' else open)(v+ext,'rt') as src:f.write(src.read())
