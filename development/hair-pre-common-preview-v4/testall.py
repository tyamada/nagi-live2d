import subprocess as sp,sys,concurrent.futures as cf
def task(n):sp.run([sys.executable,n+'.py',sys.argv[1]],check=True)
with cf.ThreadPoolExecutor(3) as pool:list(pool.map(task,['tracks','inspect_fit','montage','measure','review','ears']))
