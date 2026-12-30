from base import *
def run(seq,i,k,v):
 return fixed(i,k,v) if k.startswith('B') else single(seq,i,k,v)
frames['out']={'bow':seq}
poses=[f'bow-{i:03}' for i in range(81)]
exec("tab=writer"+(d/'hair-motion-v9/motion.py').read_text().split('tab=writer')[1].replace('[0]+ids,ids+[len(seq)-1]','ids[:-1],ids[1:]'))

with open('prior.txt','w') as out,open('draw.txt') as src:
 for line in src:
  id,v,*_=line.split();i=int(id[-3:]);t=views.index(v)*pi/4
  if i not in (16,28,40,56,64):
   for _ in range(415):next(src)
   continue
  out.write(line)
  for _ in range(7):out.write(next(src))
  for k in keys:
   for j,p in enumerate(run(seq,i,binding[v,k],v)):
    a=next(src).split()
    if k.startswith('B'):
     x,y,z=filtered(i,binding[v,k],v)[j]
     a[2:4]=[str(round(592+x*cos(t)-z*sin(t),5)),str(round(y,5))]
    print(*a,file=out)
