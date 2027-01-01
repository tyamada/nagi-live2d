import array,csv,statistics as stats
from pathlib import Path
def rows(f):return list(csv.DictReader(open(f)))
def binary(f):
 a=array.array('f',Path(f).read_bytes());a.byteswap();return a
m=rows('mesh.csv')
pos=sum(2*int(k['vertices'])+3*int(k['triangles']) for k in m)
a=binary('motion.bin');b=binary('ears.bin');idx=0
with open('occlusion.csv','w',newline='') as file:
 w=csv.writer(file);w.writerow(['pose','angle','screenLeftBare','screenLeftWithHair','screenRightBare','screenRightWithHair','earVertexDelta'])
 for row in rows('controls.csv'):
  alpha={};delta=0
  for k in m:
   n=2*int(k['vertices'])
   if 'Ear' in k['layer']:
    delta=max(delta,max(abs(a[pos+4+i]-b[idx+1+i]) for i in range(n)))
    alpha[k['layer'][0]]=b[idx],a[pos]
    idx+=n+1
   pos+=n+4
  assert delta<.0001
  w.writerow([row['pose'],row['ParamAngleX'],*alpha['R'],*alpha['L'],delta])
assert pos==len(a) and idx==len(b)
q=rows('gap.csv')
assert len(q)==16 and [(p['x'],p['y']) for p in q[:8]]==[(p['x'],p['y']) for p in q[8:]]
for f in ['profile-v38.csv','profile.csv']:
 print(f,[round(stats.mean(float(s[k]) for s in rows(f)[:8]),3) for k in ('cheekMAE','jawMAE','chinMAE')])
