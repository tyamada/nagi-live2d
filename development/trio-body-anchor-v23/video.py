import csv,subprocess as sp,concurrent.futures as ft
from pathlib import Path
views='front left45 left90 left135 back right135 right90 right45'.split()
motions=list(csv.DictReader(open('motions.csv',encoding='utf-8-sig')))
def run(args):sp.run(['ffmpeg','-v','error','-y',*args],check=True)
inputs=[];filters=[]
for i,v in enumerate(views):
 inputs+=['-threads','1','-i',v+'.mp4']
 filters.append(f"[{i}:v]scale=380:508,pad=380:540:0:32:0x1c3040,drawtext=fontfile='C\\:/Windows/Fonts/segoeui.ttf':text={v.upper()}:fontsize=18:fontcolor=white:x=14:y=4[v{i}]")
filters.append(''.join(f'[v{i}]' for i in range(8))+'xstack=inputs=8:layout='+'|'.join(str(i%4*380)+'_'+str(i//4*540) for i in range(8)))
enc=['-c:v','libx264','-preset','veryfast','-crf','14','-pix_fmt','yuv420p','-movflags','+faststart']
run(inputs+['-filter_complex_threads','4','-filter_complex',';'.join(filters),*enc,'-threads','6','eight.mp4'])
def check(name,n):
 count=int(sp.check_output(['ffprobe','-v','error','-select_streams','v:0','-count_frames','-show_entries','stream=nb_read_frames','-of','csv=p=0',name]))
 assert count==n,name
def split(v):
 src=v+'.mp4';check(src,511)
 for r in motions:
  a,n=int(r['start']),int(r['count']);fn=r['motion']+('-'+v if v!='eight' else '')+'.mp4'
  run(['-threads','1','-i',src,'-vf',f'trim=start_frame={a}:end_frame={a+n},setpts=PTS-STARTPTS','-frames:v',str(n),*enc,'-threads','2',fn]);check(fn,n)
 print(v,flush=True)
with ft.ThreadPoolExecutor(4) as ex:list(ex.map(split,['eight']+views))
run(['-i','eight.mp4','-vf',"select=eq(n\\,207)",'-frames:v','1','bow.png'])
