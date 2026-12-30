import csv,statistics as st
a=list(csv.DictReader(open('frames.csv')))
for m in 'wave explain bow shift turn mouth'.split():
 g=[r for r in a if r['motion']==m and None not in r.values()]
 if not g:continue
 print(m,len(g))
 for k in ('art','parts'):
  b=[r for r in g if r[k+'Frame']==r['frame']]
  if not b:continue
  t=max(b,key=lambda r:float(r[k+'Xor']))
  print(k,len(b),round(st.mean(float(r[k+'Xor']) for r in b),2),t['view'],t['frame'],t[k+'Xor'],[t[k+j] for j in ('Top','Middle','Bottom')])
