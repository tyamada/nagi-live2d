from pathlib import Path
import csv,json
def read(n):return list(csv.DictReader(open(n+'.csv')))
rows=read('views');steps=read('steps')
names=['あいさつ','説明','お礼','左右の重心移動','顔の左右往復','口の開閉']
def note(m,f):
 if m=='wave':
  if f==13:return '右手は下方。側面では奥側の手と脚が接近。次点まで13コマ。'
  if f<34:return '腰に右手。左側面・左後ろは手が身頃や後ろ髪に隠れる。'+('閉眼と開口を確認。' if f>=31 else '右前の肘の張り出しに注意。')
  if f<41:return '右前45°の手を画面左側に統一。F34の頭部と髪を調整し、F33〜35の横移動を分散、F39〜40は手の高さと肘の曲げを調整。'
  if f<49:return '頬の横で手を振る。左後ろF45・46で振る手を頬側に戻した。肩と袖は重なる。'
  if f<55:return '指を開いて手を下げる。F50右前の手をF49とF51の間に配置。F54正面の跳ねを縮小。'
  if f<64:return '右前45°で右袖から伸びる手を追跡。F56の重複を解消。F58→59で指を閉じる速さとF61の肘に注意。'
  return '体側に戻る。右前45°で右手の指先を下向きに調整。'
 if m=='explain':
  if f<19:return '右手を前へ。F11・14・17の斜め前と側面を再選定し、肘と髪の切替を抑制。'
  if f<=21:return '手の差し出し。F20背面と斜め後ろの高さを調整。'
  if f<27:return '掌を開く。側面で髪に隠れる肘と手首の奥行きに差。'
  if f<=34:return '右前45°の手を画面左に維持。F29の掌の角度を調整。F28〜30で指を徐々に開き、素体の手首から中指先への方向に合わせた。'
  return '手を戻す。主要点の間隔が広い部分は中間軌道未確認。'
 if m=='bow':return {16:'両手を下ろした浅い前傾。後ろ髪で肩が隠れる。',28:'前傾が深まる。左右側面で長い横髪と袖の離れ方に差。',40:'閉眼と前傾の頂点。背面では髪が腰帯を覆う。側面で背中からの髪の離れ方を確認。',56:'戻りで開眼・開口。F28に近いが髪の反りや袖との重なりが異なる。',64:'上体が戻る。後ろ髪・両手が体側に近づく。'}[f]
 if m=='shift':return '正面と背面で腰の横移動を反転して比較。'+('背面の振幅を拡大。左右斜め前の後ろ髪と裾を再選定。' if f in [28,68] else '中央付近。肩と腰の傾きが小さく、方向間の作画差に注意。')
 if m=='turn':return {12:'小さな左向き。正面のみ上半身。',23:'左向き。左右の斜め前と側面を全身に統一。左側面と左後ろ45°で顔が髪に隠れる。',24:'F23の左向きを維持。左後ろに頬が少し戻る。正面のみ上半身から全身への画角差あり。',36:'正面は左向きから戻るが側面では真横に近い。',48:'正面に戻る。側面の耳と横髪を基準に前後を比較。',60:'正面の耳を見せ、顎を右へ。右側面は横髪で頬が隠れる。',72:'側面と斜め前を全身に統一。右側面と右後ろ45°で髪が頬を覆う。',84:'右向きから戻る途中。左前45°の頬と髪の広がりを調整。F60より右側面で頬を少し見せた。'}[f]
 return {9:'小開口。横顔では口の線が小さい。',13:'前側5方向で閉眼と小開口。',20:'開眼。斜め前と横の開口を抑え、腰近くまで髪を表示。',28:'大開口。斜め前と側面で胸元まで表示。前側5枚はF36と同一。斜め後ろはF36の髪の遮蔽を共用。',36:'前側5方向と斜め後ろ2方向はF28と同一。背面は別の絵。',45:'正面は小開口。左右斜め前と側面の小開口を保ち、画角を調整。',48:'口が細い線に移行。',53:'閉口。背面では開閉を判定できない。'}[f]
data=[]
for i in range(96):
 t=rows[8*i:8*i+8];k=t[0]['pose'];m,n=k.split('-');f=int(n)
 data.append([k,t[0]['guideFrame'],note(m,f),[[r[x] for x in ['view','source','scope','handX','handY','dyFront','axis']] for r in t]])
