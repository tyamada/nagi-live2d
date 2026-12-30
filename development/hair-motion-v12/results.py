import csv
r=list(csv.DictReader(open('outline.csv')))
for a in ['all']+list(dict.fromkeys(v['view'] for v in r))+['B'+str(i) for i in range(1,11)]:
 q=[v for v in r if a in ('all',v['view'],v['art'])]
 n=sum(int(v['rows']) for v in q)
 print(a,n,*[round(sum(float(v[c])*int(v['rows']) for v in q)/n,2) for c in list(r[0])[4:-1]],sum(int(v['shaded']) for v in q))
