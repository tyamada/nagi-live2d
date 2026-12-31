import concurrent.futures,subprocess as sp
from pathlib import Path
def run(v):
 sp.run(['java','-Xmx650m','-XX:ActiveProcessorCount=2','Angle',v],check=True)
 assert Path(v+'.bgr').stat().st_size==592*460*3*511
 sp.run(('ffmpeg -v error -y -f rawvideo -pix_fmt bgr24 -s 592x460 -r 30 -i '+v+'.bgr -c:v libx264 -threads 3 -crf 11 -preset veryfast -pix_fmt yuv420p -movflags +faststart '+v+'.mp4').split(),check=True)
if __name__=='__main__':
 with concurrent.futures.ThreadPoolExecutor(4) as pool:list(pool.map(run,'front right90 left90 back left45 right45 right135 left135'.split()))
