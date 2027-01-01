import csv
from pathlib import Path
def table(f): return list(csv.DictReader(open(f)))
n=table('neighbors.csv')
a,b=[table(p+'free/frames.csv') for p in ('../FaceMesh27/','')]
assert all(x==y for i,(x,y) in enumerate(zip(a,b)) if not 73<=i<=76)
assert all(a[76][k]==b[76][k] for k in ('eyeMAE','noseMAE','mouthMAE'))
assert all(x==y for i,(x,y) in enumerate(zip(table('../FaceMesh27/free/controls.csv'),table('free/controls.csv'))) if i not in (73,74,75))
assert all(a[i]['eyeMAE']>b[i]['eyeMAE'] for i in (73,74,75))
def luma(v,i):return float(next(x['lumaChange'] for x in n if x['edition']=='FREE' and int(x['version'])==v and int(x['frame'])==i))
assert luma(28,74)<luma(27,74) and luma(28,81)==luma(27,81)
with open('window.csv','w',newline='') as file:
 w=csv.writer(file,lineterminator='\n')
 w.writerow(['frame','reference','eye_v27','eye_v28','lumaStep_v27','lumaStep_v28','faceStep_v27','faceStep_v28'])
 for f in range(71,78):
  w.writerow([f,b[f]['reference'],a[f]['eyeMAE'],b[f]['eyeMAE'],round(luma(27,f),5),round(luma(28,f),5),a[f]['faceChange'],b[f]['faceChange']])
