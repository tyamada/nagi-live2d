from pathlib import Path
import subprocess as sp,json,itertools
ids=[x.split()[0] for x in Path('front.txt').read_text().splitlines()]
groups=[(k,len(list(v))) for k,v in itertools.groupby(ids,lambda x:x.split('-')[0])]
assert sum(n for _,n in groups)==511
cmd='ffmpeg -v error -y -f rawvideo -pix_fmt bgr24 -s 1920x1080 -r 30 -i - -c:v libx264 -threads 6 -preset veryfast -crf 14 -pix_fmt yuv420p -movflags +faststart'.split()
p=sp.Popen(['java','-Xmx2g','Trio','all'],stdout=sp.PIPE)
with open('concat.txt','w') as f:
 for k,n in groups:
  print(k,n,flush=True)
  with sp.Popen(cmd+[k+'.mp4'],stdin=sp.PIPE) as q:
   for i in range(n):
    a=p.stdout.read(1920*1080*3);assert len(a)==1920*1080*3
    q.stdin.write(a)
  assert not q.returncode
  print('file '+k+'.mp4',file=f)
assert not p.stdout.read() and p.wait()==0
sp.run('ffmpeg -v error -y -f concat -i concat.txt -c copy -movflags +faststart Nagi-Trio-Color-v7.mp4'.split(),check=True)
