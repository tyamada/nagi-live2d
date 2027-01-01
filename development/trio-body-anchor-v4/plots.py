from pathlib import Path
import csv,sys,html
def load(f):return list(csv.DictReader(open(f,encoding="utf-8-sig")))
dev=Path(sys.argv[1])
a=load(dev/'trio-body-anchor-v3/probe.csv')
b=load('probe.csv')
refs={x['pose'] for x in load('matches.csv') if x['frameOffset']=='0'}
assert len(a)==len(b)==511 and len(refs)==96
content=['''<!doctype html><html lang="ja"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>凪　制服の寸法変化</title>
<style>
body{font-family:Meiryo,sans-serif;margin:3vw auto;padding:0 20px;max-width:1180px;background:#f4f6fa;color:#1d3047}
h1{font-size:24px}h2{font-size:19px;margin:0 0 10px}small{font-weight:normal;color:#516677}
section{background:white;padding:20px;margin:1.5em auto;border-radius:14px}
a{color:#146276}article{display:grid;grid-template-columns:repeat(auto-fit,minmax(280px,1fr));gap:16px}
svg{width:100%;display:block}text{font-size:12px;fill:#52647a}b{padding-right:15px}
</style><h1>瀬尾凪　制服の寸法変化</h1>
<p><b style="color:#a15e31">┄ 合成確認版v3</b><b style="color:#00756e">━ 合成確認版v4</b>  下端の縦線は同時刻の正面原画があるコマ</p>
<p>縦軸は投影したメッシュの外接矩形の寸法（px）。横軸は各動作のコマ番号。同じ項目では全動作で目盛りを統一。</p>''']
for m in load('motions.csv'):
 start=int(m['start']);n=int(m['count']);p=m['motion']
 content.append(f'<section><h2>{html.escape(m["name"])}　<small>{n}コマ　<a href="{p}.mp4">動画を見る</a></small></h2><article>')
 for title,col,lo,hi in [('身頃の縦幅','post_shirtSpan',240,320),('スカートの縦幅','post_skirtSpan',260,340),('スカートの横幅','post_skirtWidth',280,360)]:
  X=lambda i:38+280*i/(n-1)
  Y=lambda v:152-124*(v-lo)/(hi-lo)
  content.append(f'<div><strong>{title}</strong><svg viewBox="0 0 335 205">')
  for v in range(lo,hi+1,20):
   content.append(f'<path d="M38 {Y(v)}h280" stroke="#dae1e9"/><text x="5" y="{Y(v)+4}">{v}</text>')
  for i in range(n):
   if b[start+i]['pose'] in refs:content.append(f'<path d="M{X(i)} 155v6" stroke="#98a5b8"/>')
  for j,(data,color) in enumerate([(a,"#a15e31"),(b,"#00756e")]):
   vs=[float(r[col]) for r in data[start:start+n]]
   assert min(vs)>=lo and max(vs)<=hi
   points=' '.join(f'{X(i):.2f},{Y(v):.2f}' for i,v in enumerate(vs))
   dash='stroke-dasharray="4 3"' if not j else ''
   content.append(f'<polyline points="{points}" stroke="{color}" stroke-width="2.2" {dash} fill="none"/>')
   content.append(f'<text x="{38+j*145}" y="199" style="fill:{color}">v{j+3}　{min(vs):.1f}〜{max(vs):.1f}</text>')
  content.append(f'<text x="38" y="178">F0</text><text x="318" y="178" text-anchor="end">F{n-1}</text></svg></div>')
 content.append('</article></section>')
content.append('<p>© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部　<a href="../../LICENSE.md">CC BY 4.0</a>　<a href="README.md">検査記録</a></p></html>')
Path("dimensions.html").write_text('\n'.join(content),encoding='utf-8')
