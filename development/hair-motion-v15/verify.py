from base import *
# Bounds over all times. The torso is stationary in these coordinates.
def check(P,Q,k,extra=0,lift=None):
 # Upper bound on deviation of length-normalised rotation from linear interpolation
 err=1e-7;best=999
 for j in range(16):
  a,b1=P[j:j+2];c,e=Q[j:j+2]
  u=sub(b1,a);v=sub(e,c)
  err+=max(hypot(*u),hypot(*v))-hypot(*[z*.5 for z in plus(u,v)])
  if lift:
   a,b1,c,e=[(x,y,z+lift[idx]) for (x,y,z),idx in zip((a,b1,c,e),(j,j+1,j,j+1))]
  w=half(k,j);W=half(k,j+1)
  def bounds(t,T,r,R,level):
   # bilinear convex hull; x intervals include both sides of every strip
   lo=100;hi=-100;left=100;right=-100;depth=100
   for l in (r,R):
    m=w+(W-w)*l
    for h in (t,T):
     x,y,z=[(p+(q-p)*l)*(1-h)+(s+(f-s)*l)*h for p,q,s,f in zip(a,b1,c,e)]
     lo=min(lo,y);hi=max(hi,y);left=min(left,x-m);right=max(right,x+m);depth=min(depth,z)
   lo=(lo-err)/H;hi=(hi+err)/H
   if lo>1.02 or hi<-.18:return 999
   x=max(0,left-err,-right-err)
   g=999
   for l,f in zip(profile,profile[1:]):
    if f[0]<lo or l[0]>hi:continue
    low=max(l[0],lo);high=min(f[0],hi)
    t0=(low-l[0])/(f[0]-l[0]);t1=(high-l[0])/(f[0]-l[0])
    # Supporting plane of both endpoint ellipses; affine between rings.
    X=max(l[1]+(f[1]-l[1])*t0,l[1]+(f[1]-l[1])*t1)
    if X<x:continue
    Y=max(l[2],f[2])
    slope=Y*x/max(1e-8,X*sqrt(max(0,X*X-x*x)))
    A=l[3]+hypot(l[2],slope*l[1]);B=f[3]+hypot(f[2],slope*f[1])
    rear=max(A+(B-A)*t0,A+(B-A)*t1)-slope*x
    g=min(g,depth-err-rear-extra-(.75 if low<=.32 or high>=.91 else .45))
   if g>.2 or level==0:return g
   if level%3==0 and P is not Q:
    m=(t+T)/2
    return min(bounds(t,m,r,R,level-1),bounds(m,T,r,R,level-1))
   m=(r+R)/2
   return min(bounds(t,T,r,m,level-1),bounds(t,T,m,R,level-1))
  best=min(best,bounds(0,1,0,1,10))
 return best,err
def main():
 out=writer('contact','frame view bone oldSampleCm controlSampleCm newSampleCm frameLowerCm nextIntervalLowerCm extra1mmFrameCm extra1mmIntervalCm interpolationBoundCm stepPx accelerationPx lengthErrorPx')
 rows=[]
 for v in views:
  for k in keys[14:]:
   p=[cloth(i,k,v) for i in range(81)]
   a=[coords(i,q) for i,q in enumerate(p)]
   for i,q in enumerate(p):
    orig=solve(i,k,v,1.)
    assert q[:5]==orig[:5] and (i not in (0,80) or fixed(i,k,v)==filtered(i,k,v))
    old=min(sample(i,k,orig,8))[0];new=min(sample(i,k,q,8))[0]
    frame=check(a[i],a[i],k)[0]
    g,err=check(a[i],a[i+1],k) if i<80 else ('','')
    step=max(map(dist,q,p[i+1])) if i<80 else ''
    acc=max(dist(sub(y,x),sub(z,y)) for x,y,z in zip(p[i-1],q,p[i+1])) if 0<i<80 else ''
    dif=max(abs(dist(x,y)-l) for x,y,l in zip(q,q[1:],lens[k]['lengths']))
    row=[i,v,k,old,min(sample(i,k,fixed(i,k,v),8))[0],new,frame,g,check(a[i],a[i],k,.1)[0],check(a[i],a[i+1],k,.1)[0] if i<80 else "",err,step,acc,dif]
    out.writerow(row);rows.append(row)
  print(v,flush=True)
 for j in range(3,14):
  z=[r for r in rows if r[j]!='']
  m=(min if j<10 else max)(z,key=lambda r:r[j])
  print(j,m[:3],m[j],sum(r[j]<=0 for r in z),sorted(set(r[0] for r in z if r[j]<=0)) if 5<=j<=7 else '')
if __name__=='__main__':main()
