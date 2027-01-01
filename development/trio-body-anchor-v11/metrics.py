from pathlib import Path
import csv,statistics as st,sys
base=Path(sys.argv[1])/'trio-body-anchor-v10'
def read(name,path):
 with open(path/(name+'.csv'),encoding='utf-8-sig') as stream:return list(csv.DictReader(stream))
with open('facial-summary.csv','w',newline='') as stream:
 w=csv.writer(stream)
 w.writerow(['version','feature','count','meanAbsDx','meanAbsDy','meanAbsDw','meanAbsDh','meanIoU'])
 for ver,path in [(10,base),(11,Path('.'))]:
  rows=read('facial',path)
  skin=read('skin',path)
  assert len(rows)==48 and len(skin)==97
  for feature in list(dict.fromkeys(r['feature'] for r in rows))+['all']:
   subset=[r for r in rows if feature=='all' or r['feature']==feature]
   vals=[round(st.mean(abs(float(r[key])) for r in subset),2) for key in ['dx','dy','dw','dh']]
   w.writerow([ver,feature,len(subset),*vals,round(st.mean(float(r['iou']) for r in skin if int(r['offset'])==0),4) if feature=='all' else ''])
  for name,key in [('profiles','S3Visible'),('ear','exposedEar'),('ear','fringeEye')]:
   v=[int(r[key]) for r in read(name,path)]
   if len(v)!=97:continue
   d=[abs(a-b) for a,b in zip(v,v[1:])]
   print(ver,key,'F72',v[72],'min',min(v),'mean',round(st.mean(d),3),'max',max(d),'from',d.index(max(d)))
