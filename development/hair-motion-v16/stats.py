import csv
def read(n):return list(csv.DictReader(open(n+'.csv')))
c=read('check')
print(max(float(r['errorPX']) for r in c),max(float(r['changePX']) for r in c))
for k in ('B6','B2'):
 for m in ('turn','bow'):
  for n,fields in [('spread','oldMax newMax oldTip newTip oldBend newBend oldY newY oldZ newZ'),('timeline','oldStep step oldAccel accel')]:
   a=[r for r in read(n) if r['bone']==k and r['pose'].startswith(m)]
   print(k,m,n,[round(max(float(r[f] or 0) for r in a),3) for f in fields.split()])
   if n=='spread':
    for r in a:
     if r['pose'] in ['turn-024','turn-072','bow-028']:print(r['pose'],[round(float(r[f]),2) for f in fields.split()])
