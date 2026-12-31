import subprocess as sp,csv
def run(*a):sp.run(['ffmpeg','-loglevel','error','-y',*a],check=True)
def check(path,n):
 count=int(sp.check_output(['ffprobe','-loglevel','error','-count_frames','-select_streams','v:0','-show_entries','stream=nb_read_frames','-of','csv=p=0',path]))
 assert count==n,(path,count)
vs='front left45 left90 left135 back right135 right90 right45'.split()
ms=list(csv.DictReader(open('motions.csv',encoding='utf-8-sig')))
def txt(t,x,y,size=24):
 return rf"drawtext=fontfile='C\:/Windows/Fonts/meiryo.ttc':text='{t}':fontsize={size}:fontcolor=white:x={x}:y={y}"
fx=''.join(f'[{i}:v]scale=480:374,pad=480:408:0:34:0x243048,'+txt(label,'(w-tw)/2',6,20)+f'[v{i}];' for i,label in enumerate('正面 左前45° 左側面 左後45° 背面 右後45° 右側面 右前45°'.split()))
fx+=''.join(f'[v{i}]' for i in range(8))+'xstack=inputs=8:layout=0_0|480_0|960_0|1440_0|0_408|480_408|960_408|1440_408,pad=1920:880:0:64:0x131C30'
for r in ms:
 a=int(r['start']);b=a+int(r['count'])-1
 fx+=','+txt(r['name']+rf"    F%{{eif\:n-{a}\:d\:3}}",30,15,30)+f":enable='between(n,{a},{b})'"
fx+=','+txt('瀬尾 凪    /    髪のみ    v3',1550,20,22)
for v in vs:check(v+'.mp4',511)
enc=['-c:v','libx264','-pix_fmt','yuv420p','-preset','veryfast','-crf','12','-movflags','+faststart']
run(*sum((['-i',v+'.mp4'] for v in vs),[]),'-filter_complex',fx,*enc,'all.mp4')
check('all.mp4',511)
for r in ms:
 a=int(r['start']);n=int(r['count']);p=r['motion']+'.mp4'
 run('-i','all.mp4','-vf',f'trim=start_frame={a}:end_frame={a+n},setpts=PTS-STARTPTS',*enc,p);check(p,n)
run('-i','bow.mp4','-vf','select=eq(n\,40),scale=1104:-2','-frames:v','1','deep.png')
fx='color=white:s=512x768:r=30,split[b0][b1];[b0][0:v]overlay=shortest=1:format=rgb,format=gbrp,split[l][x];[b1][1:v]overlay=shortest=1:format=rgb,format=gbrp,split[r][y];[x][y]blend=all_mode=difference,lutrgb=r=val*5:g=val*5:b=val*5[d];[l][r][d]hstack=inputs=3,crop=1536:424:0:0,pad=1536:480:0:56:0x21263B,'+txt(r"お礼    F%{eif\:n\:d\:3}",24,13)+','+txt('v2',415,13)+','+txt('v3',920,13)+','+txt('差分 ×5',1370,13)
run('-framerate','30','-i','../Motion2/front/bow-%03d.png','-framerate','30','-i','front/bow-%03d.png','-filter_complex',fx,*enc,'bow-diff.mp4')
check('bow-diff.mp4',81)
run('-i','bow-diff.mp4','-vf',"select='eq(n,16)+eq(n,40)+eq(n,56)',scale=780:-2,tile=1x3",'-frames:v','1','difference.png')
