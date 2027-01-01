import csv,sys
from pathlib import Path
src=Path(sys.argv[1])/'trio-face-mesh-v19'
rows=list(csv.reader(open(src/'controls.csv')))
# Preserve F84 and the neutral endpoint. Spread the return over twelve steps.
angles=[13.91,12.56,11.21,9.87,8.49,7.0,5.50,4.02,2.69,1.53,.65]
for i,angle in enumerate(angles,85):
 rows[i+1][1]=str(angle)
 rows[i+1][5]=str(round(angle/65,5))
for folder in ('','free'):
 with open(Path(folder)/'controls.csv','w',newline='') as f:csv.writer(f,lineterminator='\n').writerows(rows)
