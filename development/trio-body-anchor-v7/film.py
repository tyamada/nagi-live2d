import csv, shutil
with open("surface.csv") as stream:
 rows=list(csv.DictReader(stream))
assert len(rows)==511 and len(set(r['pose'] for r in rows))==511
assert all(int(r['hiddenPixels'])==0 for r in rows)
print("culled",sum(int(r['culledTriangles']) for r in rows))
shutil.copyfile("outer.mp4","all.mp4")
import subprocess as sp
def hashes(f):
 return [l.split()[-1] for l in sp.check_output(['ffmpeg','-v','error','-i',f,'-f','framemd5','-']).splitlines() if not l.startswith(b'#')]
all=hashes('all.mp4');assert len(all)==511
i=0
for m,n in zip('wave explain bow shift turn mouth'.split(),[82,85,81,103,97,63]):
 sp.run(f'ffmpeg -y -v error -i all.mp4 -vf trim=start_frame={i}:end_frame={i+n},setpts=PTS-STARTPTS -c:v libx264 -crf 0 -preset veryfast -movflags +faststart {m}.mp4'.split(),check=True)
 assert hashes(m+'.mp4')==all[i:i+n];i+=n

assert i==511
sp.run(['ffmpeg','-v','error','-y','-i','all.mp4','-vf',"select='eq(n,0)+eq(n,41)+eq(n,54)+eq(n,107)+eq(n,118)+eq(n,207)+eq(n,276)+eq(n,375)+eq(n,493)',scale=520:292,tile=3x3",'-frames:v','1','check.png'],check=True)
