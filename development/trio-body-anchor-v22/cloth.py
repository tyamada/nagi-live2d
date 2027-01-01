import csv,statistics as st
from pathlib import Path
def read(f):return list(csv.DictReader(open(f,encoding='utf-8-sig')))
def write(f,rows):
 with open(f,'w',newline='') as fp:
  w=csv.DictWriter(fp,rows[0]);w.writeheader();w.writerows(rows)
z=[]
for v in 'front left45 left90 left135 back right135 right90 right45'.split():
 rows=read(v+'-height.csv')
 old=read('prior/'+v+'-height.csv') if v!='front' else [None]*511
 assert len(rows)==511
 for r,o in zip(rows,old,strict=True):
  m,f=r['pose'].split('-');i=int(f)
  if not i:base=r
  def diff(k):return float(r[k])-float(base[k])
  def length(a):return float(a['hem'])-float(a['band'])
  end=next(int(a['count'])-1 for a in read('motions.csv') if a['motion']==m)
  x=dict(view=v,pose=r['pose'],edge18=int(min(i,end-i)<=18),pelvis=r['pelvisY'],neck=r['neck'],band=r['band'],hem=r['hem'],bandRelative=diff('band')-diff('pelvisY'),hemRelative=diff('hem')-diff('pelvisY'),lengthPct=100*(length(r)/length(base)-1))
  for k in ['band','hem','neck']:x[k+'21']=o[k] if o else ''
  z.append(x)
write('cloth.csv',z)
for vs in [True,False]:
 for m in ['wave','explain','shift','turn','mouth','bow']:
  t=[x for x in z if (x['view']=='front')==vs and x['pose'].startswith(m)]
  print(vs,m,*[round(max(abs(x[k]) for x in t),5) for k in ['bandRelative','hemRelative','lengthPct']],round(max(float(x['neck']) for x in t)-min(float(x['neck']) for x in t),4))
for k in ['bandRuns','bandContact','collarContact']:
 t=[int(a[k]) for a in read('bindings.csv')];print(k,min(t),max(t))
for k in ['cuffContactR','cuffContactL','elbowV2','wristV2']:
 print(k,*[(min(t),max(t),round(st.mean(t),3)) for t in [[int(a[k]) for a in read(f+'/review.csv')] for f in ['../Trio21F','../Trio22F']]])
