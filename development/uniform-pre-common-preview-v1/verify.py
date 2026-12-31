from pathlib import Path
import csv,subprocess as sp,json
counts=dict(wave=82,explain=85,bow=81,shift=103,turn=97,mouth=63)
def check(m,n):
 s=json.loads(sp.check_output(f'ffprobe -v error -count_frames -select_streams v:0 -show_streams -of json {m}.mp4'.split()))['streams'][0]
 assert (int(s['nb_read_frames']),s['r_frame_rate'],s['width'],s['height'])==(n,'30/1',1920,1080),m
rows=list(csv.DictReader(open('review.csv')))
assert len(rows)==511
for m,n in counts.items():
 a=[r for r in rows if r['id'].startswith(m)]
 print(m,len(set(r['rgbaHash'] for r in a)),min(int(r['left']) for r in a),min(int(r['top']) for r in a),max(int(r['right']) for r in a),max(int(r['bottom']) for r in a))
 assert len(a)==n
 check(m,n)
Path('order.txt').write_text(''.join("file '"+m+".mp4'\n" for m in counts))
sp.run('ffmpeg -v error -y -f concat -safe 0 -i order.txt -c copy -movflags +faststart all.mp4'.split(),check=True)
check('all',511)
sp.run(['ffmpeg','-v','error','-y','-i','all.mp4','-vf',"select='eq(n,41)+eq(n,107)+eq(n,207)+eq(n,322)+eq(n,375)+eq(n,493)',scale=480:270,tile=2x3",'-frames:v','1','check.png'],check=True)
