import subprocess as sp,csv
from pathlib import Path
def run(a):sp.run(['ffmpeg','-v','error','-y',*a],check=True)
run(['-i','left90.mp4','-i','right90.mp4','-filter_complex',"vstack,select='between(n,199,203)',scale=260:-1,tile=5x1",'-frames:v','1','interval.png'])
for v in ['left90','right90']:
 for i,p in enumerate([Path('../Trio18'),Path('.')]):
  run(['-i',str(p/(v+'.mp4')),'-vf',"select='eq(n,207)+eq(n,223)',crop=480:490:"+str(70 if v=='left90' else 210)+":60,tile=2x1",'-frames:v','1',v+str(i)+'.png'])
run(['-i','right900.png','-i','right901.png','-i','left900.png','-i','left901.png','-filter_complex','vstack=4','detail.png'])
def rows(p):return list(csv.DictReader(open(p)))
for d in ['../Trio18/','']:
 for v in ['left90','right90']:
  r=[a for a in rows(d+'steps.csv') if a['view']==v and a['start'].startswith('bow-')]
  print(v,d)
  for k in ['rgb','headMove','hairSuitDelta']:
   z=max(r,key=lambda x:abs(float(x[k])))
   print(k,r[33][k],z['start'],z[k])
