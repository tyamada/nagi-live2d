import subprocess as sp,sys
a=sp.Popen(['java','-Xmx2g','Trio',sys.argv[1],'render'],stdout=sp.PIPE)
sp.run('ffmpeg -v error -y -f rawvideo -pix_fmt bgr24 -s 1920x1080 -r 30 -i - -c:v libx264 -threads 6 -preset fast -crf 14 -pix_fmt yuv420p -movflags +faststart Nagi-Trio.mp4'.split(),stdin=a.stdout,check=True)
assert a.wait()==0
