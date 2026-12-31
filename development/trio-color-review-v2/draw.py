import subprocess as sp,sys,concurrent.futures as cf
from pathlib import Path
views='left45 front right45 left135 right135 right90'.split()
ids=[line.split()[0] for line in Path('input.txt').read_text().splitlines()]
assert len(ids)==511
def run(v):
 sp.run(['java','-Xmx900m','-XX:ActiveProcessorCount=2','Wardrobe',sys.argv[1]+'/uniform-skeleton-v16',v],check=True)
 print('drawn',v,flush=True)
 with sp.Popen(('ffmpeg -v error -y -f image2pipe -framerate 30 -c:v png -i - -c:v libx264 -crf 12 -preset veryfast -threads 2 -pix_fmt yuv420p -movflags +faststart '+v+'.mp4').split(),stdin=sp.PIPE) as q:
  for name in ids:q.stdin.write(Path(v,name+'.png').read_bytes())
 assert q.returncode==0
 print('encoded',v,flush=True)
with cf.ThreadPoolExecutor(6) as pool:list(pool.map(run,views))
