from pathlib import Path
import csv
def read(p):return list(csv.DictReader(open(p+'.csv')))
a=read('runs');r=read('targets')
with open('placement.csv','w',newline='') as fp:
 w=csv.writer(fp);w.writerow(['pose','v13SkinCandidates','minus5','centered','plus5'])
 for i,f in enumerate([12,23,24,36,48,60,72,84]):
  mask={(x,int(z['y'])) for z in a if int(z['id'])==i+8 for x in range(int(z['left']),int(z['right'])+1)}
  b=[(int(z['x']),int(z['y'])) for z in r if z['pose']=='turn-%03d'%f and z['skin']=='1']
  w.writerow(['turn-%03d'%f,len(b),*[sum((round(221+x*1.56)+dx,round(38+y*1.56)) in mask for x,y in b) for dx in [-5,0,5]]])
