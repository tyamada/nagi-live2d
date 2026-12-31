from pathlib import Path
import csv,sys
D=Path(sys.argv[1])
rows=list(csv.DictReader(open(D/'hair-imagegen-v18/manifest.csv',encoding='utf-8-sig')))
for r in rows:
 if not r['file'].startswith('../'):r['file']='../hair-imagegen-v18/'+r['file']
with open('manifest.csv','w',newline='',encoding='utf8') as f:
 w=csv.DictWriter(f,rows[0].keys(),lineterminator='\n');w.writeheader();w.writerows(rows)
