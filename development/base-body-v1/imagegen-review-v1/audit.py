import csv,sys,math,statistics as st,hashlib,json
from pathlib import Path
D=Path(sys.argv[1]);B=D/'base-body-v1/imagegen-keys-v1';V=D/'trio-key-art-v6'
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
def save(p,a):
 with open(p+'.csv','w',encoding='utf-8',newline='') as f:
  w=csv.DictWriter(f,fieldnames=list(a[0]),lineterminator='\n');w.writeheader();w.writerows(a)
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def blobs(s):return [list(map(float,k.split(':'))) for k in s.split('|') if k]
refs=[r for r in read(V/'raw.csv') if r['view']=='guide']
guides={z['pose']:z for z in read(D/'trio-key-art-v1/guides.csv')}
items=read(B/'manifest.csv')[8:];raw=read('raw.csv');bands=read('bands.csv')
assert len(items)==len(bands)==768 and len(raw)==1536
# Hand centre and approximate undirected axis, read from palms.png at height 320.
pts=[(68,164,-80),(85,124,-15),(85,124,-15),(85,124,-15),(85,124,-15),(85,124,-15),(85,124,-15),(85,124,-15),(85,122,-15),(85,122,-15),
(85,122,0),(85,112,-22),(92,91,-80),(92,79,-80),(77,69,-85),(75,60,-80),(70,65,85),(82,54,80),(74,54,52),(79,53,90),
(85,63,-70),(81,57,-80),(77,49,-85),(72,64,-85),(79,64,90),(74,64,90),(65,65,75),(56,65,80),(96,76,-65),(77,74,80),
(58,74,70),(25,101,-10),(25,101,-10),(30,124,-35),(30,124,-35),(38,142,-50),(51,161,-68),(51,161,-68),(74,163,75),
(58,142,-52),(65,162,-78),(65,162,-78),(63,160,86),(68,148,80),(67,141,70),(73,124,45),(59,118,10),(83,141,60),(68,145,78),(83,141,60),
(86,124,18),(77,115,25),(82,108,10),(82,108,10),(79,108,15),(72,108,5),(76,118,-82),(76,118,-82),(69,115,-55),(67,115,-45),
(80,112,10),(79,112,10),(75,113,-25),(70,114,-25),(56,113,-22),(82,108,15),(56,113,-22),(52,115,-15),(72,121,10),(68,129,-14)]
checks={z[66:]:z[:64] for z in (D.parent/'SHA256SUMS').read_text().splitlines()}
hands=[];views=[];steps=[];poses=[]
for i,ref in enumerate(refs):
 k=ref['pose'];m,f=k.split('-');f=int(f);start=i*8
 assert sha(V/'anchors'/(k+'.png'))==checks['development/trio-key-art-v6/anchors/'+k+'.png']
 if i<70:
  x,y,t=pts[i];x-=110
  X,Y,n,T=max([v for v in blobs(ref['skin']) if v[0]<-32 and v[1]>50],key=lambda v:v[2])
  X*=.8;Y*=.8
  hands.append(dict(pose=k,referenceFrame=ref['ref'],x=x,y=y,axis=t,refX=round(X,1),refY=round(Y,1),refAxis=T,dx=round(x-X,1),dy=round(y-Y,1),distance=round(math.hypot(x-X,y-Y),1),axisDiff=round(abs((T-t+90)%180-90),1)))
 for j in range(8):
  u=start+j;r=raw[u];a=items[u];b=bands[u];v=r['view'];initial=raw[u+768]
  assert k==a['pose']==r['pose']==b['pose'] and v==b['view']==a['view'] and sha(B/a['file'])==a['sha256']
  dots=blobs(r['dots']);feet=[z for z in blobs(r['skin']) if z[1]>290 and z[2]>85]
  knees=[z for z in dots if 197<=z[1]<=245 and z[2]>=12]
  row=dict(pose=k,view=v,refFrame=ref['ref'],refScope=ref['scope'],shared=a['sharedWith'],color=a['check'],initialFlags=a['initialCheck'] if a['initial'] else a['check'],headRatio=round(320/int(r['neckMin']),2) if m!='bow' else '',headX=r['headX'],headWidth=r['headWidth'],footSpan=r['footSpan'],feet='|'.join(':'.join(map(str,z)) for z in feet),holes=b['holes'])
  for name,lo,hi in [('shoulder',54,83),('elbow',92,125),('wristOrHip',129,169),('knee',197,245),('ankle',275,300)]:
   row[name]='|'.join(f'{x}:{y}' for x,y,*_ in dots if lo<=y<=hi)
  for side in 'RL':
   hip=b['hip'+side];ank=b['ankle'+side];z=''
   if hip and ank and len(knees) in [1,2] and (len(knees)==2 or j in [2,6]):
    z=sorted(knees)[int((side=='L')==(j in [0,1,7])) if len(knees)==2 else 0][1]
   row['thighY'+side]=round(z-int(hip),1) if z else ''
   row['shinY'+side]=round(int(ank)-z,1) if z else ''
  # Resting arm in front view. Only accept visible markers in narrow windows.
  for side,sign in [('R',-1),('L',1)]:
   chain=[]
   for xx,yy,dx,dy in [(26,64,6,6),(31,110,8,6),(41,150,9,6)]:
    pts0=[(x,y) for x,y,n,w,h,t in dots if abs(x*sign-xx)<dx and abs(y-yy)<dy and max(w,h)<=9 and min(w,h)>=3 and j in (0,4) and m!='bow' and not (side=='R' and m in ('wave','explain'))] if j==0 else []
    chain.append(min(pts0,key=lambda v:math.dist(v,(xx*sign,yy))) if pts0 else None)
   for z,name in enumerate(['upper','fore']):
    row[name+side]=round(math.dist(*chain[z:z+2]),1) if all(chain[z:z+2]) else ''
  views.append(row)
  if r['armDelta']:
   p=items[u-8];gap=f-int(p['pose'].split('-')[1])
   steps.append(dict(prev=p['pose'],pose=k,view=v,frames=gap,repeat=int(a['sha256']==p['sha256']),**{c+part:src[part+'Delta'] for c,src in [('selected',r),('initial',initial)] for part in ('head','arm','leg')}))
 q=views[-8:]
 poses.append(dict(pose=k,refFrame=ref['ref'],offset=int(ref['ref'])-f,shared=sum(bool(z['shared']) for z in q),colors=sum(bool(z['color']) for z in q),frontHead=q[0]['headRatio'],frontFoot=q[0]['footSpan'],armStepMax=max([float(x['selectedarm']) for x in steps[-8:] if x['pose']==k],default='')))
