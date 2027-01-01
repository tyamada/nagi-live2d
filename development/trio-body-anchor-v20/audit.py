import subprocess as sp,sys,concurrent.futures as ft
def audit(v):
 sp.run(['java','-XX:ActiveProcessorCount=2','-Xmx650m','Audit',sys.argv[1],v],check=True)
 print(v,flush=True)
with ft.ThreadPoolExecutor(3) as ex:list(ex.map(audit,sys.argv[2:]))
