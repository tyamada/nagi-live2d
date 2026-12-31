from pathlib import Path
import sys,subprocess
D=Path(sys.argv[1])
exec((D/'hair-motion-v9/motion.py').read_text().split("tab=writer")[0])
if not Path("draw.txt").exists():
 with open('draw.txt','w') as out:
  for id in ['idle']+list(dict.fromkeys(poses+[f'{m}-{j:03}' for m in ('turn','bow') for j in range(len(frames['out'][m]))])):
   m,i=('wave',0) if id=='idle' else (id.split('-')[0],int(id[-3:]))
   seq=frames['out'][m];f=seq[i]
   for h,v in enumerate(views):
    c,t=cos(h*pi/4),sin(h*pi/4)
    def proj(p):x,y,z=p;return (592+x*c-z*t,y,x*t+z*c)
    print(id,v,atan2(f[3],f[2]),atan2(f[7],f[6]),file=out)
    for name in marks:print(*proj(joint(f,name)),file=out)
    for k in keys:
     key=binding[v,k];r=rest[v][key]
     for j,u in enumerate(r if id=='idle' else run(seq,i,key,v)):
      z=proj(u);x,y,_=proj(r[j]);a=ref[v,k,j];g=guides.get((v,k,j))
      print(*[round(val,5) for val in (x-96,y,*z,z[0]+float(g['dx'] if g else 0),z[1]+float(g['dy'] if g else 0),float((g or a)['width']))],file=out)
s=(D/'hair-motion-v9/Hair.java').read_text()
for name in ('strand','ribbon','sideLong','temples','paintBody','underpaint'):
 i=s.index('{',s.index('static void '+name))+1
 s=s[:i]+('if(mode==4)return;' if name in ('paintBody','underpaint') else 'if(i!=15&&i!=19&&i!=22&&i!=18)return;')+s[i:]
s=s.replace('static int current,ww','static PrintWriter log;static int current,ww').replace('var input=','log=new PrintWriter("spans.txt");var input=')
s=s.replace('var base=ImageIO.read(dev.resolve("base-body-v1/motion-v5/art/"+file).toFile());','var base=new BufferedImage(ww,H,2);')
s=s.replace('if(q==0)drawFront(base);else angled(base);','if(q==0||q==4){fall(-1,q==4);fall(1,q==4);}else curtain(q);')
s=s[:s.index('   if(q==1){var c=im.createGraphics()')]+'''
   for(int k:new int[]{q==2?22:15,q==2?18:19}){
    int count=0;
    for(int y=0;y<1000;y++){
     int l=ww,r=-1;
     for(int x=0;x<ww;x++)if((bits[y*ww+x]&(1<<k))!=0){l=Math.min(l,x);r=x;}
     if(r>=l){log.println(pose+" "+v+" "+(k==22||k==15?"B2":"B6")+" "+y+" "+l+" "+(r+1));count++;}
    }
    if(count==0)throw new Error(file+" "+k);
   }
  }
  log.close();
 }
}
'''
Path('Hair.java').write_text(s,encoding='utf8')
subprocess.run(['java','-Xmx768m','Hair.java',str(D)],check=True)
