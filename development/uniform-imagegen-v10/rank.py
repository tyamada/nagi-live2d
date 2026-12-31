import csv,sys
from pathlib import Path
D=Path(sys.argv[1])/'uniform-imagegen-v9'
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
before=read(D/'images.csv');after=read('images.csv')
ids=[526,606,1166]
assert [int(y['id']) for x,y in zip(read(D/'manifest.csv'),read('manifest.csv'),strict=True) if x['sha256']!=y['sha256']]==ids
assert all(x['hem']==y['hem'] and (int(y['id']) in ids or x['profile']==y['profile']) for x,y in zip(before,after,strict=True))
with open('priority.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['id','pose','upper9','upper10','width9','width10','hem','matched','markerPairs'])
 for i in ids:
  a,b=before[i-1],after[i-1]
  assert float(a['upperDiff'])>float(b['upperDiff'])
  w.writerow([i,b['pose'],a['upperDiff'],b['upperDiff'],a['width'],b['width'],b['hem'],b['matched'],b['markers']])
print('markers',sum(int(r['matched']) for r in after),'flags',sum(bool(r['flags']) for r in after))
print('steps',[(r['id'],r['flags']) for r in read('steps.csv') if r['flags']])
print('belt',min(int(r['gold']) for r in read('belts.csv')))
