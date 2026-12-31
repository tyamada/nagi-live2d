from pathlib import Path
import csv,subprocess as sp,sys
d=Path(sys.argv[1]);p=d/'base-body-v1/mesh-v17';src=p/'preview.mp4'
def hashes(path):
 return [x.split()[-1] for x in sp.check_output(['ffmpeg','-v','error','-xerror','-i',path,'-f','framemd5','-']).splitlines() if not x.startswith(b'#')]
allframes=hashes(src);assert len(allframes)==511
rows=list(csv.DictReader(open(p/'frames.csv')))[1:]
k=0
for name,n in zip('wave explain bow shift turn mouth'.split(),[82,85,81,103,97,63]):
 assert [int(x['frame']) for x in rows[k:k+n] if x['motion']==name]==list(range(n))
 path='old-'+name+'.mp4'
 sp.run(['ffmpeg','-y','-v','error','-i',src,'-vf',f'trim=start_frame={k}:end_frame={k+n},setpts=PTS-STARTPTS','-c:v','libx264','-crf','0','-preset','veryfast','-movflags','+faststart',path],check=True)
 assert hashes(path)==allframes[k:k+n];k+=n
sp.run(['ffmpeg','-y','-v','error','-i',src,'-i',d/'trio-body-review-v1/all.mp4','-filter_complex','[1:v]scale=592:794:flags=lanczos,setsar=1[b];[0:v][b]hstack=inputs=2','-c:v','libx264','-crf','13','-preset','veryfast','-pix_fmt','yuv420p','-movflags','+faststart','before-after.mp4'],check=True)
assert len(hashes('before-after.mp4'))==k
