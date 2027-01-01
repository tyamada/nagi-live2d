import csv,sys
from pathlib import Path
rows=list(csv.reader(open(Path(sys.argv[1])/'trio-face-mesh-v9/controls.csv')))
rows[0].append('ParamFringe')
for row in rows[1:]:row.append('0')
for f,a in enumerate([29.173,27.675,26.17,24.661,23.132,21.57,20.0,18.423,16.839],75):
 r=rows[f+1];r[1]=str(a);r[5]=str(round(a/65,5));r[3]=str(round(.04*((a-17)/13)**2,6) if a>17 else 0)
for sub in ['','free/']:
 with open(sub+'controls.csv','w',newline='') as out:csv.writer(out,lineterminator='\n').writerows(rows)
