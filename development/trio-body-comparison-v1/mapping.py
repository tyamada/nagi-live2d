from pathlib import Path
import csv,sys
d=Path(sys.argv[1]);b=d/'base-body-v1/imagegen-keys-v47'
keys={a['pose']:(b/a['file']).resolve() for a in csv.DictReader(open(b/'manifest.csv')) if a['view']=='front'}
print(len(keys),sum(not p.exists() for p in keys.values()))
art=list(csv.DictReader(open(d/'trio-preview-v3-audit-v1/map.csv')))
print(len(set(a['image'] for a in art if not (d/a['image']).exists())))
print([a['image'] for a in art if not (d/a['image']).exists()][:3])
for m in ['wave','explain','bow','shift','turn','mouth']: print(m,[k[-3:] for k in keys if k.startswith(m)])
out=open('sources.txt','w')
for a in art:
 m=a['motion'];f=int(a['localFrame']);id=f'{m}-{f:03}'
 k=min([i for i in keys if i.startswith(m)]+[m+'-000',m+'-%03d'%max(int(t['localFrame']) for t in art if t['motion']==m)],key=lambda i:abs(int(i[-3:])-f))
 p=Path('../../../TrioAudit3/refs')/a['image']
 assert p.exists()
 print(id,a['sourceFrame'],p,k,keys.get(k,keys['idle']),file=out,sep='|')
