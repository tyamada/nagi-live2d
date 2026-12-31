import csv,sys
from pathlib import Path
sys.path.insert(0,str(Path(sys.argv[1])/'trio-common-v1'))
from tracks import load
with open('bow.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow(['pose','frontUpper','frontLower','backUpper','backLower','gapPx'])
 for k,q in load():
  if not k.startswith('bow-'):continue
  ys=[round((1529-q['U/pleat'+i+n][2]*1442/169)/2,2) for i in ('00','08') for n in ('Band','Top')]
  w.writerow([k,*ys,round(ys[0]-ys[3],2)])
