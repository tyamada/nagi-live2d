import subprocess as sp
a=sp.Popen('ffmpeg -loglevel error -i ../TrioPreview3/Nagi-Trio-Color-v3.mp4 -pix_fmt bgr24 -f rawvideo -'.split(),stdout=sp.PIPE)
b=sp.Popen('java -Xmx1g Compare'.split(),stdin=a.stdout,stdout=sp.PIPE)
a.stdout.close()
sp.run('ffmpeg -y -loglevel error -f rawvideo -s 1344x720 -r 30 -pix_fmt bgr24 -i - -c:v libx264 -crf 14 -preset veryfast -pix_fmt yuv420p -movflags +faststart compare.mp4'.split(),stdin=b.stdout,check=True)
assert b.wait()==a.wait()==0
