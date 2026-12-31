import csv,statistics as st
from pathlib import Path
def read(p):return list(csv.DictReader(open(p)))
a=read('../V2/frames.csv');b=read('frames.csv')
assert len(a)==len(b)==20440
with open('changes.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow('view part commonKeys v2IoU v3IoU v2AbsX v3AbsX v2AbsY v3AbsY v2AbsHeight v3AbsHeight v2AbsWidth v3AbsWidth v2AbsOverlap v3AbsOverlap v2ModelOnly v3ModelOnly'.split())
 for v in dict.fromkeys(x['view'] for x in b):
  for j in ['shirt','ribbon','skirt','socks','shoes']:
   k=[i for i,r in enumerate(b) if r['offset']=='0' and r['view']==v and r['part']==j]
   h=[i for i in k if a[i]['status']==b[i]['status']=='both']
   row=[v,j,len(h)]+[round(st.mean(abs(float(z[i][m])) for i in h),4) if h else '' for m in ['iou','delta_cx','delta_cy','delta_height','delta_width','delta_overlap'] for z in (a,b)]+[sum(z[i]['status']=='model_only' for i in k) for z in (a,b)]
   w.writerow(row)
   if v=='front' or j=='ribbon': print(*row)
