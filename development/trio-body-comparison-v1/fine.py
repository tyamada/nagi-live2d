import subprocess as sp,sys
with sp.Popen(['ffmpeg','-loglevel','error','-i',sys.argv[1]+'/trio-body-review-v1/all.mp4','-f','rawvideo','-pix_fmt','bgr24','-'],stdout=sp.PIPE) as a,sp.Popen(['java','-Xmx1200m','Metrics'],stdin=a.stdout,stdout=sp.PIPE) as b:
 b.wait()
assert a.returncode==b.returncode==0
