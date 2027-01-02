from pathlib import Path
import csv,json
p=next(Path('runtime').glob('*.model3.json'))
d=json.loads(p.read_bytes())
g=d['FileReferences']['Motions']={}
rows=list(csv.DictReader(open('controls.csv')))
for k,a,dt in [('turn',rows[:97],0),('mouth',rows[97:],0),('checkTurn',rows[:97],.4),('checkMouth',rows[97:],.4),('corner72',[dict(rows[72],ParamFringe=1)],600)]:
 n=len(a) if dt else len(a)-1
 m=dict(Version=3,Meta=dict(Duration=n*dt if dt else n/30,Fps=30,Loop=False,AreBeziersRestricted=True,CurveCount=8,TotalSegmentCount=n*8,TotalPointCount=(n+1)*8,UserDataCount=0,TotalUserDataSize=0),Curves=[])
 for key in list(a[0])[1:]:
  seg=[0,float(a[0][key])]
  for j in range(1,n+1):seg.extend([2 if dt else 0,round(j*dt if dt else j/30,8),float(a[min(j,len(a)-1)][key])])
  m['Curves'].append(dict(Target='Parameter',Id=key,Segments=seg,FadeInTime=0,FadeOutTime=0))
 name=k+'.motion3.json'
 (p.parent/name).write_text(json.dumps(m,indent=1))
 g[k]=[dict(File=name,FadeInTime=0,FadeOutTime=0)]
p.write_text(json.dumps(d,indent=1))
