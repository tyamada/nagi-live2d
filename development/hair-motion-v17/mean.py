import csv,statistics
r=list(csv.DictReader(open('spread.csv')))
for k in ['B6','B2']:
 a=[v for v in r if v['bone']==k and v['pose'].startswith(('bow','turn'))]
 print(k,len(a),[statistics.mean(float(v[f]) for v in a) for f in ('oldMax','newMax','oldTip','newTip')])
for l in ['16','17']:
 a=[v for v in csv.DictReader(open('surface'+l+'.csv')) if v['bone'] in ('B2','B6') and v['pose'].startswith(('bow','turn'))]
 for k in ['B6','B2']:
  print(l,k,[(field,max((float(v[field]),v['pose'],v['view']) for v in a if v['bone']==k)) for field in ['ear','upper','torso']])
