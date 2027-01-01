import csv,sys,math
from pathlib import Path
rows=list(csv.reader(open(Path(sys.argv[1])/'trio-face-mesh-v10/controls.csv')))
rows[0].insert(-1,'ParamTipLag')
for i,row in enumerate(rows[1:]):
 # A damped sweep around the left turnaround; roots stay locked.
 phase=i-23
 v=-math.sin(phase*.62)*math.exp(-(phase/3.6)**2) if 12<i<36 else 0
 row.insert(-1,str(round(v,6)))
for sub in ['','free/']:
 with open(sub+'controls.csv','w',newline='') as out:csv.writer(out,lineterminator='\n').writerows(rows)