save('views',views);save('steps',steps);save('poses',poses);save('hands',hands)
assert len(steps)==720
print('offset',sum(bool(p['offset']) for p in poses),'holes',sum(int(p['holes']) for p in views))
for m in dict.fromkeys(r['pose'].split('-')[0] for r in views):
 ss=[r for r in steps if r['pose'].startswith(m)];hh=[r for r in hands if r['pose'].startswith(m)]
 print(m,sum(r['repeat'] for r in ss),sum(int(r['frames']==1 and float(r['selectedarm'])>35) for r in ss),[(k['prev'],k['pose'],k['view'],k['selectedarm']) for k in sorted(ss,key=lambda z:-float(z['selectedarm']))[:2]])
 if hh:print('median',st.median(z['distance'] for z in hh),[(r['pose'],r['dx'],r['dy'],r['axisDiff']) for r in sorted(hh,key=lambda z:-z['distance'])[:6]])
for k in ['upperL','foreL','upperR','foreR','headRatio','thighYR','shinYR','thighYL','shinYL']:
 z=sorted(r[k] for r in views if r['view']=='front' and not r['pose'].startswith('bow') and r[k]);print(k,len(z),z[0],st.median(z),z[-1])



labels={'wave':'あいさつ','explain':'説明','bow':'お礼','shift':'左右の重心移動','turn':'顔の左右往復','mouth':'口の開閉'}
notes={
'wave':[(13,'右手が原画より体側に近い。'),(33,'手を腰に当てている。右側面の共用と原画の手首角を確認。'),(37,'原画で右手が外に離れ始める。素体正面は腰に残り、左後ろ・背面はすでに上がる。'),(41,'原画の外への振り出しが小さく、手のひらを早く立てている。'),(49,'頬の横まで上がる。手と肩が重なり、動作側の関節印が隠れる。右側面の停止に注意。'),(56,'手が胸に戻るタイミングと指の開きに差。左後ろの手の高さを確認。'),(63,'降ろす腕に段差。右側面・背面の共用と手の外への張り出し不足に注意。'),(69,'両腕を下げる。直前は6コマ前のため途中の軌道は未判定。')],
'explain':[(10,'初動で右手が開き、次の動作点で下がる。'),(16,'右手が体側から上がる。左後ろと側面の肘の見え方を確認。'),(21,'F17で手が早く上がり、F18で腰に戻る。F20〜21は原画より内側。'),(26,'前に差し出す手の短縮が大きい。肘の隠れと掌の幅に注意。'),(30,'下向きの指先から掌を返す。右側面で前腕の角度が変わる。'),(37,'掌の向きが交互に変わり、F31〜32で正面の右手が内側へ寄る。'),(64,'戻りで掌を上に向けた状態が続く。原画では指先が下がる。')],
'bow':[(16,'原画は両手が内側。素体では両腕が体側に残る。'),(28,'頭の前方移動が小さく、側面で腕がほぼ垂直。'),(40,'左右側面の前傾はほぼ対称。斜め後ろは奥の袖が隠れ、正面は両手が膝に重なる。'),(56,'前傾が残る。斜め後ろの奥の袖は判定保留。'),(64,'正面で両手が離れ、側面は頭がまだ前方。原画の両手の寄せ方と差。')],
'shift':[(15,'足間隔が次の時刻より狭い。'),(28,'画面左に重心が移る。足幅も広がる。'),(50,'正面に戻る。足幅が開始時より広い。'),(68,'画面右への頭の移動が弱い。足の開きも変化。'),(85,'中央へ戻る。足の位置が開始時と異なる。')],
'turn':[(12,'正面に近い。'),(24,'F23と24の参照は同じ。素体の向きが1コマで変化。'),(48,'中央への復帰。肩の位置と腕の開きに差。'),(72,'右向きへの回転。F72は右向きだが原画より浅い。'),(84,'正面へ復帰。')],
'mouth':[(9,'開口は小さい。'),(13,'閉眼と小開口が見える。'),(20,'開口が進む。'),(36,'開口の山。顔の解像度差から唇や歯の形は要確認。'),(45,'口が小さくなる。'),(53,'閉口に戻る。微小な開きの差は判定困難。')]}
data=[]
for i,p in enumerate(poses):
 k=p['pose'];m,f=k.split('-');p['note']=next(t for end,t in notes[m] if int(f)<=end)
 data.append([p,items[i*8:i*8+8],hands[i] if i<70 else None,[s for s in steps if s['pose']==k],labels[m]])
save('poses',poses)
Path('index.html').write_text(Path('viewer.txt').read_text(encoding='utf-8-sig').replace('DATASET',json.dumps(data,ensure_ascii=False)),encoding='utf8')
