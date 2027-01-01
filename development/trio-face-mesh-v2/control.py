from pathlib import Path
import csv,sys,math
d=Path(sys.argv[1])/'trio-body-anchor-v28'
def data(name):return {r['pose']:r for r in csv.DictReader(open(d/(name+'.csv')))}
p=data('points');c=data('anchors')
with open('controls.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow('pose ParamAngleX ParamEyeOpen ParamMouthOpenY ParamBrowY ParamEyeBallX ParamLipY'.split())
 for k,r in p.items():
  if not k.startswith(('turn-','mouth-')):continue
  x,y=[float(r['Ear.L_'+a])-float(r['Ear.R_'+a]) for a in 'xy']
  angle=math.degrees(math.atan2(y,x))
  v=float(c[k]['open']);blink=float(c[k]['blink'])
  eye=1-blink;lip=max(0,(v-.025)/.975)
  if k.startswith('mouth'):
   frame=int(k[-3:])
   def interp(keys):
    for (l,a),(r,b) in zip(keys,keys[1:]):
     if l<=frame<=r:
      t=(frame-l)/(r-l)
      return a+(b-a)*t*t*(3-2*t)
   eye=interp([(0,1),(5,1),(9,.5),(13,0),(20,1.2),(26,1),(62,1)])
   lip=interp([(0,0),(4,.04),(9,.18),(13,.36),(20,.56),(28,1),(36,.98),(45,.42),(48,.18),(53,0),(62,0)])
  w.writerow([k,round(angle,5),round(eye,6),round(lip,6),round(v*.14-blink*.1,5),round(angle/65,5),round(interp([(0,0),(9,2),(13,2),(20,3),(28,0),(62,0)]),5) if k.startswith("mouth") else 0])
