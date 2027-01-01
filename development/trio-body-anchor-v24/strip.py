import subprocess as sp
for name,frames in [('turn',[399,405,411,417,420,423,426,429,435]),('mouth',[448,454,458,461,464,470,476,485,510])]:
 selector='+'.join('eq(n,'+str(i)+')' for i in frames)
 vf="vstack,select='"+selector+"',split=2[a][b];[a]crop=200:194:280:48[c];[b]crop=200:194:280:1064[d];[c][d]vstack,tile=9x1"
 sp.run(['ffmpeg','-y','-v','error','-threads','2','-i','../Trio23B/left90.mp4','-threads','2','-i','left90.mp4','-filter_complex',vf,'-frames:v','1',name+'-strip.png'],check=True)
