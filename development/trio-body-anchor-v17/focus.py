import csv,subprocess as sp,sys
from pathlib import Path
d=Path(sys.argv[1])
def run(a):sp.run(['ffmpeg','-v','error','-y',*a],check=True)
args=[]
for i,(v,m,f) in enumerate([('right90','bow',40),('left90','wave',34),('left90','explain',13),('left90','bow',34),('right45','turn',72)]):
 r=f if i!=3 else 28
 run(['-i',str(d/f'trio-key-art-v6/full/{m}-{r:03}-{v}.png'),'-vf','scale=300:420:force_original_aspect_ratio=decrease,pad=300:420:(ow-iw)/2:(oh-ih)/2:white',f'r{i}.png'])
 run(['-i',f'{m}-{v}.mp4','-vf',f'select=eq(n\\,{f}),scale=300:402,pad=300:420:0:9:white','-frames:v','1',f'm{i}.png'])
 args+=['-i',f'r{i}.png','-i',f'm{i}.png']
run(args+['-filter_complex',';'.join(f'[{2*i}][{2*i+1}]vstack[x{i}]' for i in range(5))+';[x0][x1][x2][x3][x4]hstack=5,scale=1200:-1','focus.png'])
