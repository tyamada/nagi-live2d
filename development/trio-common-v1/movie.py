from build import *
from tracks import load
import subprocess as sp
g=js(Path('graph.json'));aux=js(Path('front2d.json'))
order=list(dict.fromkeys(k.split('-')[0] for k in g['poses']))[1:]
connections=[(a['driver'],k) for k,a in g['attachments']['front'].items() if k in ('U/neck','U/head','U/Rwrist','U/Lwrist','U/Rshoulder','U/Lshoulder','U/waist','U/Rknee','U/Lknee')]
with open('scratch/inspect.bin','wb') as stream:
 for (k,q),(tag,r) in zip(load('front',Path.cwd()),load('right90',Path.cwd()),strict=True):
  assert tag==k
  stream.write(struct.pack('>ii',order.index(k.split('-')[0]) if k!='idle' else -1,int(k[-3:]) if k!='idle' else 0))
  for side,pts,scale,x,y in [(0,q,3.36,229,773),(0,q,5.65,362,1150) if k.startswith(("wave","explain")) else (0,q,6.35,270,1295),(1,r,6.35,190,1295)]:
   def point(n):
    a,b,c=pts[n];return x+scale*(-b if side else a),y-scale*c
   layers=[[],[],[],[]]
   for a,b,t,group in g['edges']:
    layers['HUB'.index(a[0])].append((*point(a),*point(b)))
   if not side:
    for n,(u,v,h) in aux[k]['face'].items():
     a=x+(u-592)*scale/K;b=y-(1529-v)*scale/K
     layers[2].append((a,b-h*scale/K/2,a,b+h*scale/K/2))
   for a,b in connections:layers[3].append((*point(a),*point(b)))
   for layer in layers:
    stream.write(struct.pack('>i',len(layer)))
    for segment in layer:stream.write(struct.pack('>ffff',*segment))
Path('scratch/Preview.java').write_bytes(Path('Preview.java').read_text(encoding='utf-8-sig').encode())
sp.run(['javac','-encoding','UTF-8','scratch/Preview.java'],check=True)
with sp.Popen(['java','-Djava.awt.headless=true','-cp','scratch','Preview'],stdout=sp.PIPE) as proc:
 sp.run('ffmpeg -loglevel error -y -f rawvideo -s 1600x900 -pix_fmt bgr24 -framerate 30 -i - -an -c:v libx264 -threads 5 -crf 15 -preset veryfast -pix_fmt yuv420p -movflags +faststart preview.mp4'.split(),stdin=proc.stdout,check=True)
assert proc.returncode==0
