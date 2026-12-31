from pathlib import Path
import csv,statistics as st,collections
def read(p):return list(csv.DictReader(open(p,encoding='utf8')))
old=read(Path(__import__('sys').argv[1])/'uniform-imagegen-v3/images.csv')
new=read('images.csv')
belt=read('belts.csv')
assert len(belt)==776 and min(int(b['gold']) for b in belt)>=10
for i,(a,r) in enumerate(zip(old,new)):
 if i%5 in [0,1] or i<40:assert a['profile']==r['profile'] and a['hem']==r['hem']
def extent(row):
 widths=sorted(b-a+1 for y,a,b,n in (map(int,t.split(':')) for t in row['profile'].split('|') if t) if n>=4)
 return widths[-3] if len(widths)>2 else max(widths,default=0)
with open('continuity.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow(['id','pose','view','part','frames','v3WidthDelta','v4WidthDelta','v3AreaDelta','v4AreaDelta','v4SpanDelta','flags'])
 for r in read('steps.csv'):
  i=int(r['id'])-1
  def change(m,k):return int(m[i][k])-int(m[i-40][k])
  w.writerow([r[k] for k in ['id','pose','view','part','frames']]+[change(m,k) for k in ['width','area'] for m in [old,new]]+[extent(new[i])-extent(new[i-40]),r['flags']])
for k in ['shoe','sock','bow']:
 idx=[int(r['id'])-1 for r in read('manifest.csv') if r['change']==k]
 for a in [old,new]:
  print(k,len(idx),round(st.mean(float(a[i]['lowerDiff']) for i in idx),2),max(float(a[i]['lowerDiff']) for i in idx),max(abs(int(a[i]['width'])-int(a[i-40]['width'])) for i in idx if i-40 in idx),max(abs(int(a[i]['area'])-int(a[i-40]['area'])) for i in idx if i-40 in idx))
for a in [old,new]:
 print('eight', [a[i-1]['lowerDiff'] for i in [215,255,295,335,459,1179,1299,3880]])
print('belts', [b for b in belt if b['id'] in ('2942','2947')])
