import sys,subprocess as sp,shutil,concurrent.futures as cf
from pathlib import Path
d=Path(sys.argv[1]).resolve()
where=Path(__file__).resolve().parent
p=Path('scratch');p.mkdir(exist_ok=True)
sp.run([sys.executable,d/'uniform-motion-v16/prepare.py',d/'base-body-v1/motion-v5'],cwd=p,check=True)
for f in (d/'uniform-motion-v16/Wardrobe.java',where/'Export.java'):shutil.copy(f,p)
sp.run(['javac','-encoding','UTF-8','Draw.java','Wardrobe.java','Export.java'],cwd=p,check=True)
def run(v):sp.run(['java','-Xmx400m','Export',d/'uniform-skeleton-v16',v],cwd=p,check=True)
with cf.ThreadPoolExecutor(3) as pool:list(pool.map(run,'front left45 left90 left135 back right135 right90 right45'.split()))
