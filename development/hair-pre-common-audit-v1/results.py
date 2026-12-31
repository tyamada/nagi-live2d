from measure import *
with open("motion.csv","w",newline="") as g,open("frames.csv","w",newline="") as f:
 w=csv.writer(g);w.writerow("view motion frames unique bypass uniqueTest".split())
 for v in views:
  a=read(v+'.csv')
  if v=='front':csv.writer(f).writerow(a[0].keys())
  csv.writer(f).writerows(r.values() for r in a)
  for m,z in itertools.groupby(a,lambda r:r['motion']):
   z=list(z);w.writerow([v,m,len(z),len(set(r['crc'] for r in z)),sum(int(r['bypass'])>0 for r in z),len(set(r['testCRC'] for r in z)) if v=='front' else ''])
  print(v,collections.Counter(r['count'] for r in a))
def direct(tag):
 with gzip.open(tag+'.csv.gz','rt') as f:
  for r in csv.DictReader(f):
   if r['type']=='direct':yield r
def mean(z,k):return avg([float(r[k]) for r in z if r[k]!=''])
a=list(direct('parts'));assert len(a)==3072
for p in parts:
 z=[r for r in a if r['part']==p and r['ref']!='0']
 print(p,len(z),*[mean(z,k) for k in ('mismatch','tipDelta','rootDelta','model','ref')])
 for v in ('front','left90','back'):
  h=[r for r in z if r['view']==v];print(v,mean(h,'mismatch'),mean(h,'tipDelta'))
 print(max(z,key=lambda r:abs(int(r['tipDelta']))))
for key,g in itertools.groupby(sorted(direct('overlaps'),key=lambda r:r['A']+r['B']),lambda r:r['A']+r['B']):
 z=list(g);print(key,mean(z,'model'),mean(z,'ref'))
a=list(direct('strands'));assert len(a)==768*24
with open('summary.csv','w',newline='') as fp:
 w=csv.writer(fp);w.writerow('view strand coverage xMAE widthMAE arc arcDelta matchedRoot matchedTip dx1 dw1 dx2 dw2 dx3 dw3 dx4 dw4 dx5 dw5'.split())
 for v in ['all']+views:
  for k in names:
   z=[r for r in a if r['strand']==k and (v=='all' or r['view']==v)]
   res=[v,k,round(sum(int(r['matched']) for r in z)/sum(int(r['rows']) for r in z),3),*[mean(z,t) for t in ['xMAE','widthMAE','arc','arcDelta']],sum(bool(r['dx1']) for r in z),sum(bool(r['dx5']) for r in z),*[mean(z,t+str(j)) for j in range(1,6) for t in ['dx','dw']]]
   w.writerow(res)
   if v=='all':print(*res[1:7])
