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
assert error<=1/21+.001
