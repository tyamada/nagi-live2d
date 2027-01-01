import statistics as st, math, csv
def read(n):return list(csv.DictReader(open(n+'.csv')))
r=read("locks")
assert len(r)==511*4
with open('lock-steps.csv','w',newline='') as out:
 w=csv.writer(out);w.writerow('from,to,lock,centerStep,tipStep,visibleStep,deltaArea,deltaVisible'.split(','))
 for i in range(4):
  a=r[i::4]
  assert all(x['lock']=='S'+str(i+1) and int(x['area'])>0 for x in a)
  for x,y in zip(a,a[1:]):
   if x['pose'].split('-')[0]!=y['pose'].split('-')[0]:continue
   def d(k):return float(y[k])-float(x[k])
   w.writerow([x['pose'],y['pose'],x['lock']]+[round(math.hypot(d(u),d(v)),3) for u,v in [('cx','cy'),('tipX','tipY'),('visibleX','visibleY')]]+[int(d('area')),int(d('visible'))])
s=read('lock-steps')
assert len(s)==505*4
for lock in ['S1','S2','S3','S4']:
 a=[x for x in r if x['lock']==lock]
 for group in ['turn','']:
  b=[x for x in s if x['lock']==lock and x['from'].startswith(group)]
  print(group,lock,min(int(x['visible']) for x in a if x['pose'].startswith(group)),*[max((abs(float(x[k])),x['from']) for x in b) for k in ('centerStep','tipStep','deltaVisible')])
