import csv, statistics as st
f=list(csv.DictReader(open('frames.csv')))
t=list(csv.DictReader(open('intervals.csv')))
for name,n in [('turn',97),('mouth',63)]:
 a=[x for x in f if x['pose'].startswith(name)]
 b=[x for x in t if x['to'].startswith(name)]
 assert [x['pose'] for x in a]==['%s-%03d'%(name,i) for i in range(n)]
 assert [(x['from'],x['to']) for x in b]==[(x['pose'],y['pose']) for x,y in zip(a,a[1:])]
 same=[x for x in a if x['offset']=='0']
 assert len(same)==8
 print(name,'bracketed',sum(int(x['span'])>0 for x in b))
 for k in ['before','after','eyeMAE','faceIoU','earIoU','fringeIoU']:
  print(k,round(st.mean(float(x[k]) for x in same),3))
 for k in ['faceChange','earChange','fringeChange','faceResidual','earResidual','fringeResidual','faceFlips','earFlips','fringeFlips']:
  x=max(b,key=lambda v:float(v[k] or -1));print(k,x['to'],x[k],x[k[:k.index(next(c for c in k if c.isupper()))]+'N'])
 for k in ['earMidN','faceMidN','fringeMidN']: print(k,'missing',sum(int(x[k])==0 for x in b))
