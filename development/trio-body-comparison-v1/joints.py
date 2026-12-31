import csv,math,sys,statistics as st,subprocess as sp
from pathlib import Path
d=Path(sys.argv[1])
def write(name,rows):
 with open(name+'.csv','w',newline='') as f:
  w=csv.DictWriter(f,rows[0],lineterminator='\n');w.writeheader();w.writerows(rows)
data={}
for pose,n,*p in csv.reader(open('projection.csv')):data.setdefault(pose,{})[n]=list(map(float,p))
dots={r['pose']:r['dots'] for r in csv.DictReader(open(d/'base-body-v1/imagegen-keys-v47/raw.csv')) if r['view']=='front'}
meta={p:(int(a),k) for p,a,_,k,_ in (l.strip().split('|') for l in open('sources.txt'))}
rows=[];prev=None
with sp.Popen(['ffmpeg','-v','error','-i',d/'trio-body-review-v1/all.mp4','-pix_fmt','rgb24','-f','rawvideo','-'],stdout=sp.PIPE) as vid:
 for pose,a,b,c in csv.reader(open('transform.csv')):
  a,b,c=map(float,(a,b,c));frame=vid.stdout.read(1184*1586*3);assert len(frame)==1184*1586*3
  f=int(pose[-3:]);q=data[pose];j,k=meta[pose]
  for n,(x,y,u,v) in q.items():
   def on(x,y):
    i=(round(y)*1184+round(x))*3
    return sum(frame[i:i+3])<705
   def test(x,y):return any(on(x+h,y+l) for h in (-4,0,4) for l in (-4,0,4))
   s=n.split('.')[0];side=n[-2:]
   parent={'Shoulder':'Neck','Elbow':'Shoulder'+side,'Wrist':'Elbow'+side,'Palm':'Wrist'+side,'Knee':'Hip'+side,'Ankle':'Knee'+side,'Head':'Neck'}.get(s)
   gaps=0
   if parent:
    X,Y=q[parent][:2];gaps=sum(not test(x+(X-x)*i/20,y+(Y-y)*i/20) for i in range(1,20))
   xx=(x-a)*c;yy=(y-b)*c
   choices=[]
   if pose in dots and s in ('Shoulder','Elbow','Hip','Knee','Ankle','Wrist'):
    for z in dots[pose].split('|'):
     if not z:continue
     dx,dy,area,*_=map(float,z.split(':'));dx*=2.25;dy*=2.25
     dist=math.hypot(dx-xx,dy-yy)
     if area>=10 and dist<42:choices.append((dist,dx,dy))
   diff,h,l=min(choices) if choices else ('','','')
   rows.append(dict(pose=pose,joint=n,x720=round(xx,2),y720=round(yy,2),dxBone=round((x-u)*720/1442,2),dyBone=round((y-v)*720/1442,2),distance=round(math.hypot(x-u,y-v)*720/1442,2),step=round(math.dist(q[n][:2],prev[n][:2])*720/1442,2) if f else '',inside=int(test(x,y)),bridgeMiss=gaps if parent else '',markerCandidate=round(diff,2) if diff!='' else '',markerX=h,markerY=l))
  prev=q
assert len(rows)==511*19
write("joints",rows)
for m in ['wave','explain','bow','shift','turn','mouth']:
 sub=[r for r in rows if r['pose'].startswith(m)]
 for col in ['distance','step']:
  t=max(sub,key=lambda r:r[col] or 0);print(m,col,t['pose'],t['joint'],t[col])
print('miss',sum(not x['inside'] for x in rows),sum(bool(x['bridgeMiss']) for x in rows))
for t in rows[:19]: print(t['joint'],t['dxBone'],t['dyBone'])
