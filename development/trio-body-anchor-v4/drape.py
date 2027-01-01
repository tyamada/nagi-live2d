import csv,sys,math
from pathlib import Path
dev=Path(sys.argv[1])
def read(f):return list(csv.DictReader(open(f,encoding="utf-8-sig")))
v3=dev/'trio-body-anchor-v3'
a,b=[read(p/'probe.csv') for p in [v3,Path('.')]]
assert len(a)==len(b)==511
def extent(group,name):
 v=[float(x['post_'+name]) for x in group]
 return [round(n,3) for n in (min(v),max(v),max(v)-min(v),max(abs(i-j) for i,j in zip(v,v[1:])))]
with open("dimensions.csv","w",newline="") as f:
 w=csv.writer(f)
 w.writerow(['motion','version']+[k+'_'+n for k in ['shirtSpan','skirtSpan','skirtWidth'] for n in ['min','max','range','peakStep']])
 for m in read('motions.csv'):
  for name,r in [('v3',a),('v4',b)]:
   g=[x for x in r if x['pose'].startswith(m['motion']+'-')]
   assert len(g)==int(m['count'])
   w.writerow([m['motion'],name]+sum([extent(g,k) for k in ['shirtSpan','skirtSpan','skirtWidth']],[]))
print(Path('dimensions.csv').read_text())
for k in 'post_beltX post_beltY post_knotX post_knotY'.split():
 print(k,max(abs(float(s[k])-float(t[k])) for s,t in zip(a,b)))
for k in 'post_shirtSpan post_skirtSpan post_skirtWidth'.split():assert a[0][k]==b[0][k]
for i,j in zip(read('bindings.csv'),read('review.csv')):
 assert int(i['bandRuns'])==1 and all(int(i[k])>0 for k in ['bandContact','collarContact'])
 assert all(int(j[k])>0 for k in ['cuffContactR','cuffContactL','hairHead','hairUniform','uniformBody'])
def largest(f,cols):
 links=read(f)
 for k in cols:
  x=max(links,key=lambda row: abs(float(row[k])))
  print(k,x['pose' if 'pose' in x else 'to'],x[k])
largest('steps.csv',['post_shirtSpan','post_skirtSpan','post_skirtWidth'])
largest('transitions.csv',['v4Luma','change'])
