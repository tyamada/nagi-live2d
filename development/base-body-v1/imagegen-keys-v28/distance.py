import csv,math
def points(s):
 return sorted(tuple(map(float,p.split(':'))) for p in s.split('|') if p)
with open('joint-distance.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow(['pose','view','screenLeft','screenRight'])
 n=0
 for r in csv.DictReader(open('views.csv')):
  k,a=points(r['knee']),points(r['ankle'])
  d=['','']
  if len(k)==len(a)==2 and min(k[1][0]-k[0][0],a[1][0]-a[0][0])>5:
   d=[round(math.dist(x,y),2) for x,y in zip(k,a)]
   n+=1
  w.writerow([r['pose'],r['view'],*d])
 print(n)
