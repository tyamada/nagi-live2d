from pathlib import Path
import sys,subprocess
d=Path(sys.argv[1]);v=d/'hair-motion-v17'
s=(v/'surface.py').read_text().replace("Path('sample.txt')","(v/'sample.txt')").replace("str(d/'hair-motion-v16/bones.csv.gz'),'bones.csv.gz'","str(v/'bones.csv.gz')").replace("s=s[:s.index", "s=s[:s.index").replace("Path('Draw.java').write_text(s,", """s=s.replace("ver<2","ver<1").replace('"surface"+(16+ver)+".csv"','"control.csv"')
Path('Draw.java').write_text(s,""")
exec(s)
s=Path('surface.py').read_text().replace("Path(sys.argv[2] if len(sys.argv)>2 else 'sample.txt')","Path('dense.txt')").replace("Path('Draw.java').write_text(s,", """s=s.replace('Files.exists(Path.of("depth.txt"))','false').replace('"contact.csv"','"denseBefore.csv"')
Path('Draw.java').write_text(s,""")
exec(s)
