from pathlib import Path
import csv,sys,subprocess as sp,statistics as st
def load(path):
 with open(path,encoding='utf-8-sig') as stream:return list(csv.DictReader(stream))
def delta(path):
 args=['ffmpeg','-v','error','-i',str(path),'-vf','crop=1160:1016:760:64,format=gray,tblend=all_mode=difference,format=yuv420p,signalstats,metadata=mode=print:key=lavfi.signalstats.YAVG:file=-','-f','null','-']
 result=sp.check_output(args).decode()
 values=[float(l.split('=')[1])-16 for l in result.splitlines() if l.startswith('lavfi.signalstats.YAVG=')]
 assert len(values)==510
 return [0]+values
dev=Path(sys.argv[1])
prior=dev/'trio-body-anchor-v12'
s=load('surface.csv')
assert len(s)==511 and all(all(x[k]==y[k] for k in x if k!='culledTriangles') for x,y in zip(s,load(prior/'surface.csv')))
r=load('review.csv')
assert [x['pose'] for x in s]==[x['pose'] for x in r]
for k in ['elbowCoveredR','elbowCoveredL','cuffContactR','cuffContactL','hairHead','hairUniform','uniformBody','visibleHair']:
 print(k,min(int(x[k]) for x in r))
for k in ['elbow','wrist']:
 print(k,[sum(int(x[k+v]) for x in r) for v in ['V1','V2']],sum(int(x[k+'V2'])>int(x[k+'V1']) for x in r))
v1=delta(prior/'all.mp4')
v2=delta('all.mp4')
links=[]
for i,x in enumerate(r):
 if not x['previous']:continue
 assert x['previous']==r[i-1]['pose'] and x['previous'].split('-')[0]==x['pose'].split('-')[0]
 links.append([x['previous'],x['pose'],v1[i],v2[i],round(v2[i]-v1[i],6)]+[int(x[k])-int(r[i-1][k]) for k in ['hairHead','hairUniform','uniformBody','cuffContactR','cuffContactL']])
assert len(links)==505
with open('transitions.csv','w',newline='') as stream:
 w=csv.writer(stream)
 w.writerow('from,to,v12Luma,v13Luma,change,hairHeadDelta,hairSuitDelta,suitBodyDelta,rightContactDelta,leftContactDelta'.split(','))
 w.writerows(links)
for motion in load('motions.csv'):
 a=[l for l in links if l[0].startswith(motion['motion']+'-')]
 assert len(a)==int(motion['count'])-1
 print(motion['motion'],len(a),max(a,key=lambda l:l[3])[:4])
print('largest increase',max(links,key=lambda x:x[4]))
print('largest change in wrist overlap',max(links,key=lambda x:abs(x[-2])))
