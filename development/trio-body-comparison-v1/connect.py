import subprocess as sp,sys
with sp.Popen(['ffmpeg','-loglevel','error','-i',sys.argv[1]+'/trio-body-review-v1/all.mp4','-f','rawvideo','-pix_fmt','bgr24','-'],stdout=sp.PIPE) as a:
 sp.run(['java','Join'],stdin=a.stdout,check=True)
