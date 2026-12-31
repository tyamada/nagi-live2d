from pathlib import Path
import csv,sys,statistics as st,collections
d=Path(sys.argv[1])
def rows(n):return list(csv.DictReader(open(n,encoding='utf-8-sig')))
a=rows('images.csv');b=rows('alignment.csv');c=rows(d/'uniform-imagegen-v7/images.csv')
assert len(a)==len(b)==len(c)==3880
out=[]
for i in range(0,len(a),5):
 r=a[i]
 if 'upper' not in r['flags']:continue
 out.append([i+1,r['pose'],r['view'],c[i]['upperDiff'],r['upperDiff'],st.median(float(x['upperDiff']) for x in a[i+1:i+5]),b[i]['markers'],b[i]['shiftX'],b[i]['shiftY']])
out.sort(key=lambda x:-float(x[4]))
with open('priority.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('id pose view oldUpper newUpper otherMedian markers dx dy'.split());w.writerows(out)
print(out[:3],next(r for r in out if 'explain' in r[1]),collections.Counter(r[2] for r in out))
print(len(set(x['id'] for x in a if any(t in x['flags'] for t in ['upper','head','lower']))))
print([(k,st.mean(float(r[k]) for r in b if 'move' in r['flags'])) for k in ['beforePX','afterPX']])
print('changed',sum(x['sha256']!=y['sha256'] for x,y in zip(rows(d/'base-body-v1/imagegen-keys-v1/manifest.csv'),rows(d/'base-body-v1/imagegen-keys-v47/manifest.csv'))))
print('belt',min(int(r['gold']) for r in rows('belts.csv')))
