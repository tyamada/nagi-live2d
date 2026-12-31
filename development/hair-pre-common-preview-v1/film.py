from pathlib import Path
import csv,subprocess as sp,hashlib
def run(*a):
 sp.run(['ffmpeg','-loglevel','error','-y',*a],check=True)
def hashes(f):
 return [l.split()[-1] for l in sp.check_output(['ffmpeg','-v','error','-i',f,'-f','framemd5','-']).splitlines() if not l.startswith(b'#')]
rows=list(csv.DictReader(open('motions.csv',encoding='utf-8-sig')))
assert Path('front.csv').read_bytes()==Path('colors.csv').read_bytes()
bounds=list(csv.DictReader(open('front.csv')))
assert len(bounds)==511
for r in bounds:
 assert int(r['left'])>336 and int(r['right'])<847 and int(r['top'])>16 and int(r['bottom'])<783 and r['strands']=='24'
timeline=[]
def encode(fn):
 return ['-c:v','libx264','-pix_fmt','yuv420p','-crf','11','-preset','veryfast','-movflags','+faststart',fn]
with open('clips.txt','w') as clips:
 for r in rows:
  m=r['motion'];n=int(r['count'])
  print(m,n,len({hashlib.sha256(p.read_bytes()).digest() for p in Path('front').glob(m+'-*.png')}),flush=True)
  run('-framerate','30','-i',f'front/{m}-%03d.png','-filter_complex','color=white:s=512x768:r=30[bg];[0:v]crop=512:768:336:16[fg];[bg][fg]overlay=shortest=1:format=rgb',*encode(m+'.mp4'))
  h=hashes(m+'.mp4');assert len(h)==n
  timeline.extend(h);print("file '"+m+".mp4'",file=clips)
run('-f','concat','-safe','0','-i','clips.txt','-c','copy','-bsf:v','setts=pts=PTS+N*512-DTS-1024:dts=N*512-1024:duration=512','-movflags','+faststart','all.mp4')
assert hashes('all.mp4')==timeline

labels=',pad=1024:832:0:64:white,drawbox=x=0:y=0:w=1024:h=64:c=0x21233E:t=fill'
for r in rows:
 a=int(r['start']);b=a+int(r['count'])-1
 labels+=rf",drawtext=fontfile='C\:/Windows/Fonts/meiryo.ttc':text='{r['name']}   F%{{eif\:n-{a}\:d\:3}}':fontsize=28:fontcolor=white:x=24:y=18:enable='between(n,{a},{b})'"
labels+=r",drawtext=fontfile='C\:/Windows/Fonts/meiryo.ttc':text='原画着色   /   毛束の色分け':fontsize=21:fontcolor=white:x=w-tw-24:y=21"
with sp.Popen(['ffmpeg','-loglevel','error','-y','-i','all.mp4','-f','image2pipe','-framerate','30','-c:v','png','-i','-','-filter_complex','color=white:s=512x768:r=30[bg];[1:v]crop=512:768:336:16[fg];[bg][fg]overlay=shortest=1:format=rgb[c];[0:v][c]hstack=shortest=1'+labels,*encode('compare.mp4')],stdin=sp.PIPE) as proc:
 for r in bounds:proc.stdin.write(Path('colors',r['motion']+'-%03d.png'%int(r['frame'])).read_bytes())
assert proc.returncode==0 and len(hashes('compare.mp4'))==511
run('-i','compare.mp4','-vf',"select='eq(n,41)+eq(n,107)+eq(n,207)+eq(n,333)+eq(n,375)+eq(n,493)',scale=408:-1,tile=3x2",'-frames:v','1','check.png')
