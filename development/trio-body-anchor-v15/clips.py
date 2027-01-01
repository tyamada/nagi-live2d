import csv,subprocess as sp
def check(p,n):
 assert int(sp.check_output(['ffprobe','-v','error','-select_streams','v:0','-count_frames','-show_entries','stream=nb_read_frames','-of','csv=p=0',p]))==n
check('all.mp4',511)
for r in csv.DictReader(open('motions.csv',encoding='utf-8-sig')):
 a,n=int(r['start']),int(r['count'])
 p=r['motion']+'.mp4'
 sp.run(['ffmpeg','-v','error','-y','-i','all.mp4','-vf',f'trim=start_frame={a}:end_frame={a+n},setpts=PTS-STARTPTS','-an','-c:v','libx264','-crf','13','-preset','veryfast','-pix_fmt','yuv420p','-movflags','+faststart',p],check=True)
 check(p,n);print(p,n)
