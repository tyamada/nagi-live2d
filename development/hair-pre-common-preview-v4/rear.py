from measure import *
m=refs('back')
q=[zlib.decompress((p/'back.bin').read_bytes()) for p in (Path('../Motion3'),Path('.'))]
with open('rear.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow('motion frame ref oldVisible oldHit oldHidden newVisible newHit newHidden'.split())
 for i,r in enumerate(read('back.csv')):
  p=r['motion']+'-%03d'%int(r['f']);a=pix(m[p][1]) if p in m else None
  row=[r['motion'],r['f'],len(a) if a else '']
  for b in q:
   bits=array.array('I',b[204800*i:204800*(i+1)]);bits.byteswap()
   full={j for j,t in enumerate(bits[:64*256]) if t&640}
   vis={j for j in full if not bits[j]&0xfffc00}
   row.extend([len(vis),len(vis&a) if a else '',len(full-vis)])
  w.writerow(row)
r=read('rear.csv');s=[a for a in r if a['ref']]
for b in [s,[z for z in s if z['motion']=='bow']]:
 print('rear',*[avg([float(a[k]) for a in b]) for k in list(b[0])[2:]])
print('max rear',max((int(a['newVisible']),a['motion'],a['frame']) for a in r))
print('rear F40',[a for a in s if a['motion']=='bow' and a['frame']=='40'])
