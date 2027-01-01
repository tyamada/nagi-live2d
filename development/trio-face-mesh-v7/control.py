from pathlib import Path
import csv,sys,math
d=Path(sys.argv[1])/'trio-body-anchor-v28'
def data(name):return {r['pose']:r for r in csv.DictReader(open(d/(name+'.csv')))}
p=data('points');c=data('anchors')
# Compensate local raster speed ripple using v6, anchored at the reference poses.
def speeds(folder):
 with open(d.parent/'trio-face-mesh-v6'/folder/'frames.csv') as src:
  return [float(r['faceChange'] or 0) for r in csv.DictReader(src) if r['motion']=='turn']
speed=[.6*x+.4*y for x,y in zip(speeds(''),speeds('free'))]
with open('controls.csv' ,'w',newline='') as f:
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
    for j,((l,a),(r,b)) in enumerate(zip(keys,keys[1:])):
     if l<=frame<=r:
      t=(frame-l)/(r-l)
      def tangent(i):
       if i==0 or i==len(keys)-1:return 0
       u,v=keys[i-1];x,y=keys[i];z,w=keys[i+1]
       p=(y-v)/(x-u);q=(w-y)/(z-x)
       return 0 if p*q<=0 else 2*p*q/(p+q)
      return a+(b-a)*t*t*(3-2*t)+(r-l)*t*(1-t)*((1-t)*tangent(j)-t*tangent(j+1))
   eye=interp([(0,1),(3,1),(9,.5),(13,0),(18,.91),(20,1.2),(26,1),(62,1)])
   lip=interp([(0,0),(4,.04),(9,.18),(13,.36),(20,.56),(28,1),(36,.98),(45,.42),(48,.18),(53,0),(62,0)])
  else:
   frame=int(k[-3:])
   # Preserve the endpoints and both turns, ease the facial response between them.
   u=min(frame%48,48-frame%48)
   h=3.8
   t=(u*u/(2*h) if u<h else u-h/2 if u<=24-h else 24-h-(24-u)**2/(2*h))/(24-h)
   if 24<=frame<=72:
    h=4
    t=(u if u<=24-h else 24-h/2-(24-u)**2/(2*h))/(24-h/2)
   goal=(-31.2 if frame<48 else 31)*t
   angle=.10*angle+.90*goal
   # Ease through the negative turn without shifting the peak.
   if abs(frame-24)<5:
    t=abs(frame-24)/5
    angle-=.36*(angle+31.2)*(1-t*t)**3
   if 5<=frame<=91 and frame%12 and abs(frame-24)>5 and abs(frame-72)>5:
    slope=-1 if frame<24 or frame>72 else 1
    error=(speed[frame+1]-speed[frame])*.3+(speed[frame+2]-speed[frame-1])*.085
    angle+=slope*max(-.05,min(.05,error/3))
   if abs(frame-72)<3:
    t=abs(frame-72)/3
    angle+=.19*(31-angle)*(1-t*t)**3
   if frame==1:angle=-.51
   if frame==95:angle=.51
   lip=.04*max(0,min(1,(abs(angle)-17)/13))**2
  w.writerow([k,round(angle,5),round(eye,6),round(lip,6),round(v*.14-blink*.1,5),round(angle/65,5),round(interp([(0,0),(9,2),(13,2),(20,3),(28,0),(62,0)]),5) if k.startswith("mouth") else 0])
