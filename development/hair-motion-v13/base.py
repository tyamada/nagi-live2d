from pathlib import Path
import sys
exec((Path(sys.argv[1])/'hair-motion-v9/motion.py').read_text().split("tab=writer")[0])
from probe import rings
profile=rings((b/'Draw.java').read_text())
seq=frames['out']['bow']
def local(i,p):
 f=seq[i];a=joint(f,'Pelvis');_,y,z=sub(joint(f,'Collar'),a);l=hypot(y,z)
 x,h,r=sub(p,a)
 return x/K,(h*y+r*z)/l**2,(r*y-h*z)/l/K
def width(v,k,j):
 return float(ref[v,k,j]['width'])/K

from functools import lru_cache
art={(v,bone):k for (v,k),bone in binding.items()}
@lru_cache(None)
def half(k,j):
 return max(width(v,art[v,k],j) for v in views)/2
@lru_cache(None)
def tor(i):
 f=seq[i];a=joint(f,'Pelvis');_,y,z=sub(joint(f,'Collar'),a);l=hypot(y,z)
 return a,y/l,z/l,l/K
def coords(i,p):
 a,c,s,h=tor(i)
 return [(x/K,((y-a[1])*c+(z-a[2])*s)/K,((z-a[2])*c-(y-a[1])*s)/K) for x,y,z in p]
H=tor(0)[3]
print('height variation',max(abs(tor(i)[3]-H) for i in range(81)))
# Maximal rear depth at the closest lateral point of the strip
def gap(p,w):
 x,h,r=p;t=h/H
 if not -.18<t<1.02:return 99
 for a,e in zip(profile,profile[1:]):
  if t<=e[0]:break
 u=(t-a[0])/(e[0]-a[0])
 X=a[1]+(e[1]-a[1])*u;Y=a[2]+(e[2]-a[2])*u;O=a[3]+(e[3]-a[3])*u
 x=max(0,abs(x)-w)
 if x>X:return 99
 return r-O-Y*sqrt(max(0,1-(x/X)**2))-(.75 if t<=.32 or t>=.91 else .45)
def twist(p,A,B):
 q=p[:5]
 for j in range(4,16):
  angle=A*(.45,.82,1,1,.8,.45,.12,0,0,0,0,0)[j-4]+B*(0,0,0,0,0,0,.2,.55,.9,1,1,.85)[j-4]
  x,y,z=p[j];X,Y,Z=p[j+1];c=cos(angle);s=sin(angle)
  a,b1,r=q[-1]
  q.append((a+X-x,b1+(Y-y)*c-(Z-z)*s,r+(Z-z)*c+(Y-y)*s))
 return q
def sample(i,k,p,n=4):
 pts=coords(i,p);m=[(99,0),(99,0)]
 for j in range(5,16):
  x,h,r=pts[j];X,U,R=pts[j+1];w=half(k,j);W=half(k,j+1)
  for l in range(n+int(j==15)):
   t=l/n;u=h+(U-h)*t
   a=int(u<.48*H)
   val=gap((x+t*(X-x),u,r+t*(R-r)),w+t*(W-w))
   if val<m[a][0]:m[a]=(val,j+t)
 return m

def ease(i):
 u=min(1,i/14,(80-i)/14)
 return u*u*(3-2*u)
@lru_cache(None)
def solve(i,k,v,factor):
 p=filtered(i,k,v)
 if not factor:return p
 def raw(t):
  pulse=exp(-((t-46)/14)**2)*ease(t)
  return twist(filtered(t,k,v),-.118*factor,(.026-.143*pulse)*factor)
 q=raw(i)
 if 22<=i<=66:
  w=min(1,(i-22)/7,(66-i)/7)
  w=factor*w*w*(3-2*w)
  chains=[raw(t) for t in range(i-4,i+5)]
  delta=[w*(sum(z)/9-x) for z,x in zip(zip(*(a[-1] for a in chains)),q[-1])]
  target=plus(q[-1],delta)
  for _ in range(3):
   delta=sub(target,q[-1])
   out=q[:9]
   for j in range(9,17):
    vec=sub(q[j],q[j-1])
    u=plus(vec,[z*.16*sin((j-8)*pi/9) for z in delta])
    out.append(plus(out[-1],[z*lens[k]['lengths'][j-1]/hypot(*u) for z in u]))
   q=out
 return q
def baseline(i,k,v):return solve(i,k,v,ease(i))

@lru_cache(None)
def path(i,k,v,surface):
 # Unwind the static offset in the lower half below the upper back
 def at(t):
  w=ease(t)
  if not surface:return baseline(t,k,v)
  q=solve(t,k,v,1.)
  if w==1:return q
  w=ease(t)
  out=q[:9]
  for j in range(9,17):
   u=rot(sub(q[j],q[j-1]),0,-(1-w)*(.033,.031,.016,.005,.001,0,0,0)[j-9])
   out.append(plus(out[-1],u))
  return out
 q=at(i)
 if 48<i<66:
  w=sin(pi*(i-48)/18)**2
  u=at(i-1);r=at(i+1)
  delta=[w*.33*(a+b1-2*x) for a,b1,x in zip(u[-1],r[-1],q[-1])]
  target=plus(q[-1],delta)
  for _ in range(4):
   out=q[:6]
   delta=sub(target,q[-1])
   for j in range(6,17):
    vec=plus(sub(q[j],q[j-1]),[z*.14*sin((j-5)*pi/12) for z in delta])
    out.append(plus(out[-1],[z*lens[k]['lengths'][j-1]/hypot(*vec) for z in vec]))
   q=out
 return q
def fixed(i,k,v):return path(i,k,v,False)
def cloth(i,k,v):return path(i,k,v,True)
