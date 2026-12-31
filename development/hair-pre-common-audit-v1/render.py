import concurrent.futures,subprocess as sp
def run(v):
 sp.run(['java','-Xmx650m','-XX:ActiveProcessorCount=2','Angle',v],check=True)
with concurrent.futures.ThreadPoolExecutor(4) as pool:list(pool.map(run,'front right90 left90 back left45 right45 right135 left135'.split()))
