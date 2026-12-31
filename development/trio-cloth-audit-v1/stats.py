import csv,statistics as st
with open('samples.csv') as f:rows=list(csv.DictReader(f))
assert len(rows)==170
with open('summary.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n');w.writerow(['group','n','metric','art','v3','pairedDelta'])
 for name in ['nonBow','wave','explain','shift','turn','bow']:
  a=[r for r in rows if (not r['pose'].startswith('bow') if name=='nonBow' else r['pose'].startswith(name))]
  for k in ('bandY','hemY','length','width90','sag'):
   if not a[0][k]:continue
   vals=[]
   for x,y in zip(a[::2],a[1::2]):
    assert x['pose']==y['pose'] and x['source']=='art' and y['source']=='v3'
    l,r=float(x[k]),float(y[k]);vals.append((l,r,r-l))
   row=[name,len(vals),k,*map(st.median,zip(*vals))]
   w.writerow(row);print(*row)
print([x for x in rows if x['sag'] and abs(float(x['sag']))>15][:4])
