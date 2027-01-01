from cloth import *
import math
t=read('poses.csv')
assert len(t)==4096 and len(z)==4088
for version in ['19','21']:
 old=read('../Trio'+version+'/poses.csv')
 for a,b in zip(old,t,strict=True):
  assert (a['view'],a['pose'])==(b['view'],b['pose'])
  if version=='21':
   assert a['headX']==b['headX'] and a['headY']==b['headY']
   if a['kind']=='idle':
    assert all(a[k]==b[k] for k in ['T1','T2','hairHead','hairSuit','suitBody'])
 print(version,[(k,st.median(float(a['iou']) for a in old if a['kind']=='key' and a['scope']==k)) for k in ['body','crop']])
v=read('visible.csv');assert len(v)==8176
for ver in ['21','22']:
 print(ver,[(r['pose'],r['bandCenterY']) for r in v if r['view']=='left45' and r['version']==ver and r['pose'] in ['wave-000','wave-009','wave-018','wave-063','wave-072','wave-081']])
 print('detected',sum(bool(r['bandCenterY']) for r in v if r['version']==ver))
t2=read('change.csv')
print('worst',min(t2,key=lambda r:float(r['diff'])))
assert all(float(a['hiddenPixels'])==0 for a in read('../Trio22F/surface.csv'))
assert len(read('motion-check.csv'))==4040
assert all(abs(x['bandRelative'])<=1 and abs(x['hemRelative'])<=1 and abs(x['lengthPct'])<=1 for x in z if not x['pose'].startswith('bow'))
checks=[]
for x in z:
 if x['pose'].endswith('-000'):prev=delta=None
 if prev:
  row=dict(view=x['view'],start=prev['pose'],end=x['pose'],edge18=x['edge18'])
  ds={k:float(x[k])-float(prev[k]) for k in ['neck','band','hem','lengthPct','neck21','band21','hem21'] if x[k]!=''}
  for k in ['neck','band','hem','lengthPct','neck21','band21','hem21']:
   row[k+'Step']=ds.get(k,'');row[k+'Second']=ds[k]-delta[k] if delta and k in ds else ''
  checks.append(row);delta=ds
 prev=x
assert len(checks)==4040
write('cloth-steps.csv',checks)
for k in ['bandStep','hemStep','neckStep','bandSecond','hemSecond','neckSecond']:
 a=max(checks,key=lambda r:abs(r[k] or 0));print(k,a['view'],a['end'],round(a[k],4))
for frame in [28,40,56]:
 a=next(x for x in z if x['pose']==f'bow-{frame:03}' and x['view']=='left45')
 print(frame,*[round(float(a[k]),3) for k in ['neck','band','hem','lengthPct']])
