from measure import *
def task(v):
 a=collections.defaultdict(list)
 for r in read(Path(sys.argv[1])/'hair-imagegen-v22/strands.csv'):
  if r['view']!=v:continue
  pts={}
  for t in r['path'].split('|'):
   y,x,w=t.split(':');pts[int(y)]=(float(x)+127.5,int(w))
  a[r['pose'],r['part']].append((int(r['strip']),pts))
 ref=refs(v)
 raw=zlib.decompress(Path(v+'.bin').read_bytes());size=256*200*4
 with open(v+'-trace.csv','w',newline='') as g:
  wr=csv.writer(g)
  for i,r in enumerate(read(v+'.csv')):
   p=r['motion']+'-%03d'%int(r['f'])
   if (p,'back') not in a:continue
   ss=unpack(raw[i*size:(i+1)*size])
   masks=[pix(z) for z in ref[p]]
   un=[set.union(*(pix(single(ss[k])) for k in group)) for group in groups]
   for j,grp in enumerate(groups):
    pairs=[]
    for k in grp:
     s=ss[k]
     for ix,t in a[p,parts[j]]:
      ys=sorted(s.keys()&t.keys())
      if len(ys)<5:continue
      delta=[(y,sum(s[y])/2-t[y][0],s[y][1]-s[y][0]+1-t[y][1]) for y in ys]
      dx=avg([abs(x) for y,x,w in delta]);dw=avg([abs(w) for y,x,w in delta])
      if dx>10:continue
      score=len(ys)/(1+dx/4+dw/12)
      pairs.append((-score,k,ix,t,ys,dx,dw,delta))
    used=set();seen=set()
    for _,k,ix,t,ys,dx,dw,delta in sorted(pairs):
     if k in used or ix in seen:continue
     used.add(k);seen.add(ix);s=ss[k]
     arc1,arc2=[sum(math.hypot(1,func(y)-func(x)) for x,y in zip(ys,ys[1:]) if y-x==1) for func in [lambda y:sum(s[y])/2,lambda y:t[y][0]]]
     bands=[]
     for n in range(5):
      b=[z for z in delta if (z[0]-min(s))*5//(max(s)-min(s)+1)==n]
      bands.extend([avg([z[ii] for z in b]) for ii in (1,2)])
     mo=set.union(*(un[q] for q in range(4) if q!=j))
     ro=set.union(*(masks[q] for q in range(4) if q!=j))
     mp=pix(single({y:s[y] for y in ys}))
     rp={256*y+x for y in ys for x in range(round(t[y][0]-(t[y][1]-1)/2),round(t[y][0]-(t[y][1]-1)/2)+t[y][1])}
     wr.writerow([v,p,names[k],ix,len(ys),len(s),min(s)-min(t),max(s)-max(t),dx,dw,round(arc1,2),round(arc2,2),*bands,round(len(mp&mo)/len(mp),4),round(len(rp&ro)/len(rp),4)])
    for k in grp:
     if k not in used:wr.writerow([v,p,names[k],'',0,len(ss[k])]+['']*18)
if __name__=='__main__':
 with cf.ProcessPoolExecutor(3) as pool:list(pool.map(task,views))
 with open('tracks.csv','w',newline='') as f:
  csv.writer(f).writerow('view pose strand strip matched rows startDelta endDelta xMAE widthMAE modelArc refArc dx1 dw1 dx2 dw2 dx3 dw3 dx4 dw4 dx5 dw5 modelOverlap refOverlap'.split())
  for v in views:f.write(Path(v+'-trace.csv').read_text())
 z=read('tracks.csv');assert len(z)==18432
 with open('tracks-summary.csv','w',newline='') as f:
  w=csv.writer(f);w.writerow('strand pairs xMAE widthMAE modelArc refArc modelOverlap refOverlap'.split())
  for k in names:
   b=[r for r in z if r['strand']==k and r['strip']]
   w.writerow([k,len(b),*[avg([float(r[t]) for r in b]) for t in ('xMAE','widthMAE','modelArc','refArc','modelOverlap','refOverlap')]])
