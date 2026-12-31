import csv,json,hashlib,sys,math
from pathlib import Path
from collections import defaultdict,Counter
from statistics import median
D=Path(sys.argv[1]);B=D/'base-body-v1/imagegen-keys-v47';H=Path('.')
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
def save(p,q):
 with open(p+'.csv','w',encoding='utf8',newline='') as f:
  w=csv.DictWriter(f,fieldnames=q[0],lineterminator='\n');w.writeheader();w.writerows(q)
orig=read(D/'base-body-v1/imagegen-keys-v1/manifest.csv');q=read('measure.csv');b=read(B/'manifest.csv');h=read(H/'manifest.csv')
assert len(q)==len(h)==3104 and len(b)==776
assert len(set((a['pose'],a['view'],a['part']) for a in h))==3104
sha=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
for a in b:assert sha(B/a['file'])==a['sha256']
runs=defaultdict(lambda:defaultdict(list))
for l in open('stripes.tmp'):
 i,y,x,w,t=map(int,l.split(','));runs[i][y].append((x,w,t))
tracks=[];steps=[];times=[];data=[];prev={};marks=Counter()
for i,(r,a) in enumerate(zip(q,h)):
 pose,v,p=r['pose'],r['view'],r['part'];mo=pose.split('-')[0];base=b[i//4]
 assert (pose,v,p)==(a['pose'],a['view'],a['part']) and (pose,v)==(base['pose'],base['view'])
 assert sha(D/a['file'][3:] if a['file'].startswith('../') else Path(a['file']))==a['sha256']
 masks=set();lines=[]
 for y,row in runs[i+1].items():
  used=set()
  for x,w,t in sorted(row,key=lambda z:-z[1]):
   masks.update((u,y) for u in range(x,x+w))
   mid=x+w/2
   options=[]
   for j in range(len(lines)-1,-1,-1):
    if j in used:continue
    Y,X,W,T=lines[j][-1]
    if 1<=y-Y<=2 and T==t and abs(mid-X)<=max(2.5,(W+w)/2):options.append((abs(mid-X)+y-Y,j))
   if options:j=min(options)[1]
   else:j=len(lines);lines.append([])
   lines[j].append((y,mid,w,t));used.add(j)
 assert len(masks)==int(r['area'])
 n=0
 for seq in lines:
  if len(seq)<5:continue
  n+=1;y,x,w,t=seq[0];Y,X,W,_=seq[-1]
  tracks.append(dict(id=i+1,pose=pose,view=v,part=p,strip=n,tone=t,x0=x,y0=y,x1=X,y1=Y,arc=round(sum(math.dist(a[:2],b[:2]) for a,b in zip(seq,seq[1:])),1),maxWidth=max(pt[2] for pt in seq),path='|'.join('%d:%g:%d'%u[:3] for u in seq)))
 flags=[];jump=''
 if not masks:flags.append('色未検出')
 if abs(int(r['dx']))>=6:flags.append('頭位置')
 if a['edge']:flags.append('端部')
 if a['file'].startswith('../component-imagegen-v1/') and v=='left135' and pose in ['wave-030','wave-037']:flags.append('腕の時相')
 if a['file'].startswith('../component-imagegen-v1/') and pose=='turn-024' and p=='long' and v=='front':flags.append('顔向き')
 if v=='back' and p=='back' and int(r['top'])>=18:flags.append('後頭部')
 key=(mo,v,p)
 if key in prev:
  u,m=prev[key];gap=int(pose[-3:])-int(u['pose'][-3:]);assert gap>0
  jump=round(100*len(m^masks)/len(m|masks),1) if m|masks else ''
  diff=lambda k:int(r[k])-int(u[k]) if r[k] and u[k] else ''
  fl=[]
  if bool(masks)!=bool(m):fl.append('出現消失')
  if abs(diff('tip') or 0)>=15:fl.append('下端差')
  if abs(diff('top') or 0)>=15:fl.append('上端差')
  if abs(diff('peakWidth'))>=12:fl.append('幅差')
  if abs(diff('dx'))>=6:fl.append('頭位置差')
  flags+=fl
  steps.append(dict(id=i+1,prev=u['pose'],pose=pose,view=v,part=p,frames=gap,topDiff=diff('top'),tipDiff=diff('tip'),widthDiff=diff('peakWidth'),areaDiff=diff('area'),headShiftDiff=diff('dx'),alignedMaskDiff=jump,flags='・'.join(fl)))
 prev[key]=r,masks
 marks.update(flags)
 r.update(id=i+1,tracks=n,flags='・'.join(flags),image=a['file'],body=base['file'],initial='../imagegen-keys-v1/'+orig[i//4]['file'])
 data.append([pose,v,p,a['file'],base['file'],r['initial'],r['dx'],r['top'],r['tip'],r['peakWidth'],n,jump,r['flags'],a['v1'],a['v2'],a['v3'],a['v4'],a['v5'],a['v6'],a['v7'],a['v8'],a['v9'],a['v10'],a['v11'],a['v12'],a['v13'],a['v14'],a['v15'],a['v16'],a['v17'],a['v19'],a['v20'],a['v21']])
for i in range(0,len(q),32):
 for k in range(4):
  rows=q[i+k:i+32:4]
  ext=lambda k:'|'.join(r[k] or '-' for r in rows)
  times.append(dict(pose=rows[0]['pose'],part=rows[0]['part'],dx=ext('dx'),top=ext('top'),tip=ext('tip'),width=ext('peakWidth'),overlap=ext('bodyOverlap'),flagged='|'.join(r['view']+'='+r['flags'] for r in rows if r['flags'])))
assert len(steps)==2880
for s,l in [('images',q),('strands',tracks),('steps',steps),('views',times)]:save(s,l)
print(marks,len(tracks))
for p in ('fringe','short','long','back'):
 z=[r for r in steps if r['part']==p];print(p,Counter(t for r in z for t in r['flags'].split('・')),sum(bool(r['flags']) for r in z))
 print([(r['prev'],r['pose'],r['view'],r['tipDiff']) for r in sorted(z,key=lambda r:-abs(r['tipDiff'] or 0))[:4]])
print(Counter(r['view'] for r in q if '頭位置' in r['flags'].split('・')))
print(Counter(r['pose'].split('-')[0] for r in steps if r['flags']))
if Path('viewer.txt').exists():Path('index.html').write_bytes(Path('viewer.txt').read_text(encoding='utf-8-sig').replace('DATASET',json.dumps(data,ensure_ascii=False,separators=(',',':'))).encode())
