import subprocess as sp,sys
with sp.Popen(['ffmpeg','-loglevel','error','-i',sys.argv[1]+'/trio-body-review-v1/all.mp4','-f','rawvideo','-pix_fmt','bgr24','-'],stdout=sp.PIPE) as a,sp.Popen(['java','-Xmx1200m','Study'],stdin=a.stdout,stdout=sp.PIPE) as b:
 sp.run('ffmpeg -v error -y -f rawvideo -s 1560x1024 -r 30 -pix_fmt bgr24 -i - -c:v libx264 -threads 5 -preset veryfast -crf 13 -pix_fmt yuv420p -movflags +faststart compare.mp4'.split(),stdin=b.stdout,check=True)
assert a.returncode==b.returncode==0
