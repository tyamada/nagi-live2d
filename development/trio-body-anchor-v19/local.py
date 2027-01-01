import csv,math,subprocess as sp,statistics
from pathlib import Path
def read(p):return list(csv.DictReader(open(p,encoding="utf-8-sig")))
rows=[]
for v in ['left90','right90']:
 tracks=read(v+'-hem.csv')
 before=read('../Trio18/'+v+'-hem.csv')
 assert all(abs(float(a['angle18'])-float(b['angle19']))<1e-6 and abs(float(a['width18'])-float(b['width19']))<1e-6 for a,b in zip(before,tracks,strict=True))
 for version,p in [(18,Path('../Trio18')),(19,Path('.'))]:
  frame=sp.check_output(['ffmpeg','-v','error','-i',str(p/(v+'.mp4')),'-vf','select=eq(n\\,207)','-frames:v','1','-pix_fmt','rgb24','-f','rawvideo','-'])
  def rgb(x,y):return frame[(y*760+x)*3:(y*760+x)*3+3]
  def skin(x,y):
   r,g,b=rgb(x,y)
   return r>165 and r-g>19 and r-b>20
  e=tracks[40]
  x=round(float(e['earX'])*760/1184)
  y=round(float(e['earY'])*1016/1586)
  count=sum(skin(x+i,y+j) for i in range(-15,16) for j in range(-15,16) if i*i+j*j<=13**2)
  bottom=[]
  for i in range(215,330):
   depths=[j for j in range(395,490) if max(rgb(i if v=='right90' else 759-i,j))<113]
   if depths and depths[0]<400:bottom.append(depths[-1])
  rows.append(dict(view=v,version=version,skin=count,tipY=round(statistics.median(bottom),2),tipY90=sorted(bottom)[int(.9*len(bottom))],columns=len(bottom)))
  print(rows[-1])
with open('zones.csv','w',newline='') as f:
 w=csv.DictWriter(f,rows[0]);w.writeheader();w.writerows(rows)
