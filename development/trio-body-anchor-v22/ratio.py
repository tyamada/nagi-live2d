from cloth import *
import math
def bow(path):return [r for r in read(path) if r['pose'].startswith('bow-')]
xyz=bow('../Trio21/points.csv')
def val(r,k):return float(r[k])
out=[]
for v in 'front left45 left90 left135 back right135 right90 right45'.split():
 front=v=='front'
 records=bow(v+'-height.csv')
 old=bow('../Trio21/'+v+'-height.csv')
 contact=bow('bindings.csv' if front else v+'-contact.csv')
 r0=records[0]
 for i,(r,p,b,t) in enumerate(zip(records,old,xyz,contact,strict=True)):
  assert r['pose']==b['pose']==p['pose']==t['pose']
  def dy(k):return (val(xyz[0],k+'_z')-val(b,k+'_z'))*1442/169
  axis=.3*dy('Pelvis')+.7*dy('Lumbar')
  def length(a):return val(a,'hem')-val(a,'band')
  def torso(a):return val(a,'band')-val(a,'neck')
  rawneck=val(r0,'neck')+dy('Collar' if front else 'Neck')
  rawband=val(r0,'band')+axis
  right,left=[abs(val(r,k+'Shoulder')-val(r0,k+'Shoulder')-dy('Shoulder.'+k[0].upper())) if front else val(r,k+'Error') for k in ['right','left']]
  d=dict(view=v,pose=b['pose'],neckY=val(r,'neck'),axisY=rawband,bandY=val(r,'band'),hemY=val(r,'hem'),neckError=val(r,'neck')-rawneck,bandError=val(r,'band')-rawband,rightError=right,leftError=left,oldBandError=val(p,'band')-rawband,oldTorso=torso(p),torso=torso(r),torsoPct=100*(torso(r)/torso(r0)-1),extraTorsoPct=100*(torso(r)/(rawband-rawneck)-1),oldSkirt=length(p),skirt=length(r),extraSkirtPct=100*(length(r)/length(r0)-1),hemAngle=r.get('hemAngle',''),neckContact=t['collarContact' if front else 'neckCollar'],bandContact=t['bandContact' if front else 'bandShirt'],runs=t['bandRuns' if front else 'maxBandRuns'])
  out.append(d)
write('ratio.csv',out)
assert len(out)==648
for k in ['neckError','bandError','oldBandError','rightError','leftError','extraTorsoPct','extraSkirtPct','runs']:
 a=max(out,key=lambda r:abs(float(r[k])));print(k,a['view'],a['pose'],round(float(a[k]),5))
for k in ['neckContact','bandContact','runs']:print(k,min(int(x[k]) for x in out))
for r in out:
 if r['pose']=='bow-040' and r['view'] in ('front','left45','left90','right90'):print(r['view'],*[round(float(r[k]),3) for k in ['oldTorso','torso','torsoPct','oldSkirt','skirt','oldBandError']],r['hemAngle'])
