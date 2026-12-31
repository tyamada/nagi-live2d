from measure import *
old=Path('../Motion3')
def inspect(v):
 buf=[zlib.decompress((base/(v+'.bin')).read_bytes()) for base in [old,Path('.')]]
 log=[read(base/(v+'.csv')) for base in [old,Path('.')]]
 ref=refs(v);size=204800
 with gzip.open(v+'.steps.gz','wt',newline='') as out,open(v+'.pair','w',newline='') as g:
  wr=csv.writer(out);w=csv.writer(g)
  prev=None
  for i,(a,b) in enumerate(zip(*log)):
   m=b['motion'];f=int(b['f']);p=m+'-%03d'%f
   assert a['count']==b['count']=='24' and a['dx']==b['dx'] and a['dy']==b['dy']
   if f==0 or i==510 or log[1][i+1]['motion']!=m:assert a['crc']==b['crc']
   s,t=(unpack(z[i*size:(i+1)*size]) for z in buf)
   same=a['cx']==b['cx'] and a['top']==b['top']
   if same:assert all(s[k]==t[k] for k in range(24) if k not in (7,9))
   mask=[pix(single(d)) for d in t]
   if f:
    for k,(l,h) in enumerate(zip(prev,t)):
     ys=l.keys()&h.keys()
     wr.writerow([v,m,f,names[k],len(mask[k]^last[k]),max(h)-max(l),round((sum(h[max(h)])-sum(l[max(l)]))*.5,2),round(arc(h,sorted(h))-arc(l,sorted(l)),3),avg([abs(h[y][1]-h[y][0]-l[y][1]+l[y][0]) for y in ys]),avg([abs(sum(h[y])-sum(l[y]))*.5 for y in ys])])
   prev=t;last=mask
   row=[v,m,f,int(same),int(a['crc']!=b['crc'])]
   if p in ref:
    r=pix(ref[p][1]);rr=pix(ref[p][0])|pix(ref[p][2])
    row+=[len(r),len(r&rr)]
    for d in (s,t):
     u=[pix(single(z)) for z in d]
     short=set.union(*u[6:10]);target=u[7]|u[9];other=set.union(*u[:6],*u[10:14])
     row.extend([len(short),len(short&r),round(1-len(short&r)/len(short|r),6),max(short)//256-max(r)//256,len(target&other),len(short&other),len(u[7]&u[6])+len(u[8]&u[9]),len(target),max(u[7])//256,max(u[9])//256])
   else:row+=['']*22
   w.writerow(row)
 print(v,flush=True)
if __name__=='__main__':
 with cf.ProcessPoolExecutor(4) as pool:list(pool.map(inspect,views))
 with open('delta.csv','w',newline='') as g,gzip.open('steps.csv.gz','wt',newline='') as f:
  csv.writer(g).writerow('view motion frame sameOrigin changed ref refOverlap'.split()+[s+k for s in ('old','new') for k in 'Area Hit Miss Tip TargetOverlap ShortOverlap Inner TargetArea S2 S4'.split()])
  csv.writer(f).writerow('view motion to strand xor tipY tipX arcDelta widthMAE centerMAE'.split())
  for v in views:
   g.write(Path(v+'.pair').read_text())
   with gzip.open(v+'.steps.gz','rt') as z:f.write(z.read())
