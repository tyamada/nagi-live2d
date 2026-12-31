import csv,statistics as st
r={(a['pose'],a['source'],a['zone']):a for a in csv.DictReader(open('samples.csv'))}
with open('summary.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['zone','measure','pairs','artMedian','v3Median','medianDelta','medianRatio'])
 for z in ['sleeve','hand','440','490','570','630','700']:
  for n in ['width','gap']:
   pairs=[(float(a[n]),float(r[k,'v3',z][n])) for (k,s,h),a in r.items() if h==z and s=='art' and (k,'v3',z) in r and a[n]]
   if not pairs:continue
   row=[z,n,len(pairs),*[round(st.median(l),3) for l in zip(*[(x,y,y-x,x/y) for x,y in pairs])]]
   print(*row);w.writerow(row)
