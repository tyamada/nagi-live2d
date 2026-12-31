from pathlib import Path
import subprocess as sp,csv,sys
d=Path(sys.argv[1])
assert Path('preview.bgr').stat().st_size==592*794*3*511
sp.run("ffmpeg -y -v error -f rawvideo -pix_fmt bgr24 -s 592x794 -r 30 -i preview.bgr -c:v libx264 -crf 10 -threads 5 -preset veryfast -pix_fmt yuv420p -movflags +faststart all.mp4".split(),check=True)
def hashes(f):
 return [l.split()[-1] for l in sp.check_output(['ffmpeg','-v','error','-i',f,'-f','framemd5','-']).splitlines() if not l.startswith(b'#')]
all=hashes('all.mp4');assert len(all)==511
i=0
for m,n in zip('wave explain bow shift turn mouth'.split(),[82,85,81,103,97,63]):
 sp.run(f'ffmpeg -y -v error -i all.mp4 -vf trim=start_frame={i}:end_frame={i+n},setpts=PTS-STARTPTS -c:v libx264 -crf 0 -preset veryfast -movflags +faststart {m}.mp4'.split(),check=True)
 assert hashes(m+'.mp4')==all[i:i+n];i+=n
