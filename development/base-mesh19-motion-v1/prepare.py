from pathlib import Path
import sys,json
d=Path(sys.argv[1])/'base-body-v1'
rig=d/'rig-v1'
params=json.loads((rig/'rig.json').read_text())['params']
rows=[' '.join(p['id'] for p in params)]
for k,n in zip('wave explain bow shift turn mouth'.split(),[82,85,81,103,97,63]):
 curves={c['Id']:c['Segments'] for c in json.loads((rig/'motions'/(k+'.motion3.json')).read_text())['Curves']}
 for i in range(n):rows.append(' '.join([k,str(i)]+[str(curves[p['id']][3*i+1]) if p['id'] in curves else '0' for p in params]))
Path('poses.txt').write_text('\n'.join(rows))
Path('ranges.txt').write_text('\n'.join(' '.join(str(p[x]) for x in ('id','base','scale')) for p in params))
src=(d/'mesh-v17/Make.java').read_text()
assert 'if(!m.saveModel(out,false))throw new IOException();' in src
src=src.replace('if(!m.saveModel(out,false))throw new IOException();','if(!out.isFile())throw new IOException();')
for n in ['coverage.csv','mesh.csv','idle.png','difference.png','idle.csv','frames.csv']:
 src=src.replace('dir.resolve("'+n+'")','Path.of("mesh-'+n+'")')
src=src.replace('new FileOutputStream("debug.bgr")','OutputStream.nullOutputStream()').replace('g.drawString(key+" "+frame,15,25);','')
Path('Make.java').write_text('package nagi;'+src)

src=src.replace('for(String line:poses){','''try(var stream=new DataOutputStream(new BufferedOutputStream(new FileOutputStream("source.bin")))){
 stream.writeInt(parts.size());
 for(var p:parts){
 stream.writeUTF(p.name);stream.writeInt(p.x);stream.writeInt(p.y);stream.writeInt(p.w);stream.writeInt(p.h);stream.writeBoolean(p.fill);
 for(int q:p.rgba)stream.writeInt(q);
 stream.writeInt(p.uv.length);for(float q:p.uv)stream.writeFloat(q);
 stream.writeInt(p.tri.length);for(int q:p.tri)stream.writeInt(q);
 }
 for(String line:poses){''')
i=src.index(' Arrays.fill(owner,0);',src.index('for(String line:poses)'))
src=src[:i]+''' stream.writeUTF(key);stream.writeInt(frame);
 for(var p:parts){var f=model.getArtMesh(p.id).getCalculatedForm();stream.writeFloat(f.getOpacity());for(float q:f.getPositions())stream.writeFloat(q);}
 }
 }
 }
 }
 '''+src[src.index(' public static void main'):]
Path('Make.java').write_text('package nagi;'+src)
