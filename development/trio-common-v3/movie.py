from pathlib import Path
import subprocess as sp, os
font=(Path(os.environ["WINDIR"])/"Fonts/arial.ttf").as_posix().replace(":",r"\:")
args=['ffmpeg','-y','-v','error']
filters=[]
for i,(n,label) in enumerate(zip(['../Common2/front','front','left45','right90'],['Common v2','Common v3','Left 45','Right 90'])):
 args+=['-i',n+'.mp4']
 filters.append(f"[{i}:v]crop=394:414:{[100,100,48,168][i]}:0,pad=394:458:0:44:color=0x1c3046,drawtext=fontfile='{font}':fontsize=22:fontcolor=white:x=18:y=9:text='{label}'[p{i}]")
filters.append('[p0][p1][p2][p3]hstack=inputs=4')
sp.run(args+['-filter_complex',';'.join(filters),'-c:v','libx264','-preset','veryfast','-crf','13','-movflags','+faststart','review.mp4'],check=True)
for f in ['review.mp4','front.mp4','left45.mp4','right90.mp4']:
 assert int(sp.check_output(['ffprobe','-v','error','-count_frames','-select_streams','v','-show_entries','stream=nb_read_frames','-of','csv=p=0',f]))==511
