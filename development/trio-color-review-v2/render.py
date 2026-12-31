from pathlib import Path
import csv,sys,subprocess as sp,os,hashlib,json
out=Path.cwd()
src=Path(sys.argv[1]).resolve()/'trio-angles-v2'
media=out
side=len(sys.argv)>2
if side:
 out=out/'other'
 out.mkdir(exist_ok=True)
views=['left135','right90','right135'] if side else ['left45','front','right45']
motions=dict(wave='あいさつ',explain='説明',bow='お礼',shift='左右の重心移動',turn='顔の左右往復',mouth='口の開閉')
rows=list(csv.DictReader(open(src/'frames.csv',encoding='utf-8-sig')))
fonts=Path(os.environ['WINDIR'])/'Fonts'
def run(*cmd):
 sp.run(['ffmpeg','-loglevel','error','-y',*cmd],cwd=fonts,check=True)
def label(s,x,y,size,color,bold=True):
 return "drawtext=fontfile=meiryo%s.ttc:text='%s':x=%s:y=%s:fontsize=%d:fontcolor=0x%s"%('b' if bold else '',s,x,y,size,color)
offset=0
clips=[]
for idx,(m,title) in enumerate(motions.items(),1):
 counts=[ [int(a['frame']) for a in rows if a['motion']==m and a['view']==v] for v in views ]
 n=len(counts[0]);assert n>0 and all(q==list(range(n)) for q in counts)
 args=[];chains=[]
 for j,v in enumerate(views):
  args+=['-i',str(media/(v+'.mp4'))]
  chains.append(f'[{j}:v]trim=start_frame={offset}:end_frame={offset+n},setpts=PTS-STARTPTS,pad=632:794:20:0:white[s{j}]')
 chain=['[s0][s1][s2]hstack=inputs=3,pad=1920:1080:12:168:0xeff3f5','drawbox=x=0:y=0:w=1920:h=104:c=0x182d40:t=fill',label('NAGI',46,25,40,'8DE3D8'),label('原画着色版 v2    /    3方向',212,33,27,'f3f8fc'),label(f'{idx:02d}    {title}','(w-text_w)/2',26,36,'ffffff'),label(r'F%{eif\:n\:d\:3}  /  '+f'F{n-1:03d}',1510,30,30,'ffffff'),label('30 fps',1777,35,23,'8DE3D8')]
 for j,name in enumerate(['左後ろ 45°','右側面','右後ろ 45°'] if side else ['左前 45°','正面','右前 45°']):
  center=328+632*j
  chain.append(label(name,f'{center}-text_w/2',119,25,'203b50'))
  if j:chain.append(f'drawbox=x={12+j*632-1}:y=168:w=2:h=794:c=0xd8e2e6:t=fill')
 for j,t in enumerate(motions.values()):
  col='007a71' if idx==j+1 else '607385'
  chain+=[f'drawbox=x={24+314*j}:y=985:w=300:h=5:c=0x{col}:t=fill',label(t,f'{174+314*j}-text_w/2',1010,24,col,idx==j+1)]
 path=out/(m+'.mp4')
 run(*args,'-filter_complex',';'.join(chains+[','.join(chain)]),'-an','-c:v','libx264','-preset','veryfast','-crf','15','-pix_fmt','yuv420p','-movflags','+faststart',str(path))
 print(m,n,flush=True);clips.append([m,title,offset,n]);offset+=n
assert offset==511
(out/'list.txt').write_bytes(''.join(f"file '{m}.mp4'\n" for m in motions).encode())
run('-f','concat','-i',str(out/'list.txt'),'-c','copy','-movflags','+faststart',str(out/'Nagi-6motions.mp4'))
def verify(name,n):
 f=str(out/(name+'.mp4'))
 data=json.loads(sp.check_output(['ffprobe','-v','error','-show_streams','-of','json',f]))['streams']
 assert len(data)==1
 a=data[0];assert (a['width'],a['height'],a['r_frame_rate'],int(a['nb_frames']))==(1920,1080,'30/1',n)
 lines=sp.check_output(['ffmpeg','-v','error','-xerror','-i',f,'-f','framemd5','-']).splitlines()
 q=[x.split()[-1] for x in lines if not x.startswith(b'#')]
 assert len(q)==n
 return q
assert sum((verify(m,n) for m,t,start,n in clips),[])==verify('Nagi-6motions',511)
with open('motions.csv','w',encoding='utf8',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['motion','name','start','count']);w.writerows(clips)
print('511 frames verified')
