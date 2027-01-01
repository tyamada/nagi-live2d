import csv,json,statistics as st
from pathlib import Path
def read(p):return list(csv.DictReader(open(p)))
with open('stability.csv','w',newline='') as file:
 w=csv.writer(file,lineterminator='\n')
 w.writerow(['edition','motion','version','frames','intervals','meanAbsDelta','peakAbsDelta','endFrame','stdChange','meanEyeMAE','maxVertexStep'])
 for sub in ('','free/'):
  old=read('../FaceMesh26/'+sub+'frames.csv')
  new=read(sub+'frames.csv')
  assert len(old)==len(new)==160 and old[97:]==new[97:]
  if not sub:assert old==new
  a=read('../FaceMesh26/'+sub+'controls.csv')
  b=read(sub+'controls.csv')
  assert all(a[i]==b[i] for i,r in enumerate(old) if r['matched']=='true' or 55<=i<=62 or 75<=i<=84 or i>=96)
  print(sub,'adjusted',sum(x!=y for x,y in zip(a,b)))
  for motion,off,count in [('turn',0,97),('mouth',97,63)]:
   for stem in (['turn','hair-turn'] if off==0 else ['mouth']):
    curves=json.load(open(sub+stem+'.motion3.json'))['Curves']
    for c in curves:
     values=[float(r[c['Id']]) for r in b[off:off+count]]
     if stem=='hair-turn' and c['Id']=='ParamFringe':values=[1]*count
     assert c['Segments'][1::3]==values
   for ver,r in [('v26',old),('v27',new)]:
    t=r[off:off+count]
    d=[float(x['faceChange']) for x in t[1:]]
    delta=[abs(u-v) for u,v in zip(d,d[1:])]
    w.writerow([sub.strip('/') or 'full',motion,ver,count,len(d),round(st.mean(delta),6),round(max(delta),6),delta.index(max(delta))+2,round(st.pstdev(d),6),round(st.mean(float(x['eyeMAE']) for x in t),6),max(float(x['maxVertexStep']) for x in t[1:])])
  if sub:
   print('largest eye increases',sorted((round(float(y['eyeMAE'])-float(x['eyeMAE']),4),x['frame']) for x,y in zip(old[:97],new[:97]))[-3:])
   print('F73-76',[(x['faceChange'],y['faceChange']) for x,y in zip(old[73:77],new[73:77])])
