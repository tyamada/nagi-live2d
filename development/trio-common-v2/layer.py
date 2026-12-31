"""Common v2 display points. Bone-coordinate data remain in common v1."""
import csv,sys,json
from pathlib import Path
from itertools import groupby
here=Path(__file__).resolve().parent
base=here.parent/'trio-common-v1'
if not base.is_dir():base=Path(sys.argv[1])/'trio-common-v1'
sys.path.insert(0,str(base))
from tracks import load,project
def overlays(view):
 with (here/'fit.csv').open() as f:
  for k,rows in groupby((r for r in csv.DictReader(f) if r['view']==view),lambda r:r['pose']):
   yield k,{r['anchor']:tuple(float(r[c]) for c in 'xyz') for r in rows}
def front_frames():
 graph=json.loads((base/'graph.json').read_text())
 aux=json.loads((base/'front2d.json').read_text())
 with (here/'bindings.csv').open() as f:bindings=list(csv.DictReader(f))
 for (k,q),(i,p) in zip(load('front',base),overlays('front'),strict=True):
  assert i==k
  controls={n:project(x,'front',graph) for n,x in q.items()}
  controls.update({'fit/'+n:project(x,'front',graph) for n,x in p.items() if n!='faceShift'})
  for group in ('face','aux'):
   controls.update({group+'/'+n:x[:2] for n,x in aux[k][group].items()})
  result={}
  for row in bindings:
   x,y=controls[row['display']]
   if row['shift']:y-=p[row['shift']][2]*1442/169
   result[row['model'],row['mesh']]=(x,y)
  yield k,result
