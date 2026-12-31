import csv,statistics as st,collections,sys,subprocess as sp
from pathlib import Path
def read(name):return list(csv.DictReader(open(name+'.csv')))
meas=read('fine');js=read('joints');cs=read('contact')
assert len(meas)==1533 and len(js)==9709 and len(cs)==511
a=list(csv.reader(open('sources.txt'),delimiter='|'))
out=[]
for i,(p,af,_,bk,_) in enumerate(a):
 m=p.split('-')[0];f=int(p[-3:]);b=int(bk[-3:])
 art,video,body=meas[3*i:3*i+3]
 assert p==art['pose']==video['pose']==body['pose']==cs[i]['pose']
 r=dict(pose=p,frame=i,artFrame=af,artLag=f-int(af),bodyFrame=b,bodyLag=f-b,bodyIdle=int(bk not in [l[0] for l in a if l[0]==l[3] and not l[0].endswith('-000')] or b==max(int(l[0][-3:]) for l in a if l[0].startswith(m))))
 r['scope']=art['cropped'];r['eyeQualified']=int(m not in ('bow','turn','mouth') and all(59<=int(u['eyeY'])<=83 and 96<=int(u['chinY'])<=125 for u in (art,video,body)))
 for u in [art,video,body]:
  for key in ['eyeY','chinY','cheek','R255','L255','R307','L307','R359','L359','R403','L403','R454','L454','R505','L505','R568','L568','R630','L630','R680','L680','R704','L704']:
   r[u['source']+key]=int(u[key]) or ''
  r[u['source']+'face']=int(u['chinY'])-int(u['eyeY']) if int(u['chinY']) else ''
 j=js[i*19:i*19+19]
 t=max(j,key=lambda x:float(x['distance']));r['peakJoint']=t['joint'];r['peakDistance']=t['distance']
 out.append(r)
with open('frames.csv','w',newline='') as o:
 w=csv.DictWriter(o,out[0],lineterminator='\n');w.writeheader();w.writerows(out)
print('exact',sum(r['artLag']==0 for r in out),sum(r['bodyLag']==0 and not r['bodyIdle'] for r in out))
sub=[r for r in out if r['eyeQualified'] and not r['artLag'] and not r['bodyLag'] and not r['bodyIdle']]
print('n',len(sub))
for col in ['eyeY','chinY','face','cheek','L255','L307','L359','L403','L454','L505','L568','L630','L680','L704']:
 rr=[r for r in sub if all(r[s+col] for s in ('ART','VIDEO','V47') if s!='ART' or 'L' not in col or int(col[1:])>=454)]
 print(col,len(rr),[st.median([r[s+col] for r in rr if r[s+col]] or [0]) for s in ['ART','VIDEO','V47']])
for s in ['wave','explain','bow','shift','turn','mouth']:
 print(s,max((int(r['bodyLag']).__abs__(),r['pose']) for r in out if r['pose'].startswith(s)))
