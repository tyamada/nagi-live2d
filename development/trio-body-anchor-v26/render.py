import sys,subprocess as sp,concurrent.futures as ft
from pathlib import Path
dev=Path(sys.argv[1])
def render(v):
 with open(v+'.log','w') as log:
  sp.run(['java','-Xmx1150m','-XX:ActiveProcessorCount=3','-cp','.;../Motion4;../../UniformCheck/V3','Wardrobe',str(dev/'uniform-skeleton-v16'),v,'../../../UniformMesh6/poses.txt'],stdout=log,stderr=log,check=True)
 print(v,flush=True)
with ft.ThreadPoolExecutor(7) as ex:list(ex.map(render,sys.argv[2:] or 'left90 right45 left45 right135 left135 right90 back'.split()))
