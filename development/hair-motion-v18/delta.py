from collections import defaultdict
d=defaultdict(list)
for (p,v,b,j,*x),y in zip(map(str.split,open('grid.txt')),open('depth.txt')):
 d[v,b,int(j),p.split('-')[0]].append((p,float(y)))
print(max((abs(t),k,p) for k,l in d.items() for p,t in l))
for m in ('bow','turn','wave','shift','explain','mouth'):
 print(m,max((abs(a-b)/int(int(q[-3:])-int(p[-3:])),p,q,v,k,j) for (v,k,j,h),l in d.items() if h==m for (p,a),(q,b) in zip(sorted(l),sorted(l)[1:])))
