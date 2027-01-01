import json,pathlib
p=next(pathlib.Path('runtime').glob('*.model3.json'))
d=json.loads(p.read_bytes())
groups={}
def add(k):
 groups[k]=[{'File':k+'.motion3.json','FadeInTime':0,'FadeOutTime':0}]
for k in ('turn','mouth','hair-turn'):add(k)
for name,src,lo,n,dt in [('checkTurn','turn',0,97,.25),('checkMouth','mouth',0,63,.25),('corner72','hair-turn',72,1,500)]:
 m=json.loads((p.parent/(src+'.motion3.json')).read_bytes())
 m['Meta'].update(Duration=n*dt,TotalSegmentCount=n*8,TotalPointCount=(n+1)*8)
 for c in m['Curves']:
  v=c['Segments'][1::3][lo:lo+n]
  assert len(v)==n
  c['Segments']=[0,v[0]]+sum(([2,(i+1)*dt,v[min(i+1,n-1)]] for i in range(n)),[])
 (p.parent/(name+'.motion3.json')).write_bytes((json.dumps(m,indent=1)+'\n').encode())
 add(name)
d['FileReferences']['Motions']=groups
p.write_bytes((json.dumps(d,indent=2)+'\n').encode())
