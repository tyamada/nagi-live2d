import csv,sys,gzip,struct,math,statistics,collections,hashlib
from pathlib import Path
d=Path(sys.argv[1]);hair=d/'hair-imagegen-v22';body=d/'base-body-v1/imagegen-keys-v47';cloth=d/'uniform-imagegen-v11'
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
views='front left45 right45 left135 right135 right90 left90 back'.split()
for folder in (body,hair,cloth):
 for r in read(folder/'manifest.csv'):
  if r['view'] in views:assert hashlib.sha256((folder/r['file']).read_bytes()).hexdigest()==r['sha256']
groups=collections.defaultdict(dict)
for r in read(hair/'images.csv'):groups[r['view'],r['pose']][r['part']]=r
garments=collections.defaultdict(dict)
for r in read(cloth/'images.csv'):garments[r['view'],r['pose']][r['part']]=r
hands={int(r['frame']):int(r['xOffset']) for r in read(body/'hand48.csv') if r['source']=='v47'}
arm=[l.split() for l in Path('arm.txt').read_text().splitlines()]
for a in arm:
 f=int(a[0]);g=garments['left45','wave-%03d'%f]['shirt']
 if f in hands:a[5]=str(hands[f]+140)
 if 37<=f<=41:
  for i in (1,3):
   x,y=map(int,a[i:i+2])
   pairs=[tuple(map(int,z.replace('>',':').split(':'))) for z in g['markers'].split('|')]
   l,m,u,w=min(pairs,key=lambda z:math.hypot(z[0]-x,z[1]-y))
   assert math.hypot(x-l,y-m)<2
   a[i:i+2]=[str((l+u)/2),str((m+w)/2)]
Path('targets.txt').write_text(''.join(' '.join(a)+'\n' for a in arm))
with open('guides.txt','w') as o:
 for (v,p),a in groups.items():
  if v not in views:continue
  vals=[]
  for k in ('fringe','short','long','back'):
   b=a[k];base=groups[v,'idle'][k]
   vals.extend([(float(b[x])-float(base[x]) if b[x] and base[x] else 0.) for x in ('dx','tip','area')])
  for part in ['shirt','ribbon','skirt','socks','shoes']:
   vals.append(float(garments[v,p][part]['width'])/max(1,float(garments[v,'idle'][part]['width']))-1)
  print(v,p,*vals,file=o)
with gzip.open(d/'hair-motion-v18/ribbons.csv.gz','rt') as g:
 surface={(r['pose'],r['view'],r['bone'],int(r['station'])):float(r['depth']) for r in csv.DictReader(g) if int(r['station'])%4==0}
with gzip.open(d/'hair-motion-v17/bones.csv.gz','rt') as z,gzip.open(d/'hair-motion-v19/offsets.bin.gz') as f,open('nodes.txt','w') as o:
 it=csv.DictReader(z)
 for a in read(d/'hair-motion-v19/contact.csv'):
  vals=struct.unpack('>129f',f.read(516))
  for i in range(17):
   r=next(it);assert (a['pose'],a['view'],a['bone'])==(r['pose'],r['view'],r['bone'])
   if r['view'] in views and r['bone'] in ('B2','B6'):
    print(r['view'],r['pose'],r['art'],i,r['screenX'],r['screenY'],surface[r['pose'],r['view'],r['bone'],i*4]+vals[i*8],file=o)
  if a['view'] in views and a['bone'] in ('B2','B6'):assert all(float(a[k])<.0001 for k in ('torso','neck','upper','forearm','hand','leg'))
print('checked')
