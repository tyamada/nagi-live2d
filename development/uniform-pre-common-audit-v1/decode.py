import csv,gzip,subprocess as sp,statistics as st,sys,json
from pathlib import Path
d=Path(sys.argv[1])
def rows(f):return list(csv.DictReader(open(f)))
n=260*320
r=rows('frames.csv')[:2555:5]
tab=bytes([0]+[1]*255);grey=bytes(int(i<238) for i in range(256))
def mask(a,table):return int.from_bytes(a.translate(table),'little')
def iou(a,b):return round((a&b).bit_count()/(a|b).bit_count(),4)
with gzip.open('ref.gz') as f:ref=[mask(f.read(n),tab) for _ in range(776)]
src=gzip.open('front.gz')
o=csv.writer(open('decoded.csv','w',newline=''))
o.writerow('pose ref offset renderVideoIoU referenceVideoIoU'.split())
for m in 'wave explain bow shift turn mouth'.split():
 c=sp.Popen(['ffmpeg','-v','error','-i','../'+m+'.mp4','-vf','format=gray,crop=800:900:54:150,scale=260:296,pad=260:332:0:35:white,crop=260:320:0:0','-f','rawvideo','-pix_fmt','gray','-'],stdout=sp.PIPE)
 z=[]
 for a in r:
  if not a['pose'].startswith(m):continue
  b=c.stdout.read(n);assert len(b)==n
  x=mask(b,grey);z.append(iou(x,mask(src.read(n),tab)))
  o.writerow([a['pose'],a['ref'],a['offset'],z[-1],iou(x,ref[(int(a['id'])-1)//5])])
 assert not c.stdout.read() and c.wait()==0
 print(m,len(z),min(z),round(st.mean(z),4))
b=rows('belt.csv')
l=[(int(s[1].split('-')[0])-int(s[0].split('-')[1])-1,a['pose']) for a in b if len(s:=a['bandRunsAtX592'].split())>1]
print(len(l),max(l),[p for x,p in l if x==max(l)[0]])
for a in rows('summary.csv'):
 if a['motion']=='all' and a['part']=='skirt':print(a['view'],a['meanIoU'])
print('front minimum')
for m in 'wave explain bow shift turn mouth'.split():
 a=min((v for v in rows('frames.csv') if v['view']=='front' and v['pose'].startswith(m) and v['offset']=='0' and v['part']=='shirt'),key=lambda v:float(v['iou']))
 print(a['pose'],a['iou'],a['delta_width'])
