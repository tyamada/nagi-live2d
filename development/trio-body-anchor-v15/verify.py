import csv,sys
from pathlib import Path
dev=Path(sys.argv[1])
old=dev/'trio-body-anchor-v13'
part=dev/'trio-temple-parts-v8'
def rows(p):
 with Path(p).open(encoding='utf-8-sig') as f:return list(csv.DictReader(f))
def turn(p):return [r for r in rows(p) if r['pose'].startswith('turn-')]
frames=rows('frames.csv')
ref=rows(dev/'trio-body-anchor-v14/reference.csv')
checks=rows(part/'frames.csv')
coverage=rows(part/'coverage.csv')
mask=rows('mask.csv')
review=turn('review.csv')
prev=turn(old/'review.csv')
assert len(frames)==len(ref)==len(checks)==len(review)==len(prev)==97
assert len(mask)==len(coverage)==194 and mask==rows(part/'mask.csv')
for name in ['ear.csv','surface.csv']:
 assert len(turn(name))==97 and turn(name)==turn(old/name)
assert all(int(r['hiddenPixels'])==0 for r in turn('surface.csv'))
assert frames[0]['sha256']==frames[-1]['sha256']
assert 'PanelsT.draw();' in Path('Root.java').read_text() and 'fill(' not in Path('Root.java').read_text()
for i,r in enumerate(frames):
 assert i==int(r['frame'])==int(ref[i]['frame'])
 assert r['sha256']==ref[i]['sha256']
 assert int(r['passes'])==1
 assert (int(r['T1draw']),int(r['T2draw']))==(int(48<i<96),int(0<i<48))
 assert all(int(r[k])==0 for k in ['outside','gaps','earChanges','eyeChanges','browChanges','insideLock'])
 assert r['earVisible']==checks[i]['earV8'] and r['light']==checks[i]['lightV8']
 assert int(r['frontEdge'])==int(mask[i*2+1]['fringe'])
 for k in range(2):
  assert r[f'T{k+1}area']==coverage[i*2+k]['visible']
 assert all(review[i][k]==prev[i][k] for k in review[i] if k not in ('visibleHair','meanRGBChange'))
steps=rows(part/'steps.csv')
assert len(steps)==96
with open('turn-steps.csv','w',newline='') as f:
 w=csv.writer(f);w.writerow('from to T1delta T2delta rearDelta edgeDelta earDelta lightDelta rgbV13 rgbV14'.split())
 for i,(a,b) in enumerate(zip(frames,frames[1:])):
  d=[int(b[k])-int(a[k]) for k in ['T1area','T2area','overRear','frontEdge','earVisible']]
  light=float(b['light'])-float(a['light'])
  assert sum(d[:2])==int(steps[i]['areaDeltaV8']) and abs(light-float(steps[i]['lightDeltaV8']))<.0011
  assert not (d[0] and d[1])
  w.writerow([i,i+1,*d,round(light,3),prev[i+1]['meanRGBChange'],review[i+1]['meanRGBChange']])
print('97 frames 96 transitions passed')
for k in ('T1draw','T2draw','frontEdge'):print(k,sum(int(a[k]) for a in frames))
print(max((abs(float(r['rgbV14'])-float(r['rgbV13'])),r['from']) for r in rows('turn-steps.csv')))
