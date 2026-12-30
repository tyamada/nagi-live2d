from pathlib import Path
import sys,json
p=Path(sys.argv[1]).parent/'rig-v1'
a=json.loads((p/'rig.json').read_text())['params']
Path('ranges.txt').write_text(''.join(f"{q['id']} {q['base']} {q['scale']}\n" for q in a))
with open('bodyposes.txt','w') as f:
 ids=[q['id'] for q in a]
 print(*ids,file=f)
 for k,n in zip('wave explain bow shift turn mouth'.split(),[82,85,81,103,97,63]):
  m=json.loads((p/'motions'/(k+'.motion3.json')).read_text())
  t={c['Id']:c['Segments'][1::3] for c in m['Curves']}
  for i in range(n): print('%s-%03d'%(k,i),*(t[j][i] if j in t else 0 for j in ids),file=f)
