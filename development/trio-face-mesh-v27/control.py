import csv,sys
from pathlib import Path
src=Path(sys.argv[1])/'trio-face-mesh-v26'
rows=list(csv.reader(open(src/'controls.csv')))
# Constrained FREE turn offsets in degrees. Preserve all reference keys and the mouth sequence.
offsets={3: -0.03, 5: -0.075, 6: -0.015, 8: 0.03, 9: 0.015, 18: 0.06, 19: 0.03, 20: 0.03, 25: 0.075, 26: 0.075, 27: -0.015, 28: -0.045, 29: -0.03, 30: -0.015, 31: 0.015, 32: -0.045, 33: -0.015, 35: 0.015, 37: 0.03, 40: -0.015, 41: -0.03, 43: -0.03, 45: -0.015, 46: -0.03, 47: -0.015, 49: -0.045, 50: -0.015, 51: -0.045, 52: -0.045, 65: 0.045, 66: 0.03, 67: -0.015, 68: -0.03, 70: -0.045, 71: -0.015, 74: -0.075, 89: -0.015, 90: 0.03, 91: -0.015, 92: 0.045, 93: 0.06, 94: 0.045, 95: 0.06}
for folder in ('','free'):
 if folder=='free':
  for f,offset in offsets.items():
   r=rows[f+1]
   assert r[0]==f'turn-{f:03d}'
   r[1]=str(round(float(r[1])+offset,5))
   r[5]=str(round(float(r[1])/65,5))
 with open(Path(folder)/'controls.csv','w',newline='') as f:csv.writer(f,lineterminator='\n').writerows(rows)
