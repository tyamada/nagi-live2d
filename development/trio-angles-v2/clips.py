from pathlib import Path
import subprocess as sp,concurrent.futures as cf,time
vs='left45 right45 left90 right90 left135 right135 back'.split()
ids=[l.split()[0] for l in Path('input.txt').read_text().splitlines()]
def encode(v):
 while len(list(Path(v).glob('*.png')))<511:time.sleep(2)
 with sp.Popen(('ffmpeg -v error -y -f image2pipe -framerate 30 -c:v png -i - -c:v libx264 -crf 13 -preset veryfast -threads 3 -pix_fmt yuv420p -movflags +faststart '+v+'.mp4').split(),stdin=sp.PIPE) as q:
  for name in ids:q.stdin.write(Path(v,name+'.png').read_bytes())
 assert q.returncode==0;print(v,flush=True)
with cf.ThreadPoolExecutor(3) as ex:list(ex.map(encode,vs))
