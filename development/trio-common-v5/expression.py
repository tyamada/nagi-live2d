import sys,csv,json,math
from pathlib import Path
g=json.loads((Path(sys.argv[1])/'trio-common-v1/graph.json').read_text())
# Frame, mouth aperture, eyelid closure. Cubic Hermite with monotone slopes.
keys={
'wave':[(0,0,0),(17,0,0),(26,.43,.04),(28,.23,.14),(31,.68,1),(33,.64,1),(36,.09,.05),(39,.29,0),(41,0,0),(62,0,0),(69,.47,.05),(78,0,0),(81,0,0)],
'explain':[(0,0,0),(13,0,0),(17,.31,0),(21,.02,0),(25,0,0),(30,.39,0),(34,.19,0),(37,.06,0),(45,.55,.14),(56,.12,0),(64,.03,0),(84,0,0)],
'bow':[(0,0,0),(16,0,0),(28,.08,.12),(38,0,1),(44,0,1),(56,.28,.03),(64,0,0),(80,0,0)],
'shift':[(0,0,0),(50,0,0),(68,0,0),(85,.12,0),(102,0,0)],
'mouth':[(0,0,0),(9,.12,0),(13,.22,1),(19,.54,0),(28,1,0),(36,.96,0),(45,.38,0),(48,.22,0),(53,.03,0),(62,0,0)]}
def curve(seq,f,col):
 x=[a[0] for a in seq];y=[a[col] for a in seq]
 slopes=[(b-a)/(r-l) for a,b,l,r in zip(y,y[1:],x,x[1:])]
 m=[0]+[2*a*b/(a+b) if a*b>0 else 0 for a,b in zip(slopes,slopes[1:])]+[0]
 i=next(i for i in range(len(x)-1) if x[i+1]>=f)
 h=x[i+1]-x[i];t=(f-x[i])/h
 return y[i]+(y[i+1]-y[i])*t*t*(3-2*t)+h*t*(1-t)*((1-t)*m[i]-t*m[i+1])
with open('expression.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['pose','oldOpen','oldBlink','open','blink'])
 for k in g['poses']:
  m,i=k.split('-') if k!='idle' else ('idle','0')
  old=g['motionChannels']['wave-000' if k=='idle' else k][:2]
  vals=[curve(keys[m],int(i),j) for j in (1,2)] if m in keys else old
  assert all(0<=x<=1 for x in vals)
  w.writerow([k,*old,*vals])
