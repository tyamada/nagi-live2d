import csv,hashlib,json,sys
from pathlib import Path
from collections import Counter
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
def save(p,a):
 with open(p,'w',encoding='utf-8',newline='') as f:
  w=csv.DictWriter(f,fieldnames=list(a[0]),lineterminator='\n');w.writeheader();w.writerows(a)
D=Path(sys.argv[1]); B=D/'base-body-v1/imagegen-keys-v1'
items=read(B/'manifest.csv');assert len(items)==776
sets={'hair':'fringe short long back'.split(),'uniform':'shirt skirt ribbon socks shoes'.split()}
sha=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
info={};dataset=[];allrows=[];todo=[]
for group,parts in sets.items():
 folder=Path(group)
 for sheet in (folder/'tiles').glob('*/cells.csv'):
  for row in read(sheet):info[(group,sheet.parent.name,int(row['row']),int(row['col']))]=row
repairs={}
for r in read("hair/repairs.csv"):
 key=("hair",r["name"],int(r["row"]),int(r["col"]))
 if key in info and not info[key]["edge"] and not info[key]["legCheck"]:
  repairs.setdefault((r["part"],r["pose"],r["view"]),key[1:])
for n,a in enumerate(items):
 i,j=divmod(n,8);pose=a['pose'];v=a['view'];body=a['initial'] or a['file']
 if not a['initial']:assert sha(B/body)==a['sha256']
 entry=[pose,v,body,[]]
 for group,parts in sets.items():
  for m,part in enumerate(parts):
   if not i:
    s,y,x=('front',0,m) if not j else ('pair',j-3,m) if j in [3,4] and group=='uniform' else ('rearFix',0,m) if j==5 and (Path(group)/'rearFix.png').exists() else ('idle',m,j)
   else:s,y,x=part+str((i-1)//4),(i-1)%4,j
   if (group,s+'wide',y,x) in info and info[group,s,y,x]['edge'] and not info[group,s+'wide',y,x]['edge']:s+='wide'
   if group=="hair" and info.get((group,s,y,x),{}).get("legCheck"):
    s,y,x=repairs.get((part,pose,v),(s,y,x))
   if s in ["fix1","fix2"] or s=="fix0" and x>=4:
    arm=("hair","arm"+s[-1],y,x)
    if arm in info and not info[arm]["edge"] and not info[arm]["legCheck"]:s=arm[1]
   key=(group,s,y,x);p=Path(group,'tiles',s,str(y)+'-'+str(x)+'.png')
   rec=dict(group=group,part=part,pose=pose,view=v)
   if key not in info or not p.is_file():
    todo.append(dict(**rec,sheet=s));entry[3].append(None);continue
   z=info[key];assert int(z['pixels'])>0
   rec.update(file=p.as_posix(),sheet=group+'/'+s+'.png',sha256=sha(p),**z)
   clip=p.with_suffix('.clip');poly=''
   if clip.exists() and z['edge']:
    poly=','.join(str(round(100*int(x)/int(z['w']),2))+'% '+str(round(100*int(y)/int(z['h']),2))+'%' for x,y in (pair.split(',') for pair in clip.read_text().split()))
   allrows.append(rec);entry[3].append([rec['file'],z['edge'],z['legCheck'],poly])
 entry.append(a["file"]);dataset.append(entry)
for group in sets:
 q=[z for z in allrows if z['group']==group]
 if not q:continue
 save(group+'/manifest.csv',q)
 print(group,len(q),len(set(x['sha256'] for x in q)),Counter(z['legCheck'] for z in q),Counter(z['edge'] for z in q))
 print('edge candidates',Counter(z['sheet'] for z in q if z['edge']).most_common(12))
if todo:save('pending.csv',todo)
else:Path('pending.csv').write_text('group,part,pose,view,sheet\n')
print('remaining',len(todo))
if Path('viewer.txt').is_file():Path('index.html').write_text(Path('viewer.txt').read_text(encoding='utf-8-sig').replace('INPUT_DATA',json.dumps(dataset,separators=(',',':'))),encoding='utf8')
