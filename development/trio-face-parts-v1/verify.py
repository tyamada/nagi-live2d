from pathlib import Path
import subprocess as sp,csv,hashlib,sys
dev=Path(sys.argv[1])
def pixels(p):
 return sp.check_output(['ffmpeg','-v','error','-i',str(p),'-frames:v','1','-pix_fmt','rgba','-f','rawvideo','-'])
with open('sources.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow('pose sourceSHA256 psdSHA256 alphaDiff semiTransparent'.split())
 for r in csv.DictReader(open('checks.csv')):
  k=r['pose'];p=Path('psd',k+'.psd');a=dev/'trio-key-art-v6/full'/(k+'-front.png')
  im=pixels(k+'.png');psd=pixels(p)
  assert len(im)==len(psd)
  diff=sum(x!=y for x,y in zip(im[3::4],psd[3::4]))
  print(k,diff,sum(0<x<255 for x in im[3::4]))
  if k=='mouth-053':
   assert pixels(a)==pixels('restored.png')
   assert all(x==y for i,(x,y) in enumerate(zip(im,psd)) if im[i//4*4+3])
  w.writerow([k,*[hashlib.sha256(z.read_bytes()).hexdigest() for z in [a,p]],diff,sum(0<x<255 for x in im[3::4])])
  assert diff==0
