from measure import *
import subprocess as sp,struct
def main():
 a=refs('front')
 with open('ref.bin','wb') as g:
  for v in views:
   d=refs(v)
   for p in a:
    u=bytearray(51200)
    for j,z in enumerate(d[p]):
     for x in pix(z):
      assert 0<=x<51200
      u[x]|=1<<j
    g.write(u)
 with open('timing.txt','w',encoding='utf8') as f:
  for r in read('motions.csv'):
   m=r['motion'];end=int(r['count'])-1
   marks={int(k.split('-')[1]):list(a).index(k) for k in a if k.startswith(m+'-')};marks[0]=marks[end]=0
   for i in range(end+1):
    k=min(marks,key=lambda j:(abs(i-j),j))
    print(r['name'],i,marks[k],('同時刻' if k==i else '近接')+(' F%03d'%k if marks[k] else ' 待機') if marks[k] else '待機参照',file=f)
 sp.run(['javac','-encoding','UTF-8','Review.java'],check=True)
 with sp.Popen(['java','-Xmx512m','Review'],stdout=sp.PIPE) as proc:
  sp.run('ffmpeg -loglevel error -y -f rawvideo -s 2048x1080 -pix_fmt bgr24 -r 30 -i - -c:v libx264 -preset veryfast -crf 13 -pix_fmt yuv420p -movflags +faststart review.mp4'.split(),stdin=proc.stdout,check=True)
 assert not proc.wait()
 sp.run('ffmpeg -loglevel error -y -i review.mp4 -vf select=eq(n\,207),scale=1200:-2 -frames:v 1 bow.png'.split(),check=True)
if __name__=='__main__':main()
