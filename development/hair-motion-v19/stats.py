import csv,gzip,struct,collections
a=list(csv.DictReader(open('contact.csv')))
print(len(a))
for g in ['B2','B6','other']:
 r=[x for x in a if (x['bone'] if x['bone'] in ('B2','B6') else 'other')==g]
 print(g,len(r),max((float(x['peakShift']),x['pose'],x['view'],x['bone']) for x in r))
 for k in 'head neck torso ear upper forearm hand leg'.split():
  print(k,*[sum(float(x[t])>0 for x in r) for t in ('old'+k.title(),k)])
d=collections.defaultdict(list)
with gzip.open('offsets.bin.gz') as f:
 for x in a:
  p=x['pose']
  v=struct.unpack('>129f',f.read(516));assert max(map(abs,v))==float(x['peakDelta'])
  if p!='idle':d[p.split('-')[0],x['view'],x['bone']].append((int(p[-3:]),v))
print(sorted((max(abs(u-v) for u,v in zip(a,b))/(j-i),k,i,j) for k,l in d.items() for (i,a),(j,b) in zip(sorted(l),sorted(l)[1:]))[-6:])
