import csv,json,collections
from pathlib import Path
def read(n):return list(csv.DictReader(open(n+'.csv',encoding='utf8')))
a=read('images');s={r['id']:r['flags'] for r in read('steps')}
manifest=read('manifest')
out=[]
for r in a:
 f=r['flags']
 if s.get(r['id']):f+='|'+s[r['id']]
 out.append([r[k] for k in ['pose','view','part','image','body','headDx','matched','medianPx','viewer']]+['|'.join(filter(bool,[f.strip('|'),manifest[len(out)]['change']])),manifest[len(out)]['source']])
Path('index.html').write_text(Path('template.txt').read_text(encoding='utf-8-sig').replace('DATASET',json.dumps(out,separators=(',',':'))),encoding='utf8')
print('flags or changed',len([x for x in out if x[9]]),sum(bool(r['flags']) for r in a),sum(map(lambda r:int(r['matched']),a)))
for j in (0,1):
 import statistics as st
 v=[int(r['hem']) for r in a[j::5]]
 print(min(v),st.median(v),max(v))
print(collections.Counter(r['pose'].split('-')[0] for r in a if 'rearBow' in r['flags']))
print([r['id'] for r in a if 'lower' in r['flags'] and r['pose']!='idle'])
