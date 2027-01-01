from pathlib import Path
import sys,csv
def get(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
d=Path(sys.argv[1])
cases=[d/'trio-body-anchor-v2',d/'trio-body-anchor-v3',d/'trio-body-anchor-v4',d/'trio-body-anchor-v5',d/'trio-body-anchor-v6',d/'trio-body-anchor-v7',d/'trio-body-anchor-v8',d/'trio-body-anchor-v9',d/'trio-body-anchor-v10',d/'trio-body-anchor-v11',d/'trio-body-anchor-v12',Path('.')]
with open('retained.csv','w',newline='') as f:
 w=csv.writer(f)
 w.writerow(['version','frames','intervals','elbowCandidates','wristCandidates','minRightContact','minLeftContact','hiddenPixels','invertedSkipped','headBodyMin','hairShirtSkirtEtcMin','uniformBaseMin'])
 for version,path in enumerate(cases,2):
  r=get(path/'review.csv');s=get(path/'surface.csv');t=get(path/'transitions.csv')
  assert len(s)==len(r)==511 and len(t)==505
  for i,j in zip(s,get('surface.csv')):
   assert all(i[k]==j[k] for k in i if k!='culledTriangles')
  w.writerow([version,len(r),len(t),*[sum(int(x[k]) for x in r) for k in ('elbowV2','wristV2')],*[min(int(x[k]) for x in r) for k in ('cuffContactR','cuffContactL')],*[sum(int(x[k]) for x in s) for k in ('hiddenPixels','culledTriangles')],*[min(int(x[k]) for x in r) for k in ('hairHead','hairUniform','uniformBody')]])
print(Path('retained.csv').read_text())
