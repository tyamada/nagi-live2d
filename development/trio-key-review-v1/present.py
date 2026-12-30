from pathlib import Path
import csv,json
def read(n):return list(csv.DictReader(open(n+'.csv')))
rows=read('views');steps=read('steps')
names=['あいさつ','説明','お礼','左右の重心移動','顔の左右往復','口の開閉']
def note(m,f):
 if m=='wave':
  if f==13:return '右手は下方。側面では奥側の手と脚が接近。次点まで13コマ。'
  if f<34:return '腰に右手。左側面・左後ろは手が身頃や後ろ髪に隠れる。'+('閉眼と開口を確認。' if f>=31 else '右前の肘の張り出しに注意。')
  if f<41:return '右前45°で腕が体を横切る位置と外へ伸びる位置が交互に現れる。F35→36→37→38の手の軌道を再確認。'
  if f<49:return '右手が頬の横へ。側面・斜め後ろで指の広がりと髪による遮蔽に差。'
  if f<54:return '正面よりも手が高い方向あり。F51だけ前側の既存4方向の手が下がり、F52で戻る。'
  if f==54:return '正面自体が前後の正面より手を高く描く。7方向との差だけでは検出しにくい。'
  if f==55:return '右前45°で右腕が画面左へ。次のF56で肩からの接続が崩れる。'
  if f==56:return '右前45°で伸ばした袖の下に、同じ肩から下がるように見える袖と手がある。'
  if f in [57,59,60,61,62,69]:return '右前45°で右腕が下がり、左腕が動くように見える。正面・背面の右手と不整合。'
  if f==58:return '右前45°は右腕が胸の前を横切る。F57と59は左腕に切り替わる。'
  return '右前45°で手が反対端へ移る。新作正面の手は参照F62より高い。'
 if m=='explain':
  if f<19:return 'F11・14・17の既存側面と新作で袖の前後位置、後ろ髪の量、靴の向きが切り替わる。'
  if f<=21:return '手の差し出し。F20は背面・右後ろで正面より手が高い。'
  if f<29:return '右手を上向きに開く。右前45°で掌の短縮と指の向きに差。'
  if f<=37:return '右前45°で掌の左右位置と傾きが振れる。F28〜32で特に顕著。側面の髪と袖の境界も確認。'
  return '右手を戻す区間。次点との間隔が広く、掌の角度と手首の連続性は中間コマ未確認。'
 if m=='bow':return {16:'両手を下ろした浅い前傾。後ろ髪で肩が隠れる。',28:'前傾が深まる。左右側面で長い横髪と袖の離れ方に差。',40:'閉眼と前傾の頂点。背面では髪が腰帯を覆う。側面で背中からの髪の離れ方を確認。',56:'戻りで開眼・開口。F28に近いが髪の反りや袖との重なりが異なる。',64:'上体が戻る。後ろ髪・両手が体側に近づく。'}[f]
 if m=='shift':return '正面と背面で腰の横移動を反転して比較。'+('背面で振幅が弱い。左右斜め前で髪の長さとスカート幅が切り替わる。' if f in [28,68] else '中央付近。肩と腰の傾きが小さく、方向間の作画差に注意。')
 if m=='turn':return {12:'小さな左向き。正面のみ上半身。',23:'左向き。左側面では顔が隠れるが、左後ろ45°で顔が再び見える。',24:'直前と同じ左向きのはずが右前45°で鼻の向きが飛ぶ。側面も顔の見え方が変化。',36:'正面は左向きから戻るが側面では真横に近い。',48:'正面に戻る。側面の耳と横髪を基準に前後を比較。',60:'正面参照に比べ新作正面で右向きが弱い。',72:'右側面では顔が隠れるが、右後ろ45°で顔が再び見える。',84:'右向きから戻る。側面の顔と後ろ髪の輪郭に切り替わり。'}[f]
 return {9:'小開口。横顔では口の線が小さい。',13:'前側5方向で閉眼と小開口。',20:'開眼。斜めと横で正面より口が大きく見える。',28:'大開口。前側5枚はF36と同一。斜め後ろの口に注目。',36:'前側5方向でF28と同じ開口だが斜め後ろでは口が見えにくくなる。',45:'正面は小開口。左右斜め・側面では閉じて見える。',48:'口が細い線に移行。',53:'閉口。背面では開閉を判定できない。'}[f]
