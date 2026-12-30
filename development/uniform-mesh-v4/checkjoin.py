import csv
def read(p):return list(csv.DictReader(open(p+'.csv')))
a=read('composite');b=read('frames');c=read('under-skirt');old=read('prior')
assert len(a)==len(b)==len(c)==511 and len(old)==24
assert all(r['frame']==t['frame']==u['frame'] and r['hemCovered']==t['hiddenHem'] and r['hemExposed']==t['exposedHem']=='0' and int(r['handVisible'])>=int(u['handVisible']) for r,t,u in zip(a,b,c))
assert sum(r['oldDiagonal']=='false' and int(r['uniformAlpha'])==255 for r in old)==13
with open('joined-summary.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow(['motion','count','minOverlap','maxOverlap','maxBaseClothing','maxArm','maxFoot','minHand','maxHandOverSkirt','maxClosed','framesSmall','maxSmall'])
 for k in ['wave','explain','bow','shift','turn','mouth']:
  t=[r for r in a if r['frame'].startswith(k)]
  def values(n):return [int(r[n]) for r in t]
  row=[k,len(t),min(values('bodyUniformOverlap')),max(values('bodyUniformOverlap')),*[max(values(n)) for n in ['baseClothingVisible','armVisible','footVisible']],min(values('handVisible')),max(values('handOverSkirt')),max(values('largest8')),sum(x>0 for x in values('small8px')),max(values('small8px'))]
  print(row);w.writerow(row)
for k in ['baseClothingVisible','armVisible','handOverSkirt','small8px','largest8']:
 v=max(a,key=lambda r:int(r[k]));print(k,v['frame'],v[k])
print(a[207])
