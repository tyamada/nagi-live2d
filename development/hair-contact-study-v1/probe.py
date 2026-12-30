"""Rear hair centreline vs the 96-sided torso in Draw.java. Units: cm."""
import csv, gzip, json, math, re, sys
from pathlib import Path
from collections import defaultdict

def rings(source):
    line = next(s for s in source.splitlines() if 'tube(base,c,X,' in s)
    profile = []
    for row in re.findall(r'\{([^{}]+)\}',line):
        t,rx,ry,material,*offset = row.split(',')
        profile.append((float(t),float(rx),float(ry),float(offset[0]) if offset else 0.))
    assert len(profile)==18 and 'profile.length>7?96:32' in source
    return profile

def section(profile,s):
    # Each quad has a diagonal from previous[i+1] to current[i].
    # The rear half of a parallel section is monotone in local x.
    for a,b in zip(profile,profile[1:]):
        if a[0]<=s<=b[0]:
            u=(s-a[0])/(b[0]-a[0])
            break
    else:
        return []
    def vertex(r,i):
        q=i*math.pi/48
        return r[1]*math.cos(q), r[3]+r[2]*math.sin(q)
    def mix(i,j):
        return tuple((1-u)*x+u*y for x,y in zip(vertex(a,i),vertex(b,j)))
    return [mix(i,j) for j in range(48) for i in (j,j+1)]+[mix(48,48)]

def sample(profile,s,x,d):
    # Local depth projected along the back axis, not the surface normal.
    for a,b in zip(profile,profile[1:]):
        if a[0]<=s<=b[0]:
            u=(s-a[0])/(b[0]-a[0])
            rx=a[1]*(1-u)+b[1]*u
            if abs(x)>rx: return
            if d<a[3]*(1-u)+b[3]*u: return
            break
    else: return
    # Locate the angular sector; interpolate its two planar triangles.
    i=min(47,int(math.acos(max(-1,min(1,x/rx)))*48/math.pi))
    c0,s0=angles[i]
    c1,s1=angles[i+1]
    A=(a[1]*c0,a[3]+a[2]*s0)
    B=(a[1]*c1,a[3]+a[2]*s1)
    C=(b[1]*c0,b[3]+b[2]*s0)
    D=(b[1]*c1,b[3]+b[2]*s1)
    def mix(p,q):return tuple((1-u)*v+u*w for v,w in zip(p,q))
    mid=mix(B,C)
    l,r=(mix(A,C),mid) if x>mid[0] else (mid,mix(B,D))
    if abs(r[0]-l[0])<1e-12:return d-mid[1]
    return d-(l[1]+(r[1]-l[1])*(x-l[0])/(r[0]-l[0]))

angles=[(math.cos(i*math.pi/48),math.sin(i*math.pi/48)) for i in range(49)]
def main(dev,n):
    body=dev/'base-body-v1/motion-v5'
    profile=rings((body/'Draw.java').read_text(encoding='utf8'))
    f=json.loads((body/'frames.json').read_text(encoding='utf8'))
    K=1442/169
    data=defaultdict(list)
    with gzip.open(dev/'hair-motion-v9/bones.csv.gz','rt') as stream:
        for r in csv.DictReader(stream):
            if r['pose'].startswith('bow') and r['bone'].startswith('B'):
                pts=data[int(r['pose'][-3:]),r['view'],r['bone'],r['art']]
                assert len(pts)==int(r['node'])
                pts.append((float(r['x'])/K,-float(r['z'])/K,(1529-float(r['y']))/K))
    assert len(data)==400
    sums=defaultdict(list)
    with open('probe.csv','w',newline='') as out:
        w=csv.writer(out,lineterminator='\n')
        w.writerow('frame view bone art tested minAxialGapCm chainNode torsoFraction localXcm localDepthCm'.split())
        for (i,v,k,art),pts in sorted(data.items()):
            def joint(name):
                j=11+3*f['names'].index(name)
                return f['out']['bow'][i][j:j+3]
            a,b=joint('Pelvis'),joint('Collar')
            assert a[0]==b[0]==0 and len(pts)==17
            h=math.dist(a,b)
            cy,cz=(b[1]-a[1])/h,(b[2]-a[2])/h
            hits=[]
            for j,(p,q) in enumerate(zip(pts,pts[1:])):
                for t in range(n+(j==15)):
                    x,y,z=[u+(w-u)*t/n-o for u,w,o in zip(p,q,a)]
                    s=(y*cy+z*cz)/h
                    d=y*cz-z*cy
                    if not .18<=s<=.972:continue
                    g=sample(profile,s,x,d)
                    if g is not None:hits.append((g,j+t/n,s,x,d))
            if hits:
                g,node,s,x,d=min(hits)
                poly=section(profile,s)
                cross=next(l[1]+(r[1]-l[1])*(x-l[0])/(r[0]-l[0]) for l,r in zip(poly,poly[1:]) if l[0]>=x>=r[0] and l[0]>r[0])
                assert abs(d-cross-g)<1e-7
                sums[i].append((g,v,k,art,node))
            w.writerow([i,v,k,art,len(hits)]+([round(z,7) for z in min(hits)] if hits else ['']*5))
    for i,t in sums.items():print(i,len(t),sum(a[0]<0 for a in t),sum(a[0]<-.02 for a in t),min(t))
if __name__=='__main__':
    main(Path(sys.argv[1]),int(sys.argv[2]) if len(sys.argv)>2 else 100)
