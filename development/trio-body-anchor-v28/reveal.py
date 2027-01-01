from pathlib import Path
import csv
r=[]
for v in ['left90','right90']:
 a=[l.split(',')[1:] for l in Path(v+'.log').read_text().splitlines() if l.startswith('ear,')]
 assert len(a)==97
 print(v,a[24],a[72],max((abs(int(t[3])-int(u[3])),t[1]) for t,u in zip(a[1:],a)))
 r.extend(a)
with open('reveal.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow(['view','pose','depthVisibleEarPixels','hairClearedPixels']);w.writerows(r)
