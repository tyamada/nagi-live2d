from pathlib import Path
import csv,hashlib,sys
dev=Path(sys.argv[1]) if len(sys.argv)>1 else Path('..')
v9=dev/'trio-face-mesh-v55-check-v9'
v4=dev/'trio-face-mesh-v55-check-v4'
def rows(p):
 with open(p,encoding='utf-8-sig') as f:return list(csv.DictReader(f))
tests=rows('tests.csv')
for frame,region,step,layer in [(78,'face',False,'L_LashTail'),(71,'face',True,'L_JawLine'),(86,'eye',False,'L_UpperLash'),(72,'ear',False,'R_EarDetail'),(70,'L_IrisRim',True,'L_IrisRim'),(15,'eye',False,'Alt009_L_Lids')]:
 m='mouth' if frame==15 else 'turn'
 r,=[r for r in rows(v9/('intervals.csv' if step else 'frames.csv')) if r['motion']==m and int(r['end'])==frame and r['region']==region]
 t,=[t for t in tests if int(t['target'])==frame and t['mode']=='0']
 assert r['n']==t['n'] and r['matched']==t['mean'] and r['peak']==t['peak']==t['focus']
 g,=[g for g in rows('geometry.csv') if g['pose']==t['pose'] and g['layer']==layer]
 assert g['flips']==g['flat']=='0'
 for i in range(frame-1,frame+2):
  digest=rows(v4/(m+'.csv'))[i]['sha256']
  assert hashlib.sha256((v4/'raw'/f'{m}{i}.bmp').read_bytes()).hexdigest()==digest
 print(t['pose'],region,t['n'],t['mean'],t['peak'])
assert len(rows('edges.csv'))==3 and len(rows('pixels.csv'))==18
