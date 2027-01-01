from pathlib import Path
import csv, array, sys
def read(name):return list(csv.DictReader(open(name)))
old=Path(sys.argv[1])
m=read('mesh.csv')
pos=sum(2*int(k['vertices'])+3*int(k['triangles']) for k in m)
def data(p):
 a=array.array('f',Path(p).read_bytes());a.byteswap();return a
a=data(old/'motion.bin');b=data('motion.bin')
assert a[:pos]==b[:pos] and len(a)==len(b)
assert Path('atlas.png').read_bytes()==(old/'atlas.png').read_bytes()
with open('changes.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow(['pose','maxCoordinateChange','maxOpacityChange','maxTintChange'])
 for row in read('controls.csv'):
  dx=op=tint=0
  for k in m:
   end=pos+4+2*int(k['vertices'])
   op=max(op,abs(a[pos]-b[pos]))
   tint=max(tint,max(abs(a[t]-b[t]) for t in range(pos+1,pos+4)))
   dx=max(dx,max(abs(a[t]-b[t]) for t in range(pos+4,end)))
   pos=end
  assert op==tint==0
  if float(row['ParamAngleX'])==0:assert dx==0
  w.writerow([row['pose'],dx,op,tint])
assert pos==len(a)
for f in ['frames.csv','intervals.csv']:
 assert [x for x in read(f) if list(x.values())[0].startswith('mouth')]==[x for x in read(old/f) if list(x.values())[0].startswith('mouth')]
print('verified')
