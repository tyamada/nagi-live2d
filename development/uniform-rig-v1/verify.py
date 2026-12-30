import csv,json,math,sys
from pathlib import Path
s,v=map(Path,sys.argv[1:])
rig=json.load(open('rig.json'))
nodes=rig['nodes']
names=[n['name'] for n in nodes]
target=json.load(open('targets.json'))
depth=json.load(open('depth.json'))
bones=list(csv.DictReader((s/'bones.csv').open()))
inputs={t[0]:t for t in (l.split() for l in open('input.txt'))}
rest={r['id']:[592+float(r['x'])*rig['scale'],1529-(1525-float(r['y']))*rig['scale'],float(r['z'])] for r in csv.DictReader((s/'combined/coordinates.csv').open()) if r['view']=='front'}
keys={}
for r in csv.DictReader((v/'xyz.csv').open()):
 if r['view']=='front':keys.setdefault(r['pose'],{})[r['point']]=[float(r[k]) for k in ('imageX','imageY','depth')]
data={}
for id,k,a,b,x,y,h in csv.reader(open('readback.csv')):
 data.setdefault(id,{})[k]=[complex(float(x),float(y)),complex(float(a),float(b)),float(h)]
assert len(data)==511 and len(keys)==96 and keys.keys()<=data.keys()==target.keys()
rows=[]
preview=dict(nodes=[[names.index(n['parent']) if n['parent']!='-' else -1,n['group'],n['name']] for n in nodes],keys=list(keys),frames={})
for id,d in data.items():
 assert list(d)==names
 z=dict(zip(depth['points'],depth['frames'][id]))
 q={k:t[0] for k,t in d.items()}
 e={k:q[k]-complex(*target[id][k]) for k in names}
 length={b['child']:math.hypot(abs(q[b['child']]-q[b['parent']])/rig['scale'],z[b['child']]-z[b['parent']]) for b in bones}
 err={b['child']:abs(length[b['child']]-float(b['length'])) for b in bones}
 gap=max(abs(d[n['name']][1]-q[n['parent']]) for n in nodes[1:])
 join=max(abs(q[t+a]-q[t+b]) for t in 'RL' for a,b in [('bend','elbow'),('hose','ankle'),('sockToe','toe')])
 m,i=id.split('-')
 delta=max(abs(e[k]-last[k]) for k in e) if int(i) else 0
 last=e
 def check(ref):return max(math.dist([q[k].real,q[k].imag,z[k]],ref[k]) for k in z)
 idle=check(rest) if id.endswith('-000') or id==max(t for t in data if t.startswith(m)) else 0
 art=check(keys[id]) if id in keys else 0
 shape=max(abs(d[k][2]-w) for k,w in [('EyeR',14-13*float(inputs[id][3])),('EyeL',14-13*float(inputs[id][3])),('Lips',1.5+10*float(inputs[id][2]))])
 rows.append(dict(frame=id,position=max(map(abs,e.values())),connection=gap,join=join,lengthError=max(err.values()),hemError=abs(length['shirtHem']-140),deltaError=delta,faceError=shape,restError=idle,keyError=art,key=int(id in keys)))
 preview['frames'][id]=[[round(p.real,3),round(p.imag,3),round(d[k][2],3)] for k,p in q.items()]
with open('verification.csv','w',newline='') as f:
 w=csv.DictWriter(f,rows[0]);w.writeheader();w.writerows(rows)
for k in list(rows[0])[1:-1]:print(k,max((r[k],r['frame']) for r in rows))
Path('points.js').write_text('const rig='+json.dumps(preview,separators=(',',':'))+';\n')

assert len(rows)==511 and all((v/'art'/(key+'-front.png')).is_file() for key in keys)
assert all(max(list(row.values())[1:-1])<.02 for row in rows)
assert all(row['lengthError']<.001 and row['hemError']<.001 for row in rows)
assert len(list(Path('motions').glob('*.motion3.json')))==6
for m in set(id.split('-')[0] for id in data):
 assert data[m+'-000']==data[max(t for t in data if t.startswith(m))]==data['wave-000']
