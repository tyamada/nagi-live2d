from tracks import strips
from pathlib import Path
import sys,math
sys.dont_write_bytecode=True
def check():
 n=0
 for key,edges in strips(Path(sys.argv[1])):
  assert len(edges)==129 and all(math.isfinite(x) for pair in edges for p in pair for x in p)
  n+=1
 assert n==21264
 print(n,n*129)
check()
