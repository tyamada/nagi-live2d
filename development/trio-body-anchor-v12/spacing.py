import csv,sys,statistics as st
from pathlib import Path
def read(p):
 with p.open(encoding='utf-8-sig') as f:return list(csv.DictReader(f))
def measure(folder):
 s=read(folder/'stages.csv')
 assert len(s)==388 and all(r['inverted']=='0' for r in s)
 result=[]
 for f,(a,b,c,d) in enumerate(zip(s[::4],s[1::4],s[2::4],s[3::4])):
  assert all(int(x['frame'])==f for x in [a,b,c,d])
  def delta(key):return float(d[key])-float(a[key])
  result.append([delta('chinY'),delta('irisDistance'),delta('noseY')-delta('irisY'),delta('mouthY')-delta('irisY'),delta('cheekMinusCrown'),delta('chinMinusCrown')])
 return result
old=Path(sys.argv[1])/'trio-body-anchor-v11'
a=measure(old);b=measure(Path('.'))
assert all(x[0]==0 for x in b)
assert all(max(map(abs,b[i]))==0 for i in [0,48,96])
with open('spacing.csv','w',newline='') as out:
 w=csv.writer(out)
 names=['chinY','irisSpacing','noseMinusEyesY','mouthMinusEyesY','cheekMinusCrownX','chinMinusCrownX']
 w.writerow(['frame']+[n+v for v in ['V11','V12'] for n in names])
 for f in range(97):w.writerow([f]+[round(x,3) for x in a[f]+b[f]])
 for name,x,y in zip(names,zip(*a),zip(*b)):
  print(name,[(round(st.mean(map(abs,z)),3),round(max(map(abs,z)),3)) for z in [x,y]])
