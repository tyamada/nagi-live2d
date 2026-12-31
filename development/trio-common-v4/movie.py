import subprocess as sp,sys
from pathlib import Path
for ref in ([1] if 'refs' in sys.argv else [0] if 'grid' in sys.argv else [0,1]):
 name='reference.mp4' if ref else 'review.mp4'
 with sp.Popen(['java','-Xmx600m','Panels',sys.argv[1]]+(['art'] if ref else []),stdout=sp.PIPE) as p:
  sp.run(('ffmpeg -v error -y -f rawvideo -pix_fmt bgr24 -s '+('1728x568 -r 1' if ref else '1088x692 -r 30')+' -i - -c:v libx264 -threads 3 -crf 13 -preset veryfast -pix_fmt yuv420p -movflags +faststart '+name).split(),stdin=p.stdout,check=True)
 assert p.returncode==0
 assert int(sp.check_output(['ffprobe','-v','error','-count_frames','-select_streams','v','-show_entries','stream=nb_read_frames','-of','csv=p=0',name]))==(96 if ref else 511)
