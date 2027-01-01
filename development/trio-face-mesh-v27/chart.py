from pathlib import Path
import csv
s=['<svg xmlns="http://www.w3.org/2000/svg" width="1080" height="410" viewBox="0 0 1080 410" font-family="sans-serif" fill="#193246"><rect width="1080" height="410" fill="#f8fafc"/>',
'<text x="40" y="45" font-size="23" font-weight="bold">FREE版　顔の左右往復　｜　隣り合う区間の変化量の差</text>',
'<text x="40" y="77" font-size="16">横軸は各区間の終了コマ。値が小さいほど、顔の変化量が滑らかに推移します。</text>']
for i in range(5):
 y=342-56*i
 s.append(f'<path d="M70 {y}H1040" stroke="#d5dde8"/><text x="26" y="{y+5}">{.4*i:.1f}</text>')
for i in [2,12,24,36,48,60,72,84,96]:
 x=80+10*i
 s.append(f'<text x="{x}" y="370" text-anchor="middle">F{i}</text>')
for j,(v,path,c) in enumerate([('v26','../FaceMesh26/','#b56425'),('v27','','#006d74')]):
 d=[float(r['faceChange']) for r in csv.DictReader(open(path+'free/frames.csv')) if r['motion']=='turn' and r['faceChange']]
 a=[abs(x-y) for x,y in zip(d,d[1:])]
 pts=' '.join(f'{100+10*i},{342-140*x:.2f}' for i,x in enumerate(a))
 s.append(f'<polyline fill="none" stroke="{c}" points="{pts}" stroke-width="2.5"/><text x="450" y="{137+j*28}" fill="{c}" font-weight="bold">{v}　平均 {sum(a)/len(a):.4f}　最大 {max(a):.4f}</text><circle cx="{100+10*a.index(max(a))}" cy="{342-140*max(a)}" r="5" fill="{c}"/>')
Path('stability.svg').write_text('\n'.join(s+['</svg>']),encoding='utf8',newline='\n')