Path('index.html').write_text("""<!doctype html><html lang="ja"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>凪｜8方向の整合性検査</title><style>
body{font:15px/1.6 system-ui;color:#142b45;background:#f2f5fa;margin:2vw auto;width:96%;max-width:1550px}h1{font-size:23px}button,select,a{font:inherit;color:inherit;background:white;border:1px solid #d7dfe9;padding:5px 10px;border-radius:7px;text-decoration:none}button{cursor:pointer}nav{display:flex;gap:7px;flex-wrap:wrap}p{padding:12px;background:#e0f3f0;border-left:4px solid teal}section{display:grid;grid-template-columns:repeat(9,minmax(115px,1fr));gap:5px;overflow:auto}article{background:white;padding:4px;text-align:center;border-radius:6px}article:first-child{background:#dce8fa}article a{display:block;padding:0;border:none}img{width:100%;height:29vh;object-fit:contain}small{font-size:12px;display:block}footer{margin:16px 0}summary{cursor:pointer}</style>
<h1>瀬尾 凪　比較用原画 v6 の検査</h1><nav><select id="mo"></select><button id="prev">← 前</button><select id="tm"></select><button id="next">次 →</button><a id="old">同時刻のv5</a><a id="faces">顔の一覧</a><a id="body">全身の一覧</a><a href="views.csv">方向別</a><a href="steps.csv">前後差</a></nav>
<p id="note"></p><section id="grid"></section><footer>左端は参照正面。各画像を選ぶと原寸表示。数値は全高400換算の手候補の横位置・高さ・長軸角（水平基準）。背面や遮蔽部では別の手を拾う場合があります。顔の一覧・全身の一覧は選択時刻を含む8行です。</footer>
<h3>同じ方向の前後を確認　<select id="view"></select></h3><div id="seq" style="display:flex;gap:6px"></div>
<script>
const [names,data]=CONTENT,dirs=['正面','左前45°','左側面','左後ろ45°','背面','右後ろ45°','右側面','右前45°'],e=id=>document.getElementById(id),mo=e('mo'),tm=e('tm'),v=e('view'),ms=[...new Set(data.map(x=>x[0].split('-')[0]))];
names.forEach((n,i)=>mo.add(new Option(n,ms[i])));dirs.forEach((n,i)=>v.add(new Option(n,i)));v.value=7;
const url=(k,r)=>'full/'+k+'-'+r[0]+'.png',pic=(p,l,d='')=>'<article>'+l+'<a href="'+p+'"><img src="'+p+'"></a><small>'+d+'</small></article>';
function show(i){i=Math.min(95,Math.max(i,0));let [k,ref,n,rr]=data[i],m=k.split('-')[0];mo.value=m;tm.replaceChildren();data.forEach(([a],j)=>{if(a.startsWith(m+'-'))tm.add(new Option('F'+a.slice(-3)+'　'+(+a.slice(-3)/30).toFixed(3)+'秒',j))});tm.value=i;
e('grid').innerHTML=pic('anchors/'+k+'.png','参照 F'+ref)+rr.map((r,j)=>pic(url(k,r),dirs[j],({kept:'v5維持',hold:'F36と共通',redrawn:'v6描き直し',alternate:'再選定',new:'v1新作',existing:'既存',recovered:'再収録'})[r[1]]+(r[2]=='crop'?'・上半身':'')+(r[3]?'<br>x '+r[3]+'　y '+r[4]+'<br>'+r[6]+'°':''))).join('');
e('old').href='../trio-key-art-v5/index.html#'+k;e('note').textContent=n;e('faces').href='face'+Math.floor(i/8)+'.jpg';e('body').href='grid'+Math.floor(i/8)+'.jpg';
e('seq').innerHTML=data.slice(Math.max(0,i-2),i+3).filter(([a])=>a.startsWith(m+'-')).map(([a,b,c,t])=>pic(url(a,t[v.value]),(k==a?'◆ ':'')+'F'+a.slice(-3))).join('');location.hash=k}
mo.onchange=()=>show(data.findIndex(([a])=>a.startsWith(mo.value+'-')));v.onchange=tm.onchange=()=>show(+tm.value);e('prev').onclick=()=>show(+tm.value-1);e('next').onclick=()=>show(+tm.value+1);show(location.hash?data.findIndex(([k])=>k==location.hash.slice(1)):29)
</script></html>""".replace('CONTENT',json.dumps([names,data],ensure_ascii=False)),encoding='utf8')
