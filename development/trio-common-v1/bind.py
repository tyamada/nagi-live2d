from build import *
from tracks import load,project
d=Path(sys.argv[1])
g=js(Path('graph.json'));b=d/'base-body-v1/rig-v1';u=d/'uniform-rig-v1'
def points(p):return json.loads((p/'points.js').read_text().split('=',1)[1].strip().rstrip(';'))
br=points(b);ur=points(u);rig=js(b/'rig.json')
parents={l[k]:'B/'+l['name'] for l in rig['links'] for k in ('rotation','warp') if l[k]}
parents.update(RotFootR='B/Ankle.R',RotFootL='B/Ankle.L',WarpLidR='face/EyeR',WarpLidL='face/EyeL',WarpNose='face/Nose',WarpLips='face/Lips')
for n in ur['nodes'][1:]:
 parents['GridU_'+n[2]]=('aux/' if n[1]=='cloth' else 'U/')+n[2]
bindings=[]
for r in read(d/'trio-anchor-audit-v1/layers.csv'):
 target=parents[r['parent']]
 assert target in g['layout'] or target.startswith(('face/','aux/'))
 bindings.append(dict(model=r['model'],mesh=r['mesh'],deformer=r['parent'],point=target,extra=r['drivers']))
assert len(bindings)==256
table('bindings',bindings)
rows=[];data={}
for i,(k,q) in enumerate(load(folder=Path.cwd())):
 f=g['motionChannels'][k];o,blink=f[:2];h=project(q['B/Head'],'front',g)
 face={n:[*project(q['B/Eye.'+n[-1]],'front',g),17-15.5*blink] for n in ('EyeR','EyeL')}
 face['Nose']=[h[0]+81.23*f[3],h[1]+K*(9.52*f[7]+3.1*f[10]),7]
 face['Lips']=[h[0]+71.67*f[3],h[1]+K*(8.4*f[7]+(5.65+.48*o)*f[10]),1.6+10*o]
 faceErr=max(abs(x-y) for x,y in zip(sum(face.values(),[]),br['faceRows'][max(0,i-1)]))
 src=ur['frames']['wave-000' if i==0 else k]
 aux={n[2]:p for n,p in zip(ur['nodes'][149:],src[149:])}
 assert len(aux)==11 and faceErr<.02,(k,faceErr)
 data[k]={'face':face,'aux':aux}
 rows.append(dict(pose=k,faceMaxPx=faceErr,eyeOpen=face['EyeR'][2],mouthOpen=face['Lips'][2],clothEyeDelta=aux['EyeR'][1]-face['EyeR'][1]))
print('face max',max(a['faceMaxPx'] for a in rows))
save('front2d.json',data);table('face',rows)
