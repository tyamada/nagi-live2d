from measure import *
old=Path('../Audit')
with open('frames.csv','w',newline='') as f,open('stats.csv','w',newline='') as h:
 w=csv.writer(f);s=csv.writer(h)
 w.writerow('view motion frame oldCRC newCRC headDelta maxDelta count rawDifference previousDifference refMissOld refMissNew tipMAEOld tipMAENew'.split())
 s.writerow('view motion frames oldUnique newUnique maxMove avgChange maxChange peakAt meanMissOld meanMissNew tipOld tipNew'.split())
 for v in 'front back right90 left90 left45 right135 right45 left135'.split():
  h.flush();print(v,flush=True);ref={p:[pix(d) for d in r] for p,r in refs(v).items()}
  a=read(old/(v+'.csv'));b=read(v+'.csv');assert len(a)==len(b)==511
  size=51200*4
  raw=[zlib.decompress((d/(v+'.bin')).read_bytes()) for d in [old,Path('.')]]
  j=0
  for motion in read('motions.csv'):
   m=motion['motion'];n=int(motion['count']);last=None;diff=[];scores=[];peaks=[]
   for i in range(n):
    x,y=a[j],b[j];assert x['motion']==y['motion']==m and int(y['f'])==i and y['count']=='24'
    if i==0 or i==n-1 or m in ('bow','shift','turn'):assert x['crc']==y['crc'],(v,m,i)
    def get(z):
     q=array.array('I',z[j*size:(j+1)*size]);q.byteswap();return {k:t for k,t in enumerate(q) if t}
    u,t=map(get,raw)
    def delta(l,r):return sum(l.get(k)!=r.get(k) for k in l.keys()|r.keys())
    if last is not None:diff.append(delta(t,last))
    p=m+'-%03d'%i;res=['']*4
    if p in ref:
     masks=[63,960,15360,16760832]
     def score(q):
      out=[];tip=[]
      for mask,r in zip(masks,ref[p]):
       if not r:continue
       model={k for k,bits in q.items() if bits&mask}
       out.append(1-len(model&r)/len(model|r))
       tip.append(abs(max(model)//256-max(r)//256))
      return sum(out)/len(out),sum(tip)/len(tip)
     c,d=score(u);e,g=score(t);res=[c,e,d,g];scores.append(res)
    peaks.append(float(y['maxDelta']))
    w.writerow([v,m,i,x['crc'],y['crc'],y['headDelta'],y['maxDelta'],y['count'],delta(u,t),diff[-1] if i else '',*res])
    last=t;j+=1
   s.writerow([v,m,n,*[len(set(r['crc'] for r in z[j-n:j])) for z in [a,b]],max(peaks),avg(diff),max(diff),diff.index(max(diff))+1,*[round(statistics.mean(z),6) for z in zip(*scores)]])
