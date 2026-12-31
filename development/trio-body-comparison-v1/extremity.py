import csv,sys,subprocess as sp
m=list(csv.DictReader(open('frames.csv')))
with sp.Popen(['ffmpeg','-v','error','-i','compare.mp4','-f','rawvideo','-pix_fmt','rgb24','-'],stdout=sp.PIPE) as p:
 for i,r in enumerate(m):
  a=p.stdout.read(1560*1024*3)
  for j,n in enumerate(['ART','VIDEO','V47']):
   r[n+'outer']=''
   if not r['pose'].startswith(('wave','explain')):continue
   for x in range(10,167):
    b=0
    for y in range(93,384,2):
     k=((y+44)*1560+x+520*j)*3
     if a[k]>145 and a[k]-a[k+2]>27 and a[k]-a[k+1]>11:
      b+=1
      if b>=3:r[n+'outer']=x-260;break
    if b>=3:break
with open('frames.csv','w',newline='') as o:
 w=csv.DictWriter(o,m[0],lineterminator='\n');w.writeheader();w.writerows(m)
for n in ['wave','explain']:
 for r in m:
  if r['pose'] in ['wave-041','wave-052','wave-058','explain-023'] and r['pose'].startswith(n):print(r['pose'],r['ARTouter'],r['VIDEOouter'],r['V47outer'])
