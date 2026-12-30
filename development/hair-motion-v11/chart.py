from pathlib import Path
import sys,csv
src=Path(sys.argv[1])/'hair-motion-v10'
out=['<svg xmlns="http://www.w3.org/2000/svg" width="960" height="560" viewBox="0 0 960 560" font-family="Yu Gothic, sans-serif" fill="#18314e"><rect width="960" height="560" fill="#f3f7fa"/>']
def text(x,y,s,n=16,c='#18314e'):
 out.append(f'<text x="{x}" y="{y}" font-size="{n}" fill="{c}">{s}</text>')
text(48,42,'凪 ｜ お礼　後ろ髪10束・8方向の各コマの最大値',22)
for folder,color,label,x in [(src,'#c05a33','v10',726),(Path('.'),'#007974','v11',821)]:
 text(x,42,'● '+label,18,color)
 rows=list(csv.DictReader(open(folder/'continuity.csv')))
 for j,(col,title,lo,hi,scale) in enumerate([('bindMaxPx','制御ボーンと毛束面の中心線の距離（px）',0,80,24),('surfaceTipAcc','起き上がり後半の毛先の二階差分（px / コマ²）',55,79,1.2)]):
  y=252+j*245
  if folder==src:
   text(48,y-158,title,18)
   for t in [0,.5,1]:
    z=y-134*t
    text(43,z+5,f'{t*scale:g}',14)
    out.append(f'<path d="M85 {z}H914" stroke="#cdd8e2"/>')
   for t in range(5):text(70+207*t,y+24,'F'+str(int(lo+(hi-lo)*t/4)),14)
  points=[]
  for i in range(lo,hi+1):
   val=max(float(r[col]) for r in rows if int(r['frame'])==i)
   points.append(f'{85+828*(i-lo)/(hi-lo):.1f},{y-val/scale*134:.2f}')
  out.append(f'<polyline points="{" ".join(points)}" stroke="{color}" stroke-width="3" fill="none"/>')
text(48,548,'頭部・腕の検査用に追加した外側の面は上段の距離に含まない。',14)
Path('section.svg').write_text(''.join(out)+'</svg>',encoding='utf8')