data=[]
for i in range(96):
 t=rows[8*i:8*i+8];k=t[0]['pose'];m,n=k.split('-');f=int(n)
 data.append([k,t[0]['guideFrame'],note(m,f),[[r[x] for x in ['view','source','scope','handX','handY','dyFront','axis']] for r in t]])
Path('index.html').write_text("""<!doctype html><html lang="ja"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>凪｜8方向の整合性検査</title><style>
body{font:15px/1.6 system-ui;color:#142b45;background:#f2f5fa;margin:2vw auto;width:96%;max-width:1550px}h1{font-size:23px}button,select,a{font:inherit;color:inherit;background:white;border:1px solid #d7dfe9;padding:5px 10px;border-radius:7px;text-decoration:none}button{cursor:pointer}nav{display:flex;gap:7px;flex-wrap:wrap}p{padding:12px;background:#e0f3f0;border-left:4px solid teal}section{display:grid;grid-template-columns:repeat(9,minmax(115px,1fr));gap:5px;overflow:auto}article{background:white;padding:4px;text-align:center;border-radius:6px}article:first-child{background:#dce8fa}article a{display:block;padding:0;border:none}img{width:100%;height:29vh;object-fit:contain}small{font-size:12px;display:block}footer{margin:16px 0}summary{cursor:pointer}</style>
<h1>瀬尾 凪　比較用原画 v1 の検査</h1><nav><select id="mo"></select><button id="prev">← 前</button><select id="tm"></select><button id="next">次 →</button><a id="faces">顔の一覧</a><a id="body">全身の一覧</a><a href="views.csv">方向別</a><a href="steps.csv">前後差</a></nav>
<p id="note"></p><section id="grid"></section><footer>左端は参照正面。各画像を選ぶと原寸表示。数値は全高400換算の手候補の横位置・高さ・長軸角（水平基準）。背面や遮蔽部では別の手を拾う場合があります。顔の一覧・全身の一覧は選択時刻を含む8行です。</footer>
<h3>同じ方向の前後を確認　<select id="view"></select></h3><div id="seq" style="display:flex;gap:6px"></div>
<script>
const [names,data]=CONTENT,dirs=['正面','左前45°','左側面','左後ろ45°','背面','右後ろ45°','右側面','右前45°'],e=id=>document.getElementById(id),mo=e('mo'),tm=e('tm'),v=e('view'),ms=[...new Set(data.map(x=>x[0].split('-')[0]))];
names.forEach((n,i)=>mo.add(new Option(n,ms[i])));dirs.forEach((n,i)=>v.add(new Option(n,i)));v.value=7;
const url=(k,r)=>'../trio-key-art-v1/full/'+k+'-'+r[0]+'.png',pic=(p,l,d='')=>'<article>'+l+'<a href="'+p+'"><img src="'+p+'"></a><small>'+d+'</small></article>';
function show(i){i=Math.min(95,Math.max(i,0));let [k,ref,n,rr]=data[i],m=k.split('-')[0];mo.value=m;tm.replaceChildren();data.forEach(([a],j)=>{if(a.startsWith(m+'-'))tm.add(new Option('F'+a.slice(-3)+'　'+(+a.slice(-3)/30).toFixed(3)+'秒',j))});tm.value=i;
e('grid').innerHTML=pic('anchors/'+k+'.png','参照 F'+ref)+rr.map((r,j)=>pic(url(k,r),dirs[j],({new:'新作',existing:'既存',recovered:'再収録'})[r[1]]+(r[2]=='crop'?'・上半身':'')+(r[3]?'<br>x '+r[3]+'　y '+r[4]+'<br>'+r[6]+'°':''))).join('');
e('note').textContent=n;e('faces').href='face'+Math.floor(i/8)+'.jpg';e('body').href='grid'+Math.floor(i/8)+'.jpg';
e('seq').innerHTML=data.slice(Math.max(0,i-2),i+3).filter(([a])=>a.startsWith(m+'-')).map(([a,b,c,t])=>pic(url(a,t[v.value]),(k==a?'◆ ':'')+'F'+a.slice(-3))).join('');location.hash=k}
mo.onchange=()=>show(data.findIndex(([a])=>a.startsWith(mo.value+'-')));v.onchange=tm.onchange=()=>show(+tm.value);e('prev').onclick=()=>show(+tm.value-1);e('next').onclick=()=>show(+tm.value+1);show(location.hash?data.findIndex(([k])=>k==location.hash.slice(1)):29)
</script></html>""".replace('CONTENT',json.dumps([names,data],ensure_ascii=False)),encoding='utf8')
