from pathlib import Path
import subprocess as sp,csv
def rgba(p):
 return sp.check_output(['ffmpeg','-v','error','-i',str(p),'-frames:v','1','-pix_fmt','rgba','-f','rawvideo','-'])
for f,s in [('Proof','proof'),('NagiFace-v2','053')]:
 a,b=rgba(f+'.psd'),rgba('states/'+s+'.png')
 assert len(a)==len(b)==520*462*4
 n=sum(a[i+3]!=b[i+3] or b[i+3]>0 and a[i:i+3]!=b[i:i+3] for i in range(0,len(a),4))
 print(f,n)
 assert not n
for r in csv.DictReader(open('layers.csv')):
 if r['id'].endswith('Pupil'):
  x=int(r['x'])+(int(r['w'])-1)/2
  y=int(r['y'])+(int(r['h'])-1)/2
  print(r['id'],x,y)
  assert (x,y)==(220 if 'R_' in r['id'] else 300,194)
assert all(int(r['missingVisiblePixels'])==0 for r in csv.DictReader(open('checks.csv')))
