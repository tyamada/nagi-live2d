import subprocess as sp,csv,sys
from pathlib import Path
q={p:(round(float(x)),round(float(y))) for p,n,x,y,*_ in csv.reader(open('projection.csv')) if n=='Head'}
with sp.Popen(['ffmpeg','-v','error','-i',Path(sys.argv[1])/'trio-body-review-v1/all.mp4','-f','rawvideo','-pix_fmt','rgb24','-'],stdout=sp.PIPE) as sub:
 for r in csv.DictReader(open('contact.csv')):
  raw=sub.stdout.read(1184*1586*3)
  if r['missing']:
   x,y=q[r['pose']];k=(y*1184+x)*3;print(r['pose'],list(raw[k:k+3]))
