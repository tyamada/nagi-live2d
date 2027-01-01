from pathlib import Path
import subprocess as sp,csv
def ff(*args):
 return sp.check_output(['ffmpeg','-v','error','-y','-threads','2',*args])
def plate(view,name,ids):
 sel='+'.join('eq(n,'+str(i)+')' for i in ids)
 vf="vstack,select='"+sel+"',split=2[a][b];[a]crop=200:176:280:54[c];[b]crop=200:176:280:1070[d];[c][d]vstack,tile="+str(len(ids))+"x1"
 ff('-i','../Trio27/'+view+'.mp4','-threads','2','-i',view+'.mp4','-filter_complex',vf,'-frames:v','1',name+'.png')
plate('left45','blink',range(454,464))
plate('left45','crossL',range(393,406,2))
plate('right45','crossR',range(393,406,2))
plate('left90','peak',range(420,427))
plate('left90','return',range(430,440))
plate('right90','first',range(372,379))
plate('right90','start',range(360,370))
plate('right45','oblique',range(372,379))
def region(p):
 # left profile, area around lower earlobe. Count neutral pale background candidates.
 data=ff('-i',p,'-vf','trim=start_frame=351:end_frame=448,crop=32:30:406:154','-f','rawvideo','-pix_fmt','rgb24','-')
 size=32*30*3
 assert len(data)==97*size
 return [sum(min(data[i:i+3])>241 for i in range(j,j+size,3)) for j in range(0,len(data),size)]
a,b=region('../Trio27/left90.mp4'),region('left90.mp4')
with open('ear.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow(['frame','pale27','pale28']);w.writerows((i,x,y) for i,(x,y) in enumerate(zip(a,b)))
print('ear 60-84',max(a[60:85]),max(b[60:85]),max(y-x for x,y in zip(a,b)))
