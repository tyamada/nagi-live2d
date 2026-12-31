from pathlib import Path
import sys,json,math,csv
d=Path(sys.argv[1])
g=json.loads((d/'trio-common-v1/graph.json').read_text())
def smooth(u):
 u=min(1,max(0,u))
 return u*u*(3-2*u)
def profile(k):
 a=g['motionChannels']['wave-000' if k=='idle' else k]
 bow=2*a[7]**2 if k.startswith('bow') else 0.
 yaw=math.atan2(-a[5],a[6]) if k.startswith('turn') else 0.
 far=smooth((abs(yaw)-.085)/.45)
 jaw=smooth(a[0]/.86) if k.startswith('mouth') else 0.
 edge=smooth(min(int(k[-3:]),62-int(k[-3:]))/9) if k.startswith("mouth") else 0.
 blend=smooth((int(k[-3:])-18)/12) if k.startswith("mouth") else 0.
 return [bow*a[1],1.35*bow,(-19 if yaw<0 else 2)*far,(16 if yaw<0 else 11)*far,.065*jaw,edge*(-.21+.28*blend),edge*(11-2*blend)]
with open('profile.csv','w',newline='') as f:
 w=csv.writer(f,lineterminator='\n')
 w.writerow('pose lid chinCm sidePx fringePx cheekGain jawGain cheekHairPx'.split())
 for k in g['poses']:w.writerow([k,*profile(k)])
