from pathlib import Path
import sys,csv,statistics as st
def read(p):
 with p.open(encoding='utf-8-sig') as f:return list(csv.DictReader(f))
base=Path(sys.argv[1])/'trio-body-anchor-v11'
with open('ranges.csv','w',newline='') as f:
 w=csv.writer(f)
 w.writerow(['version','quantity','min','minFrame','max','maxFrame','range','peakStep','stepFrom','meanAbsStep','peakSecondDifference'])
 for v,p in [(11,base),(12,Path('.'))]:
  rows=read(p/'profiles.csv')
  assert [r['pose'] for r in rows]==['turn-%03d'%i for i in range(97)]
  for r in rows:
   for k in ['S1','S2','S3','S4']:
    r[k+'MeanWidth']=int(r[k+'Area'])/(int(r[k+'Bottom'])-117)
    r[k+'Fraction']=100*int(r[k+'Visible'])/int(r[k+'Area'])
  for k in list(rows[0])[2:]:
   x=[float(r[k]) for r in rows]
   d=[b-a for a,b in zip(x,x[1:])]
   m=max(d,key=abs)
   line=[v,k,min(x),x.index(min(x)),max(x),x.index(max(x)),max(x)-min(x),abs(m),d.index(m),st.mean(map(abs,d)),max(abs(b-a) for a,b in zip(d,d[1:]))]
   w.writerow([round(z,4) if isinstance(z,float) else z for z in line])
  if v==11:old=rows
  else:
   assert all(rows[i]==old[i] for i in [0,96])
   assert abs(float(rows[48]['bodyWidth'])-float(rows[0]['bodyWidth']))<.5
   for k in ['S2','S4']:
    assert min(int(r[k+'Visible']) for r in rows)>=min(int(r[k+'Visible']) for r in old)
    assert max(abs(int(a[k+'Bottom'])-int(b[k+'Bottom'])) for a,b in zip(rows,rows[1:]))<=1
