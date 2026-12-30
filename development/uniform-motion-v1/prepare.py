from pathlib import Path
import json,sys,csv
src=Path(sys.argv[1])
a=json.loads((src/'frames.json').read_text())
keys={r['pose'] for r in csv.DictReader((src/'manifest.csv').open())}
Path('names.txt').write_text(' '.join(a['names']))
with open('input.txt','w') as out:
 for name,rows in a['out'].items():
  for i,row in enumerate(rows):
   key=f'{name}-{i:03d}'
   print(key,int(key in keys),*row,file=out)
for d in ['art','bones','parts']:Path(d).mkdir(exist_ok=True)

s=(src/'Draw.java').read_text(encoding='utf8')
s=s.replace('static void model(){','static boolean dressed; static void model(){').replace('tube(base,c,X','if(!dressed)tube(base,c,X').replace('tube(a,b,X','if(!dressed)tube(a,b,X').replace('tube(b,w,X','if(!dressed)tube(b,w,X')
s=s.replace('tube(k,ank,X','if(dressed){link(k,k.add(ank.sub(k).m(.34)),4.15,4.62,calf);continue;}tube(k,ank,X')
s=s.replace('Math.min(1529,','Math.min(H-2,')
Path('Draw.java').write_text(s,encoding='utf8')
