import sys,subprocess as sp,concurrent.futures as cf
views="left45 right45 left90 right90 left135 right135 back".split()
def run(v):
 sp.run(['java','-Xmx850m','-XX:ActiveProcessorCount=2','Wardrobe',sys.argv[1]+'/uniform-skeleton-v16',v],check=True)
 print(v,flush=True)
with cf.ThreadPoolExecutor(5) as ex:list(ex.map(run,views))
