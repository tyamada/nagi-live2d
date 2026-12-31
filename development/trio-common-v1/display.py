# Carry forward display-only offsets without folding pixels into bone lengths.
from build import *
import shutil,subprocess as sp
d=Path(sys.argv[1]).resolve()
p=Path('scratch')
shutil.copyfile(d/'trio-color-review-v2/arm.txt',p/'arm.txt')
sp.run([sys.executable,d/'trio-color-review-v2/guides.py',d],cwd=p,check=True)
guides=collections.defaultdict(dict)
for row in (p/'guides.txt').read_text().splitlines():
 v,k,*a=row.split()
 guides[v][k]=list(map(float,a))
arm={f'wave-{int(a[0]):03d}':list(map(float,a[1:])) for a in (s.split() for s in (p/'targets.txt').read_text().splitlines())}
assert len(arm)==29 and len(guides)==6 and all(len(t)==97 for t in guides.values())
save('display.json',dict(armLeft45=arm,guideKeys=guides,source='trio-color-review-v2/Update.java',order=['fringe','short','long','back','shirt','ribbon','skirt','socks','shoes']))
