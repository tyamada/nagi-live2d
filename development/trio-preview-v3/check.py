import subprocess as sp,json
def check(k,n):
 f=k+'.mp4'
 s=json.loads(sp.check_output(['ffprobe','-v','error','-show_streams','-of','json',f]))['streams'][0]
 print(k,s['nb_frames'],s['duration'],s['avg_frame_rate'])
 assert (s['width'],s['height'],s['nb_frames'],s['r_frame_rate'])==(1920,1080,str(n),'30/1')
 data=sp.check_output(['ffmpeg','-v','error','-xerror','-i',f,'-f','framemd5','-']).decode()
 rows=[line.split(',')[-1] for line in data.splitlines() if not line.startswith('#')]
 assert len(rows)==n
 return rows
assert sum([check(k,n) for k,n in zip('wave explain bow shift turn mouth'.split(),[82,85,81,103,97,63])],[])==check('Nagi-Trio-Color-v3',511)
