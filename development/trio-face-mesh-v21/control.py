import csv,sys
from pathlib import Path
src=Path(sys.argv[1])/'trio-face-mesh-v20'
rows=list(csv.reader(open(src/'controls.csv')))
for folder in ('','free'):
 with open(Path(folder)/'controls.csv','w',newline='') as f:csv.writer(f,lineterminator='\n').writerows(rows)
