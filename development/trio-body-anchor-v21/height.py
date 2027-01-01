from pathlib import Path
import subprocess as sp,sys,concurrent.futures as ft
def run(v):
 for prev in [True,False]:
  cp=('prior;../Trio20' if prev else '.')+';../Motion4;../../UniformCheck/V3'
  sp.run(['java','-Xmx512m','-XX:ActiveProcessorCount=2','-cp',cp,'Height',sys.argv[1]+'/uniform-skeleton-v16',v,'../../../UniformMesh6/poses.txt'],check=True)
  if prev:Path(v+'-height.csv').replace('prior/'+v+'-height.csv')
 print(v,flush=True)
with ft.ThreadPoolExecutor(3) as pool:list(pool.map(run,'left45 left90 left135 right45 right90 right135 back'.split()))
