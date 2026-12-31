from pathlib import Path
import csv,subprocess as sp,hashlib
def run(*a):
 sp.run(['ffmpeg','-loglevel','error','-y',*a],check=True)
def hashes(f):
 return [l.split()[-1] for l in sp.check_output(['ffmpeg','-v','error','-i',f,'-f','framemd5','-']).splitlines() if not l.startswith(b'#')]
rows=list(csv.DictReader(open('motions.csv',encoding='utf-8-sig')))
timeline=[]
def encode(fn):
 return ['-c:v','libx264','-pix_fmt','yuv420p','-crf','11','-preset','veryfast','-movflags','+faststart',fn]
with open('clips.txt','w') as clips:
 for r in rows:
  m=r['motion'];n=int(r['count'])
  print(m,n,len({hashlib.sha256(p.read_bytes()).digest() for p in Path('front').glob(m+'-*.png')}),flush=True)
  run('-framerate','30','-i',f'front/{m}-%03d.png','-filter_complex','color=white:s=512x768:r=30[bg];[0:v]crop=512:768:0:0[fg];[bg][fg]overlay=shortest=1:format=rgb',*encode(m+'.mp4'))
  h=hashes(m+'.mp4');assert len(h)==n
  timeline.extend(h);print("file '"+m+".mp4'",file=clips)
run('-f','concat','-safe','0','-i','clips.txt','-c','copy','-bsf:v','setts=pts=PTS+N*512-DTS-1024:dts=N*512-1024:duration=512','-movflags','+faststart','all.mp4')
assert hashes('all.mp4')==timeline

labels=',pad=1536:832:0:64:white,drawbox=x=0:y=0:w=1536:h=64:c=0x21233E:t=fill'
for r in rows:
 a=int(r['start']);b=a+int(r['count'])-1
 labels+=rf",drawtext=fontfile='C\:/Windows/Fonts/meiryo.ttc':text='{r['name']}   F%{{eif\:n-{a}\:d\:3}}':fontsize=28:fontcolor=white:x=24:y=18:enable='between(n,{a},{b})'"
for x,label in [(390,'修正前'),(900,'修正後'),(1360,'差分 × 6')]:
 labels+=rf",drawtext=fontfile='C\:/Windows/Fonts/meiryo.ttc':text='{label}':fontsize=23:fontcolor=white:x={x}:y=20"
for r in rows:
 m=r['motion']
 fx="color=white:s=512x768:r=30,split[b0][b1];[0:v]crop=512:768:336:16[a];[b0][a]overlay=shortest=1:format=rgb,format=gbrp,split[l][x];[b1][1:v]overlay=shortest=1:format=rgb,format=gbrp,split[r][y];[x][y]blend=all_mode=difference,lutrgb=r='val*6':g='val*6':b='val*6'[d];[l][r][d]hstack=inputs=3"
 run('-framerate','30','-i',f'../front/{m}-%03d.png','-framerate','30','-i',f'front/{m}-%03d.png','-filter_complex',fx,*encode(m+'-diff.mp4'))
with open('diff.txt','w') as fp:
 for r in rows:print("file '"+r['motion']+"-diff.mp4'",file=fp)
run('-f','concat','-safe','0','-i','diff.txt','-vf','setpts=N/(30*TB)'+labels,*encode('compare.mp4'))
assert len(hashes('compare.mp4'))==511
run('-i','compare.mp4','-vf',"select='eq(n,41)+eq(n,105)+eq(n,484)',scale=630:-2,tile=1x3",'-frames:v','1','check.png')
