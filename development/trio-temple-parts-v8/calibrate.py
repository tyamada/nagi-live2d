import csv,sys
from pathlib import Path
dev=Path(sys.argv[1])
v7=dev/'trio-temple-parts-v7'
Path('V7.java').write_text((v7/'Finish.java').read_text().replace('class Finish {','class V7 {'))
def rows(p):return list(csv.DictReader(p.open(encoding='utf-8-sig')))
yaw=[float(r['yaw']) for r in rows(dev/'trio-body-anchor-v13/profiles.csv')]
assert yaw==[float(r['yaw']) for r in rows(Path('../TempleParts2/profiles.csv'))]
m=rows(v7/'mask.csv')
def smooth(x):
 t=max(0,min(1,x));return t*t*(3-2*t)
# Offline conversion of approved v7 exposure and tone keys to pose space.
with open('curves.csv','w',newline='') as file:
 w=csv.writer(file);w.writerow('curve angleWithVisibility fade cover dark light'.split())
 for name,origin,sign in [('T1Out',48,1),('T1In',96,-1),('T2Out',0,1),('T2In',48,-1)]:
  for d in range(22 if name=='T1In' else 16):
   f=origin+sign*d
   a=m[2*f+int(name.startswith('T2'))]
   x=abs(yaw[f])*(1+.5*(1-int(a['frontExcluded'])/max(1,int(a['estimatedBound']))))
   fade=min(1,d/15);dark=light=.31
   if name=='T1Out' and 2<=d<=13:
    fade=[.282,.34,.391,.435,.456,.485,.497,.523,.554,.583,.636,.712][d-2]
   if name=='T1In':
    if 2<=d<=10:fade=[.198,.251,.32,.38,.437,.477,.511,.547,.622][d-2]
    if 11<=d<=15:dark=light=[.328,.36,.295,.24,.299][d-11]
    if 17<=d<=20:
     dark=[.268,.25,.38,.325][d-17];light=.31+.32*(dark-.31)
   w.writerow([name,x,fade,smooth((d-.5)/3.5),dark,light])
