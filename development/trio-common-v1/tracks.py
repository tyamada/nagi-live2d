"""Read the common tracks. Only the Python standard library is required."""
import json,gzip,struct,math,sys
from pathlib import Path
def load(view='front',folder=Path(__file__).parent):
 graph=json.loads((folder/'graph.json').read_text(encoding='utf8'))
 if view not in graph['views']:raise ValueError(view)
 record=struct.Struct('<%dd'%(len(graph['layout'])*3))
 with gzip.open(folder/graph['files'].format(view=view),'rb') as g:
  for pose in graph['poses']:
   it=iter(record.unpack(g.read(record.size)))
   yield pose,dict(zip(graph['layout'],zip(it,it,it),strict=True))
  assert not g.read(1)
def project(p,view,graph):
 a=math.pi/4*graph['views'].index(view)
 x,y,z=p
 return 592+(x*math.cos(a)+y*math.sin(a))*1442/169,1529-z*1442/169
def strips(development):
 # Keep the actual v18/v19 section edges separate from fixed bone lengths.
 import importlib.util
 folder=development/'hair-motion-v19'
 spec=importlib.util.spec_from_file_location('surface19',folder/'strip.py')
 lib=importlib.util.module_from_spec(spec);spec.loader.exec_module(lib)
 doc=json.loads((development/'base-body-v1/motion-v5/frames.json').read_text())
 j=11+3*doc['names'].index('Head')
 for (k,v,n),pairs in lib.strips(development,folder):
  m,i=('wave',0) if k=='idle' else k.split('-')
  h=doc['out'][m][int(i)][j:j+3]
  def cm(p):
   return tuple(a+(b-a*1442/169)*169/1432 for a,b in zip(h,(p[0],-p[2],1529-p[1])))
  yield (k,v,n),[(cm(a),cm(b)) for a,b in pairs]
if __name__=='__main__':
 view,key=sys.argv[1:3]
 print(json.dumps(next(q for k,q in load(view) if k==key)))
def front_frames(folder=Path(__file__).parent):
 """Yield all front mesh origins, with the existing deformer and driver names in bindings.csv."""
 import csv
 graph=json.loads((folder/'graph.json').read_text())
 aux=json.loads((folder/'front2d.json').read_text())
 with (folder/'bindings.csv').open() as f:bindings=list(csv.DictReader(f))
 for k,q in load('front',folder):
  controls={n:project(p,'front',graph) for n,p in q.items()}
  for group in ('face','aux'):
   controls.update({group+'/'+n:tuple(p[:2]) for n,p in aux[k][group].items()})
  result={(r['model'],r['mesh']):controls[r['point']] for r in bindings}
  assert len(result)==256
  yield k,result
