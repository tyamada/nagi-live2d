import csv,subprocess as sp,statistics as st
from pathlib import Path
def seq(src):
 data=sp.check_output(['ffmpeg','-v','error','-threads','2','-i',src,'-vf','trim=start_frame=351,crop=200:150:280:90,format=gray','-f','rawvideo','-'])
 assert len(data)==160*30000
 return [data[i:i+30000] for i in range(0,len(data),30000)]
def run(v):
 old,new=seq('../Trio23B/'+v+'.mp4'),seq(v+'.mp4')
 for k,a,b in [('turn',0,97),('mouth',97,160)]:
  tmp=[]
  for j in range(a+1,b):
   row=[v,k,j-a-1,j-a]
   for s in (old,new):
    row.append(round(sum(abs(x-y) for x,y in zip(s[j],s[j-1]))/30000,5))
   tmp.append(row)
  yield from tmp
  print(v,k,*[max((t[i],t[3]) for t in tmp) for i in (4,5)])
rows=[r for v in 'front left45 left90 left135 back right135 right90 right45'.split() for r in run(v)]
assert len(rows)==1264
with open('face-check.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow('view motion start end gray23 gray24'.split());w.writerows(rows)
for k in ['turn','mouth']:
 for j in [4,5]:
  t=[r[j] for r in rows if r[1]==k]
  print(k,j,st.mean(t),max(t))
