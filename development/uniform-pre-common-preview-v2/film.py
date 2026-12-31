import subprocess as sp,csv,gzip
def run(*a):sp.run(['ffmpeg','-loglevel','error','-y',*a],check=True)
def check(path,n):
 count=int(sp.check_output(['ffprobe','-loglevel','error','-count_frames','-select_streams','v:0','-show_entries','stream=nb_read_frames','-of','csv=p=0',path]))
 assert count==n,(path,count)
vs='front left45 left90 left135 back right135 right90 right45'.split()
ms=list(csv.DictReader(open('motions.csv',encoding='utf-8-sig')))
def txt(t,x,y,size=24):
 return rf"drawtext=fontfile='C\:/Windows/Fonts/meiryo.ttc':text='{t}':fontsize={size}:fontcolor=white:x={x}:y={y}"
fx='scale=1920:1200:flags=lanczos,pad=1920:1264:0:64:0x14243A'
for i,label in enumerate('正面 左前45° 左側面 左後45° 背面 右後45° 右側面 右前45°'.split()):
 x=i%4*480;y=64+i//4*600
 fx+=f',drawbox=x={x}:y={y}:w=480:h=40:color=0x354963:t=fill,'+txt(label,f'{x+240}-tw/2',y+6,22)
for r in ms:
 a=int(r['start']);b=a+int(r['count'])-1
 fx+=','+txt(r['name']+rf"    F%{{eif\:n-{a}\:d\:3}}",30,12,30)+f":enable='between(n,{a},{b})'"
fx+=','+txt('瀬尾 凪     /     制服 v2      正面メッシュ ＋ 7方向の立体投影',1210,16,22)
enc=['-c:v','libx264','-threads','6','-pix_fmt','yuv420p','-preset','veryfast','-crf','13','-movflags','+faststart']
streams=[gzip.open(v+'.rgb.gz') for v in vs]
# Use area resampling of the larger front render to keep fine lines legible.
front=sp.Popen(['ffmpeg','-v','error','-i','front.mp4','-vf','format=rgb24,crop=800:1000:0:72,scale=231:289:flags=area,pad=260:340:15:35:white,crop=260:320:0:0','-pix_fmt','rgb24','-f','rawvideo','-'],stdout=sp.PIPE)
streams[0].close();streams[0]=front.stdout
order=open('order.txt','w')
for r in ms:
 p=r['motion']+'.mp4';n=int(r['count']);print("file '"+p+"'",file=order)
 cmd=['ffmpeg','-v','error','-y','-f','rawvideo','-pix_fmt','rgb24','-s','1024x640','-r','30','-i','-','-vf',fx.replace("eif\\:n-","eif\\:n+"+r['start']+"-").replace("between(n,","between(n+"+r['start']+","),*enc,p]
 proc=sp.Popen(cmd,stdin=sp.PIPE)
 for t in range(n):
  a=[z.read(260*320*3) for z in streams]
  assert all(len(x)==249600 for x in a)
  proc.stdin.write(b''.join(a[k+i][j+6:j+774] for k in (0,4) for j in range(0,249600,780) for i in range(4)))
 proc.stdin.close();assert proc.wait()==0
 check(p,n)
assert not front.stdout.read() and front.wait()==0
order.close()
run('-f','concat','-safe','0','-i','order.txt','-c','copy','-movflags','+faststart','all.mp4')
check('all.mp4',511);check('front.mp4',511)
run('-i','bow.mp4','-vf',"select='eq(n,40)',scale=1200:-2",'-frames:v','1','deep.png')
