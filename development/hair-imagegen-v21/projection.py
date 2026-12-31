import csv,itertools
def rows(name):return list(csv.DictReader(open(name+'.csv',encoding='utf8')))
def mask(r):
 return {(x,int(y)) for line in r['scan'].split('|') if line for y,z in [line.split('=')] for pair in z.split('/') for l,w in [map(int,pair.split(':'))] for x in range(l,l+w)}
a=rows('images')
with open('projection.csv','w',encoding='utf8',newline='') as fp,open('overlap.csv','w',encoding='utf8',newline='') as fo:
 p=csv.writer(fp,lineterminator='\n');o=csv.writer(fo,lineterminator='\n')
 p.writerow('id pose view part xLeft xRight leftTip rightTip mirrorTipGap sideDepthSpan'.split())
 o.writerow('pose view partA partB overlapPixels'.split())
 for i in range(0,len(a),32):
  for j in range(8):
   group=a[i+j*4:i+j*4+4];masks=[mask(r) for r in group]
   for k,(r,m) in enumerate(zip(group,masks)):
    pair=a[i+(-j%8)*4+k]
    assert len(m)==int(r['area'])
    left=min((x for x,y in m),default='');right=max((x for x,y in m),default='')
    p.writerow([r['id'],r['pose'],r['view'],r['part'],left,right,max((y for x,y in m if x<0),default=''),max((y for x,y in m if x>=0),default=''),abs(int(r['tip'])-int(pair['tip'])) if j not in (0,4) and r['tip'] and pair['tip'] else '',right-left+1 if j in (2,6) and m else ''])
   for l,h in itertools.combinations(range(4),2):
    o.writerow([r['pose'],r['view'],group[l]['part'],group[h]['part'],len(masks[l]&masks[h])])
assert len(rows('overlap'))==4656 and len(rows('projection'))==3104
