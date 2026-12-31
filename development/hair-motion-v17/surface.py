from pathlib import Path
import sys,json,subprocess
d=Path(sys.argv[1]);b=d/'base-body-v1/motion-v5'
s=(b/'Draw.java').read_text(encoding='utf8')
s=s[:s.index(' static void tube')]+Path('sample.txt').read_text(encoding='utf-8-sig')+'\n'+s[s.index(' static void link'):s.index(' static BufferedImage render')]+ ' }'
for a,n in [('tube(h,h.add','0'),('link(c,h,','1'),('tube(base,c,','2'),('V e=p("Ear"','3'),('tube(a,b,X,','4'),('tube(b,w,X,','5'),('tube(w,palm,','6'),('V hip=p','7')]:
 assert s.count(a)==1,a
 s=s.replace(a,'zone='+n+';'+a)
Path('Draw.java').write_text(s,encoding='utf8')
f=json.load(open(b/'frames.json'))
with open('joints.txt','w') as out:
 print(*f['names'],file=out)
 for m,seq in f['out'].items():
  for i,r in enumerate(seq):print(f'{m}-{i:03}',*r,file=out)
subprocess.run(['java','-Xmx768m','Draw.java',str(d/'hair-motion-v16/bones.csv.gz'),'bones.csv.gz'],check=True)
