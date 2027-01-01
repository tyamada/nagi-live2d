import csv,statistics as st
def read(p):return list(csv.DictReader(open(p+'.csv')))
rows=read('stages')
assert len(rows)==388 and all(int(x['inverted'])==0 for x in rows)
with open('deformation.csv','w',newline='') as out:
 w=csv.writer(out);w.writerow(['stage','metric','min','frameMin','max','frameMax','range','largestStep','stepFrom'])
 for k in range(1,6):
  data=[r for r in rows if int(r['stage'])==k] if k<5 else read('profiles')
  for col in ([key for key in list(data[0])[3:] if key!="inverted"] if k<5 else ['visibleWidth','S3Visible']):
   a=[float(x[col]) for x in data];d=[abs(y-x) for x,y in zip(a,a[1:])]
   w.writerow([k,col,min(a),a.index(min(a)),max(a),a.index(max(a)),round(max(a)-min(a),3),round(max(d),3),d.index(max(d))])
# Isolated head excludes other layers. Allow at most one boundary pixel across the 21 scanlines.
error=max(abs(float(r['cheekWidth'])-float(p['bodyWidth'])) for r,p in zip(rows[3::4],read('profiles'),strict=True))
print('isolated vs composite body width',error)
# Reconcile the pre-trim geometry to the clipped raster using the saved jaw plates.
from pathlib import Path
old,new=[Path(folder+'jaw.bin').read_bytes() for folder in ('../Trio12/','')]
def span(b,f,y):
 start=(f*104+y)*220*9
 a=[x for x in range(220) if 162<=b[start+x*9]<=192 and b[start+x*9+1]>=128]
 return a[-1]-a[0]+1
with open('edge-width.csv','w',newline='') as out:
 w=csv.writer(out);w.writerow(['frame','before','after','trimmedPixels','residual'])
 errors=[]
 for i,(r,p) in enumerate(zip(rows[3::4],read('profiles'),strict=True)):
  a=sum(span(old,i,y) for y in range(4,25))
  b=sum(span(new,i,y) for y in range(4,25))
  residual=abs(float(r['cheekWidth'])-(a-b)/21-float(p['bodyWidth']))
  errors.append(residual)
  w.writerow([i,a/21,b/21,a-b,residual])
  assert abs(b/21-float(p['bodyWidth']))<=.001
print('after edge trim',max(errors))
assert max(errors)<=1/21+.001
