import csv,sys
from pathlib import Path
root=Path(sys.argv[1])/'trio-body-anchor-audit-v1'
def read(n):return list(csv.DictReader((root/(n+'.csv')).open(encoding='utf-8-sig')))
m,p,s=map(read,['matches','probe','steps'])
assert len(m)==len(p)==511 and len(s)==505 and [x['pose'] for x in m]==[x['pose'] for x in p]
with open('baseline.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow('motion frames intervals exact maxBeltDx maxBeltDy maxKnotDy minShirt maxShirt minSkirt maxSkirt minWidth maxWidth maxTemple maxCrown'.split())
 for mo in dict.fromkeys(x['pose'].split('-')[0] for x in m):
  a,b,c=([x for x in t if x['pose'].startswith(mo+'-')] for t in (m,p,s))
  assert len(c)+1==len(a)
  w.writerow([mo,len(a),len(c),sum(int(x['frameOffset'])==0 for x in a),*[round(max(abs(float(x[k])) for x in a),2) for k in ['beltBodyDx','beltBodyDy','knotCollarDy']],*[round(fn(float(x[k]) for x in b),2) for k in ['post_shirtSpan','post_skirtSpan','post_skirtWidth'] for fn in [min,max]],max(int(x['skinLeft'])+int(x['skinRight']) for x in b),max(int(x['crown']) for x in b)])
