import csv
from pathlib import Path
def read(name):
 return list(csv.DictReader(Path(name+'.csv').open()))
frames=read('frames')
detail=read('layers-per-frame')
gaps=read('holes')
assert len(frames)==511 and len(detail)==511*64
assert all(int(r['components64'])==3 and not any(int(r[k]) for k in ['inverted','clipped','exposedHem']) for r in frames)
assert min(int(r[k]) for k in list(frames[0])[10:] for r in frames)>0
for r in gaps:
 s=r['borderLayers']
 r['region']='arm_to_skirt' if 'skirt' in s and 'shirt' in s else 'sock' if 'socks' in s else 'other'
with open('summary.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow('motion frames framesWithVoid largestArmSkirtVoid largestOtherVoid minOverlap maxOverlap minHemCover maxHemCover minRCuffOverlap'.split())
 for m in ['wave','explain','bow','shift','turn','mouth']:
  a=[r for r in frames if r['frame'].startswith(m)]
  b=[r for r in gaps if r['frame'].startswith(m)]
  def peak(arm):return max([int(r['pixels']) for r in b if (r['region']=='arm_to_skirt')==arm]+[0])
  def bounds(k):
   z=[int(r[k]) for r in a]
   return [min(z),max(z)]
  row=[m,len(a),len(set(r['frame'] for r in b)),peak(True),peak(False),*bounds('overlap'),*bounds('hiddenHem'),bounds('Rcuff')[0]]
  w.writerow(row);print(*row)
for l in ['shirt_RCuff','shirt_LCuff','shirt_RForearm','shirt_LForearm']:
 t=[r for r in detail if r['layer']==l]
 print(l,min(int(r['visible']) for r in t),next(r['visible'] for r in t if r['frame']=='bow-040'))
