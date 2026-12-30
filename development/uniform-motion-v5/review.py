from pathlib import Path
import csv,sys
old=Path(sys.argv[1])
def read(path):
 return list(csv.DictReader(open(path)))
def fixed(folder):
 return {r['file']:r['sha256'] for r in read(folder/'manifest.csv') if not r['pose'].startswith(('explain','bow'))}
assert fixed(old)==fixed(Path('.')) and len(fixed(old))==1440
parts=['x','y','width','height','nearMinCm','nearMaxCm','area','visible','priorOverlap']
def table(d):
 return {(r['pose'],r['view'],r['part']):r for r in read(d/'parts.csv')}
a,b=table(old),table(Path('.'))
assert len(a)==3072 and a.keys()==b.keys()
with open('part-changes.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow(['pose','view','part']+['delta_'+n for n in parts])
 for key,r in b.items():
  w.writerow([*key,*[round(float(r[n])-float(a[key][n]),4) for n in parts]])
for p in ['shirt','skirt','socks','shoes']:
 rows=[k for k in b if k[2]==p]
 print(p,sum(a[k]!=b[k] for k in rows),[max(abs(float(a[k][n])-float(b[k][n])) for k in rows) for n in parts])
