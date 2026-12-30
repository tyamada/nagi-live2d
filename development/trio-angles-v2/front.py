import csv,shutil
from pathlib import Path
art=Path('art');art.mkdir(exist_ok=True)
for p in Path('../Angles7/art').glob('*.png'):shutil.copyfile(p,art/p.name)
for r in csv.DictReader(open('../Trio7/map.csv')):
 p=Path('../TrioAudit3/refs')/r['image']
 q=art/('front-%s-%03d.png'%(r['motion'],int(r['sourceFrame'])))
 if not q.exists():shutil.copyfile(p,q)
print(len(list(art.glob('front*'))))
