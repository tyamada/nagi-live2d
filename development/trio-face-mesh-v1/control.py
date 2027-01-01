from pathlib import Path
import csv,sys,math
d=Path(sys.argv[1])/'trio-body-anchor-v28'
def data(name):return {r['pose']:r for r in csv.DictReader(open(d/(name+'.csv')))}
p=data('points');c=data('anchors')
with open('controls.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('pose ParamAngleX ParamEyeOpen ParamMouthOpenY ParamBrowY ParamEyeBallX'.split())
 for k,r in p.items():
  if not k.startswith(('turn-','mouth-')):continue
  x,y=[float(r['Ear.L_'+a])-float(r['Ear.R_'+a]) for a in 'xy']
  angle=math.degrees(math.atan2(y,x))
  v=float(c[k]['open']);blink=float(c[k]['blink'])
  w.writerow([k,round(angle,5),round(1-blink,6),round(max(0,(v-.025)/.975),6),round(v*.14-blink*.1,5),round(angle/65,5)])
