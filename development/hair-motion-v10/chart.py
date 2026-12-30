from base import *
from verify import check
import verify
def chart():
 lines=['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 980 565" width="980" height="565" font-family="Yu Gothic, sans-serif" fill="#19324d"><rect width="980" height="565" fill="#f4f8fa"/>']
 def text(x,y,t,size=16,color='#19324d'):
  lines.append(f'<text x="{x}" y="{y}" font-size="{size}" fill="{color}">{t}</text>')
 text(30,40,'凪  /  お礼　　左後ろ45°・後ろ髪 B7',24)
 text(30,72,'制服を含む背面と、毛束の身体側の端の差（cm）　　負の値は侵入',16)
 def line(points,color,width=2):
  a=' '.join(f'{x:.2f},{y:.2f}' for x,y in points)
  lines.append(f'<polyline points="{a}" fill="none" stroke="{color}" stroke-width="{width}" stroke-linejoin="round"/>')
 for b1,i in enumerate([0,40,45]):
  x=67+b1*316
  text(x,117,f'F{i}   {i/30:.3f} 秒',20)
  for y in range(-4,5):
   Y=300-y*36
   line([(x,Y),(x+250,Y)],'#688099' if y==0 else '#d8e2ea')
   if y%2==0:text(x-28,Y+5,str(y),14)
  for j in range(8,17,2):text(x+(j-8)*31.25-7,472,str(j),14)
  for fn,color in [(filtered,'#c34330'),(cloth,'#007e75')]:
   pts=coords(i,fn(i,'B7','left135'));points=[]
   for l in range(257):
    j=min(15,8+l//32);t=8+l/32-j
    p=[a+(z-a)*t for a,z in zip(pts[j],pts[j+1])]
    g=gap(p,half('B7',j)*(1-t)+half('B7',j+1)*t)
    if abs(g)<=4.4:points.append((x+l*250/256,300-36*g))
   line(points,color,3)
   a,z=points[-1];lines.append(f'<circle cx="{a}" cy="{z}" r="4" fill="{color}"/>')
 text(52,514,'●  v9',18,'#c34330');text(157,514,'●  v10 毛束面',18,'#007e75')
 text(420,514,'横軸は節点番号。16 が毛先。',16)
 text(52,546,'待機時の制御ボーンは v9 と同じ位置。厚みは仮定値。衣服の厚みが切り替わる位置で差が段階的に変化。',14)
 Path('section.svg').write_text(''.join(lines)+'</svg>',encoding='utf8')
chart()
