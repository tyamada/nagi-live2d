from pathlib import Path
import posixpath,csv,sys,hashlib
def read(p):return list(csv.DictReader(open(p,encoding='utf-8-sig')))
def save(p,a):
 with open(p+'.csv','w',encoding='utf-8',newline='') as f:
  w=csv.DictWriter(f,fieldnames=list(a[0]),lineterminator='\n');w.writeheader();w.writerows(a)
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
K=Path(sys.argv[1]);D=K.parent.parent;V=D/'trio-key-art-v6'
if __name__=='__main__':
 a=[]
 changes={(r['pose'],r['view']):r for r in read('selection.csv')}
 for r in read(K/'manifest.csv'):
  p,v=r['pose'],r['view'];o=posixpath.normpath('../imagegen-keys-v18/'+r['file']);t=changes.get((p,v));n='keys/'+p+'-'+v+'.png' if t else o
  assert sha(K/r['file'])==r['sha256']
  a.append(dict(pose=p,view=v,file=n,sha256=sha(Path(n)) if t else r['sha256'],original=o,method=t['method'] if t else '',cell=t['cell'] if t else ''))
 save('manifest',a)
