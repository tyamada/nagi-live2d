import csv
from pathlib import Path
def read(p):return list(csv.reader(open(p,encoding='utf-8-sig')))[1:]
old=[r for r in read('../Trio13/roots.csv') if r[0].startswith('turn')]
new=read('roots.csv')
assert len(old)==len(new)==97
with open('inspect.csv','w',newline='') as file:
 w=csv.writer(file)
 w.writerow('frame noPanel v13 v1 ear eye brow crown tip changed aboveEar13 aboveEar1'.split())
 for i,(o,n) in enumerate(zip(old,new)):
  assert o[:3]==n[:3] and n[0]=='turn-%03d'%i
  w.writerow([i,int(n[1])+int(n[2]),int(o[3])+int(o[4]),int(n[3])+int(n[4]),*n[5:11],o[12],n[12]])
rows=[list(map(int,r)) for r in read('inspect.csv')]
for i in range(1,12):print(i,sum(r[i] for r in rows),max((r[i],r[0]) for r in rows))
print([r for r in rows if r[3]>0][:12])
import subprocess as sp
data=sp.check_output(['ffmpeg','-v','error','-i','front/turn-%03d.png','-vf','crop=480:432:480:40,scale=240:216,format=gray','-f','rawvideo','-'])
size=240*216
assert len(data)==97*size
with open('steps.csv','w',newline='') as fp:
 w=csv.writer(fp);w.writerow(['from','to','deltaArea','faceGrayMAD'])
 for i in range(96):
  a,b=data[i*size:(i+1)*size],data[(i+1)*size:(i+2)*size]
  w.writerow([i,i+1,rows[i+1][9]-rows[i][9],round(sum(abs(x-y) for x,y in zip(a,b))/size,5)])
assert not any(any(r[3:9]) for r in rows)
assert all(rows[i][9]==0 for i in (0,48,96))
