from pathlib import Path
import json,csv,math,sys
d=Path(sys.argv[1])
m=json.load(open('motion.json'))
b=json.load(open(d/'base-body-v1/skeleton-v5/skeleton.json'))['j']
seen=set()
def check(n,path):
 assert n not in path
 parent=b[n]['parent']
 if parent:check(parent,path+[n])
 else:assert n=='Base'
 seen.add(n)
for n in m['names']:check(n,[])
assert len(seen)==91
rows=list(csv.DictReader(open("support.csv")))
out=csv.writer(open('nodes.csv','w',newline=''),lineterminator='\n')
out.writerow(['joint','parent','lengthCm','maxLengthErrorCm','maxStepCm','endPose','outsideFrames','maxPx'])
for i,n in enumerate(m['names']):
 par=b[n]['parent']
 L=math.dist(b[par]['p'],b[n]['p']) if par else 0
 def pos(f,k):return f[11+3*k:14+3*k]
 er=max(abs(math.dist(pos(f,i),pos(f,m['names'].index(par)))-L) for a in m['out'].values() for f in a) if par else 0
 peak,id=max((math.dist(pos(a[k],i),pos(a[k-1],i)),name+'-%03d'%k) for name,a in m['out'].items() for k in range(1,len(a)))
 v=[int(t[n]) for t in rows]
 assert min(v)>=0 and er<1e-8
 out.writerow([n,par,L,er,peak,id,sum(x>0 for x in v),max(v)])
