import csv,gzip,sys,statistics as st
from pathlib import Path
def rows(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
d=Path(sys.argv[1]);ref={};n=260*320
data=rows(d/'uniform-imagegen-v11/images.csv')
with gzip.open('../../UniformCheck/V3/ref.gz') as f:
 for i in range(0,len(data),5):
  r=data[i];v=f.read(n)
  if r['view']=='front' and r['pose']!='idle':
   for k in range(5):assert v.translate(bytes(int(bool(x&1<<k)) for x in range(256))).count(1)==int(data[i+k]['area'])
   ref[r['pose']]=v
assert len(ref)==96
def feature(data):
 rows=[]
 for k in (1,2):
  u=data.translate(bytes(int(bool(x&k)) for x in range(256)))
  a=[]
  for j in range(320):
   v=u[j*260:j*260+260]
   if v.count(1)>=3:a.append((j,v.index(1),v.rindex(1)))
  rows.append(a)
 shirt,skirt=rows
 return [shirt[0][0],skirt[0][0],skirt[-1][0],skirt[0][0]-shirt[0][0],skirt[-1][0]-skirt[0][0]+1,max(y-x+1 for j,x,y in skirt),round(st.mean((x+y)/2 for j,x,y in skirt[:5]),1)]
r=rows('probe.csv')
def offset(x,k):return float(x[k])-float(r[0][k])
def fmt(x):return round(x,2)
m=[]
with gzip.open('suit.gz') as f:
 for x in r:
  key=x['pose'];mo,fr=key.split('-')
  target=min((p for p in ref if p.startswith(mo+'-')),key=lambda p:abs(int(p.split('-')[1])-int(fr)))
  a=feature(f.read(n));b=feature(ref[target])
  m.append([key,target,int(target.split('-')[1])-int(fr),*a,*b,*[fmt(i-j) for i,j in zip(a,b)],fmt(offset(x,'post_beltX')-offset(x,'bodyWaistX')),fmt(offset(x,'post_beltY')-offset(x,'bodyWaistY')),fmt(offset(x,'post_knotY')-offset(x,'collarY'))])
names='shirtTop beltTop hem torsoHeight skirtHeight skirtWidth waistX'.split()
with open('matches.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow(['pose','reference','frameOffset']+[p+k for p in ['model_','ref_','delta_'] for k in names]+['beltBodyDx','beltBodyDy','knotCollarDy']);w.writerows(m)
assert sum(x[2]==0 for x in m)==96
for mo in rows('motions.csv'):
 s=[x for x in m if x[0].startswith(mo['motion']) and not x[2]]
 print(mo['motion'],len(s),[fmt(st.mean(x[k] for x in s)) for k in [20,21,22]],max(s,key=lambda x:abs(x[21]))[0])
for i in [-3,-2,-1]:
 x=max(m,key=lambda x:abs(x[i]));print(x[0],x[-3:])
for k in ['turn-024','turn-072','shift-050','bow-040','wave-054','explain-036']:
 x=next(y for y in m if y[0]==k);print(k,x[6:9],x[13:16],x[-3:])
with open('steps.csv','w',newline='') as f:
 w=csv.writer(f);keys='post_shirtSpan post_skirtSpan post_skirtWidth skinLeft skinRight crown'.split()
 w.writerow(['previous','pose',*keys,'beltBodyDx','beltBodyDy'])
 changes=[]
 for i in range(1,len(r)):
  if r[i]['pose'].endswith('-000'):continue
  a,b=r[i-1:i+1]
  line=[a['pose'],b['pose'],*[fmt(float(b[k])-float(a[k])) for k in keys],*[fmt(m[i][k]-m[i-1][k]) for k in [-3,-2]]]
  w.writerow(line);changes.append(line)
 assert len(changes)==505
 for j in [2,3,5,6,8]:
  x=max(changes,key=lambda x:abs(x[j]));print(x[0],x[1],j,x[j])
