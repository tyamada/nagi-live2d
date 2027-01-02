import csv,array,sys
from pathlib import Path
def rows(p):return list(csv.DictReader(open(p)))
def load(d):
 m=rows(d/'mesh.csv')
 a=array.array('f',(d/'motion.bin').read_bytes());a.byteswap()
 i=0;uv={}
 for k in m:
  n=2*int(k['vertices'])
  uv[k['layer']]=list(zip(a[i:i+n:2],a[i+1:i+n:2]))
  i+=n+3*int(k['triangles'])
 for j in range(160):
  data={}
  for name,pts in uv.items():
   n=i+4+2*len(pts)
   for xy,x,y in zip(pts,a[i+4:n:2],a[i+5:n:2]):
    label=('R_' if xy[0]<260 else 'L_')+name if name=='FillTemple' else name
    data[label,xy]=(x,y,*a[i:i+4])
   i=n
  yield data
 assert len(a)==i
old=Path(sys.argv[1])
with open('changes.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow(['pose','maxCoordinateChange','detailOpacity','cheekVerticesOver0.001px','joinOpacity'])
 for row,a,b in zip(rows('controls.csv'),load(old),load(Path('.'))):
  positions=dict(b)
  dx=max(abs(a[k][t]-b[k][t]) for k in a for t in range(2))
  join=next(b[k][2] for k in b if k[0]=='R_EarJoin')
  detail=[b.pop(k)[2] for k in list(b) if k[0]=='R_EarDetail']
  for k in list(a):
   if k[0] in ('R_EarDetail','R_EarJoin'):
    assert max(abs(a[k][i]-positions[k][i]) for i in (0,1))<.001
    assert a[k][3:]==positions[k][3:]
    if k[0]=='R_EarJoin': b.pop(k)
    if float(row['ParamAngleX'])<=15.25 or float(row['ParamAngleX'])>=20.105:assert abs(a[k][2]-positions[k][2])<1e-6
    a.pop(k)
  assert a.keys()==b.keys() and len(set(detail))==1
  assert all(a[k][2:]==b[k][2:] for k in a)
  assert all(abs(a[k][1]-b[k][1])<.001 for k in a)
  moved=[k for k in a if abs(a[k][0]-b[k][0])>.001]
  assert a==b
  if float(row['ParamAngleX'])==0:assert a==b
  assert dx<.001
  if float(row['ParamAngleX'])==0:assert dx==detail[0]==0
  w.writerow([row['pose'],dx,detail[0],len(moved),join])
assert len(rows('changes.csv'))==160
for f in ['frames.csv','intervals.csv']:
 assert [x for x in rows(f) if list(x.values())[0].startswith('mouth')]==[x for x in rows(old/f) if list(x.values())[0].startswith('mouth')]
print('verified')
