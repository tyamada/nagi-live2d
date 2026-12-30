from pathlib import Path
import csv,json,hashlib,sys
D=Path(sys.argv[1]);B=D/'base-body-v1'
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def write(p,rows):
 with open(p,'w',newline='',encoding='utf8') as f:
  w=csv.DictWriter(f,fieldnames=rows[0]);w.writeheader();w.writerows(rows)
idle={r['view']:r for r in read(B/'motion-v1/manifest.csv') if r['motion']=='idle'}
refs=read(D/'trio-key-art-v6/mapping.csv')
views=[r['view'] for r in refs[:8]]
data=[];out=[]
for i,v in enumerate(views):
 a=idle[v];assert sha(B/'motion-v1'/a['path'])==a['sha256']
 out.append(dict(pose='idle',view=v,file=a['path'],sha256=a['sha256'],source='existing',row='',column='',check=''))
cells=read('cells.csv')
import shutil
assert len(cells)==992 and len(refs)==768
Path('keys').mkdir(exist_ok=True)
def pick(i,j):
 s,r=divmod(i,4)
 if i<=7 and j in (3,4,6):
  if i and j==6:return 30,0,6
  return 24,0 if not i else min(3,(i+1)//2),j
 if 8<=i<=31:
  h=0 if i<=11 or i>=26 else 1 if i<=15 or i>=22 else 2
  if j==3:return 29,h,3+i%3
  if i<=19 and j==4:return 28,h,4
  if j==6:return 25,1+h,6
  if i==28 and j==1:return 25,1,j
  if i==31 and j in (0,1):return 26,0,j
 if 32<=i<=35:
  if j==3:return 29,3,3+i%3
  if j==4:return 28,3,4
  return 26,[0,1,1,2][r],j
 if 36<=i<=39 and j in (3,6):
  if i==38:return 24,0,j
  if i==39:return 27,3,j
  return (29,3,3+i%3) if j==3 else (26,2,j)
 if i==47 and j in (0,1):return 12,1,j
 if 64<=i<=67 and j in (1,6,7):return (13,2+r,j) if r<2 and j!=6 else (27,1+int(r>=2),j)
 if i in (68,69):return 27,2+i-68,j
 return s,r,j
for n,r in enumerate(refs):
 i,j=divmod(n,8)
 k,y,x=pick(i,j)
 c=cells[32*k+8*y+x]
 assert (int(c['sheet']),int(c['row']),int(c['col']))==(k,y,x) and r['view']==views[j]
 pose=r['motion']+'-'+r['frame'].zfill(3)
 p=Path('keys',pose+'-'+views[j]+'.png')
 shutil.copyfile(f'art/{4*k+y}-{x}.png',p)
 out.append(dict(pose=pose,view=views[j],file=p.as_posix(),sha256=sha(p),source=f'sheets/s{k}.png',row=y+1,column=x+1,check=c['warning']))
seen={}
for a in out:
 a['sharedWith']=seen.get(a['sha256'],'')
 seen.setdefault(a['sha256'],a['pose'])
print(len(seen)-8)
assert len(set(x['pose'] for x in out))==97
Path('first').mkdir(exist_ok=True)
for n,a in enumerate(out):
 a['initial']=''
 a['initialCheck']=''
 if n>=8:
  i,j=divmod(n-8,8)
  q=Path(f'art/{i}-{j}.png')
  if sha(q)!=a['sha256']:
   dest=Path('first',Path(a['file']).name)
   shutil.copyfile(q,dest)
   a['initial']=dest.as_posix()
   a['initialCheck']=cells[n-8]['warning']
assert len({sha(Path(a['initial'] or a['file'])) for a in out[8:]})==768
write('manifest.csv',out)
for i in range(97):
 q=out[8*i:8*i+8];data.append([q[0]['pose'],[x['file'] for x in q],[x['check']+(' 共用 '+x['sharedWith'] if x['sharedWith'] else '') for x in q],[x['initial'] or x['file'] for x in q],[x['initialCheck'] if x['initial'] else x['check'] for x in q]])
Path('index.html').write_text(Path('page.txt').read_text(encoding='utf-8-sig').replace('DATASET',json.dumps(data)),encoding='utf8')
