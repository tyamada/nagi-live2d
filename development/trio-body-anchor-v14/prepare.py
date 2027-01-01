from pathlib import Path
import shutil
a=Path('../TempleParts2')
t=Path('../TempleParts8')
if Path('Mix.java').exists() or Path('turn.mp4').exists():raise SystemExit('Use a fresh staging directory')
for p in [a/'fit.csv',*a.glob('*.txt'),a/'edges.csv',a/'motions.csv',a/'source.png',t/'Controller.java',t/'curves.csv']:
 shutil.copyfile(p,p.name)
s=(a/'PanelsT.java').read_text()
s=s[:s.index(' static void save(')]+'}\n'
s=s.replace('static boolean active;','static int[] draws=new int[2];').replace('  g.drawImage(bound,t,null);','  if(++draws[k]!=1)throw new IllegalStateException("duplicate temple layer");\n  g.drawImage(bound,t,null);')
Path('PanelsT.java').write_text(s)
s=Path('../Trio13/Mix.java').read_text(encoding='utf-8-sig')
s=s.replace('if(!sample){\n   Probe.initLog();','if(!sample)throw new IllegalArgumentException("turn sample only");\n  {').replace('outer.mp4','turn.mp4').replace('  if(sample){}','  if(!id.startsWith("turn-")){}').replace('v13",1460','v14",1460').replace('if(!sample){Probe.out.close();Probe.msk.close();','{Check.mask.close();').replace('count!=511','count!=98').replace('  if(count++%50==0)','  if(count++%10==0)').replace('760,64,1920,1080,50,25,1134,974','760,64,1920,1080,340,34,844,475')
Path('Mix.java').write_text(s)
s=(t/'Finish.java').read_text()
s=s[:s.index(' static BufferedImage img(')]+'}\n'
s=s.replace('class Finish {','class Temple14 {').replace('../TempleParts2/edges.csv','edges.csv').replace('prior=new int[N],','').replace('skin(prior[i])','ear.get(i)').replace(' static int[] raw',' static BitSet ear=new BitSet();\n static int[] raw')
Path('Temple14.java').write_text(s)
# Only used offline to freeze the v8 ear protection and produce independent comparison hashes.
s=(t/'Finish.java').read_text().replace('class Finish {','class Reference {')
s=s.replace('  init(); Controller.load();','''  init(); Controller.load();
  var table=new PrintWriter("earMask.csv");table.println("frame,index");
  var hashes=new PrintWriter("reference.csv");hashes.println("frame,sha256");''')
s=s.replace('    V7.raw=original;V7.v1=original.clone();','').replace('     V7.v1[i]=V7.finish(i,f,cx);','''     if(i/300+40>=204&&(n[i]==162||n[i]==163||n[i]==146||n[i]==147)&&skin(base[i])&&skin(prior[i])&&raw[i]!=base[i])table.println(f+","+i);''')
s=s[:s.index('    V7.newer=')]+'''    var buf=java.nio.ByteBuffer.allocate(4*N);buf.asIntBuffer().put(newer);
    hashes.println(f+","+HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(buf.array())));
   }
   hashes.close();table.close();
  }
 }
}
'''
s=s[:s.index('  try(var mask=')]+'''  try(var mask=new PrintWriter(Writer.nullWriter())){
'''+s[s.index('   for(int f=0;f<=96;f++){'):]
Path('Reference.java').write_text('\n'.join(l for l in s.splitlines() if 'V7.' not in l)+'\n')
