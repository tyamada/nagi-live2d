from pathlib import Path
import csv,sys,math
old=Path(sys.argv[1])
def data(path):
 return list(csv.DictReader(open(path)))
rows=data('alignment.csv')
with open('summary.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow('motion view point mean13 mean14 max13 max14 reduced equal increased'.split())
 for m in ('wave','explain','bow','shift','turn','mouth'):
  for v in ['all']+sorted({r['view'] for r in rows}):
   for j in sorted({r['point'] for r in rows}):
    pairs=[(float(r['v13px']),float(r['v14px'])) for r in rows if r['pose'].startswith(m) and (v=='all' or v==r['view']) and j==r['point']]
    a,b=zip(*pairs)
    line=[m,v,j,round(sum(a)/len(a),4),round(sum(b)/len(b),4),max(a),max(b),sum(x>y for x,y in pairs),sum(x==y for x,y in pairs),sum(x<y for x,y in pairs)]
    w.writerow(line)
    if v=='all' and m in ('wave','explain','bow'):print(*line)
def static(d):
 return {r['file']:r['sha256'] for r in data(d/'manifest.csv') if r['pose'].startswith(('shift','turn','mouth'))}
assert len(static(old))==504 and static(old)==static(Path('.'))
def arm(d):
 return [r for r in data(d/'xyz.csv') if r['pose'].startswith('wave') and r['point'] in ['Relbow','Rwrist','Rhand']]
assert arm(old)==arm(Path('.'))
print('unchanged 504 + wave elbow wrist hand')
