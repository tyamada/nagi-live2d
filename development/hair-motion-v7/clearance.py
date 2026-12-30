from pathlib import Path
import sys
exec(Path('motion.py').read_text().split('tab=writer')[0])
with open('clearance.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['motion','frame','view','bone','landmark','gap3D'])
 for m,v,k,name in [('turn','left45','B9','Ear.L'),('bow','front','B10','Shoulder.L'),
 ('turn','left45','B2','Ear.R'),('turn','left90','B1','Shoulder.R'),('turn','right90','B10','Shoulder.L'),
 ('turn','front','B10','Shoulder.L'),('turn','front','B1','Shoulder.R'),
 ('bow','left90','B1','Shoulder.R'),('bow','right90','B2','Ear.R'),('bow','left90','B9','Ear.L')]:
  seq=frames['out'][m];vals=[]
  for i,frame in enumerate(seq):
   a=joint(frame,name);p=run(seq,i,k,v);best=1e9
   for x,y in zip(p,p[1:]):
    u=sub(y,x);l=max(0,min(1,sum(i*j for i,j in zip(sub(a,x),u))/sum(i*i for i in u)))
    best=min(best,dist(a,plus(x,[l*z for z in u])))
   vals.append((best,i));w.writerow([m,i,v,k,name,best])
  print(m,v,k,name,min(vals))
