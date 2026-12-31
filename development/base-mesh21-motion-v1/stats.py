import csv,statistics as st
def read(n):return list(csv.DictReader(open(n+'.csv')))
a=read('frames');j=read('joints');w=read('width')
assert len(a)==511 and len(j)==511*17 and len(w)==511*15
b=[t for t in a if t['pose']==t['reference']]
assert len(b)==96
def save(n,r):
 with open(n+'.csv','w',newline='') as f:
  g=csv.DictWriter(f,r[0],lineterminator='\n');g.writeheader();g.writerows(r)
rows=[]
for m in 'wave explain bow shift turn mouth'.split():
 z=[t for t in b if t['pose'].startswith(m)]
 r=max(z,key=lambda t:float(t['xorPct']))
 print(m,len(z),round(st.median(float(t['xorPct']) for t in z),1),r['pose'],*[r[x] for x in list(r)[5:]])
 rows.append(dict(motion=m,count=len(z),median=round(st.median(float(t['xorPct']) for t in z),2),**r))
save('peaks',rows)
rows=[]
for n in dict.fromkeys(t['point'] for t in j):
 z=[t for t in j if t['point']==n and t['dist'] and t['reference']==t['pose']]
 if not z:continue
 r=max(z,key=lambda t:float(t['dist']))
 vals=[round(st.median(float(t[x]) for t in z),1) for x in ['dx','dy','dist']]
 print(n,len(z),vals,r['pose'],r['dist'])
 rows.append(dict(joint=n,n=len(z),medianX=vals[0],medianY=vals[1],medianDistance=vals[2],peakPose=r['pose'],peak=r['dist']))
save('markers',rows)
for y in dict.fromkeys(r['y'] for r in w):
 z=[r for r in w if r['pose']==r['reference'] and r['y']==y]
 n='body' if int(y)<300 else 'left'
 z=[r for r in z if int(r[n+'Video'])*int(r[n+'Art'])>0]
 print(y,len(z),*[st.median([int(t[n+k]) for t in z] or [0]) for k in ['Video','Art']])
print('peaks',[(t['pose'],t['xorPct']) for t in sorted(b,key=lambda t:-float(t['xorPct']))[:8]])
