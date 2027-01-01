import csv,json
from pathlib import Path
p=Path("runtime/NagiFace.model3.json")
model=json.loads(p.read_text())
motions={}
for m in ['turn','mouth']:
 rows=[r for r in csv.DictReader(open("controls.csv")) if r['pose'].startswith(m)]
 curves=[]
 for k in list(rows[0])[1:]:
  seg=[0,float(rows[0][k])]
  for i,r in enumerate(rows[1:],1):seg.extend([0,round(i/30,8),float(r[k])])
  curves.append(dict(Target="Parameter",Id=k,Segments=seg,FadeInTime=0,FadeOutTime=0))
 info=dict(Duration=round((len(rows)-1)/30,8),Fps=30,Loop=False,AreBeziersRestricted=True,CurveCount=len(curves),TotalSegmentCount=len(curves)*(len(rows)-1),TotalPointCount=len(curves)*len(rows),UserDataCount=0,TotalUserDataSize=0)
 f=m+'.motion3.json'
 (p.parent/f).write_text(json.dumps(dict(Version=3,Meta=info,Curves=curves),indent=1))
 motions[m]=[dict(File=f,FadeInTime=0,FadeOutTime=0)]
model['FileReferences']['Motions']=motions
p.write_text(json.dumps(model,indent=2))
