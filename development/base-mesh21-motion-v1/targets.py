import csv,json,math,sys
from pathlib import Path
def rows(d,n):
 return list(csv.DictReader(open(d/(n+'.csv'))))
def measure(d):
 doc=json.load(open(d/'motion.json'))
 def point(m,i,n):
  k=11+doc['names'].index(n)*3
  return doc['out'][m][i][k:k+3]
 f={t['pose']:t for t in rows(d,'frames')}
 j={(t['pose'],t['point']):t for t in rows(d,'joints')}
 a={t['pose']:t for t in rows(d,'support')}
 z={t['to']:t for t in rows(d,'steps')}
 def spread(i):
  x=[point('explain',i,n+'Tip.R')[0] for n in ['Thumb','Index','Middle','Ring','Little']]
  return max(x)-min(x)
 return {'arm57_pct':f['wave-057']['arms'],'arm58_pct':f['wave-058']['arms'],'arm25_pct':f['explain-025']['arms'],'pelvis15_pct':f['shift-015']['pelvis'],'thigh15_pct':f['shift-015']['thigh'],'head24_pct':f['turn-024']['head'],'head72_pct':f['turn-072']['head'],'elbow59_px':j['wave-059','Elbow.R']['dist'],'elbow60_px':j['wave-060','Elbow.R']['dist'],'arm59_pct':f['wave-059']['arms'],'arm60_pct':f['wave-060']['arms'],'middle57_58_cm':math.dist(*[point('wave',i,'MiddleTip.R') for i in (57,58)]),'finger_span25_cm_x':spread(25),'shift19_20_pct':z['shift-020']['videoChangePct'],'shift15_28_max_pct':max(float(z['shift-%03d'%i]['videoChangePct']) for i in range(16,29)),'chin_turn_max_px':max(int(t['Chin']) for k,t in a.items() if k.startswith('turn')),'chin_turn_out_count':sum(int(t['Chin'])>0 for k,t in a.items() if k.startswith('turn')),'max_support_px':max(int(t[n]) for t in a.values() for n in doc['names']),'right_hand25_px':max(int(a['explain-025'][n+'Tip.R']) for n in ['Thumb','Index','Middle','Ring','Little'])}
before=measure(Path(sys.argv[1])/'base-mesh20-motion-v1')
after=measure(Path('.'))
with open('targets.csv','w',newline='') as o:
 w=csv.writer(o,lineterminator='\n');w.writerow(['metric','v20','v21'])
 for k in before:w.writerow([k,before[k],after[k]])
