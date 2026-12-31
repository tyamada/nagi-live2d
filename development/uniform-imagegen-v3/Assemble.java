import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Assemble extends Check{
 static BufferedImage plate;static int[] arow=new int[W];
 static int[] edges(BufferedImage a,int y){
 var e=profile(a,y);int l=e[0],r=e[1],c=(l+r)/2,p=c,q=c;
 for(int x=l+(r-l)/4;x<r-(r-l)/4;x++){
 int j=x;while(j<=r&&!ink(a.getRGB(j,y)))j++;
 if(j-x>q-p){p=x;q=j;}x=j;}
 return new int[]{l,p,q,r+1};}
 static double map(double x,int[] from,int[] to){
 int k=x<from[1]?0:x<from[2]?1:2;
 return to[k]+(x-from[k])*(to[k+1]-to[k])/max(1.,from[k+1]-from[k]);}
 static double smooth(double[][] u,int x,int y,int lo,int hi){
 double sum=0,t=0;for(int i=-8;i<=8;i++){int weight=9-abs(i);sum+=weight*u[max(lo,min(hi,y+i))][x];t+=weight;}return sum/t;}
 static int sample(BufferedImage a,double x,double y){
 if(x<0||x>=a.getWidth()-1||y<0||y>=a.getHeight())return -1;
 int i=(int)x,j=(int)y,l=min(j+1,a.getHeight()-1);double t=x-i,v=y-j;int out=0xff000000;
 int A=a.getRGB(i,j),B=a.getRGB(i+1,j),C=a.getRGB(i,l),D=a.getRGB(i+1,l);
 for(int z=0;z<=16;z+=8)out|=(int)round(((A>>z&255)*(1-t)+(B>>z&255)*t)*(1-v)+((C>>z&255)*(1-t)+(D>>z&255)*t)*v)<<z;
 return out;}
 static BufferedImage copy(BufferedImage a){var o=blank(W,H);var g=o.createGraphics();g.drawImage(a,0,0,null);g.dispose();return o;}
 static BufferedImage align(BufferedImage a,BufferedImage b,int lo,int hi,int limit){
 var o=copy(a);double[][] dx=new double[H][W];
 for(int y=lo;y<hi;y++){
 int[] f=profile(a,y),t=profile(b,y);
 for(int x=0;x<W;x++){
 double u=max(0,min(1,(x-t[0])*1./max(1,t[1]-t[0])));
 double shift=(f[0]-t[0])*(1-u)+(f[1]-t[1])*u;
 dx[y][x]=max(-limit,min(limit,shift));}}
 for(int y=lo;y<hi;y++){
 double w=min(1.,min((y-lo)/15.,(hi-y)/16.));
 for(int x=0;x<W;x++)o.setRGB(x,y,sample(a,x+.84*w*smooth(dx,x,y,lo,hi-1),y));}
 return o;}
 static BufferedImage leg(BufferedImage a,BufferedImage base,int v,int k)throws Exception{
 int x=k==3?70:402,y=v==2?0:720;
 var crop=plate.getSubimage(x,y,260,720);
 var f=Files.createTempFile("profile",".png");
 try{ImageIO.write(crop,"png",f.toFile());return align(fit(f.toFile(),320),base,35,291,5);}finally{Files.deleteIfExists(f);}}
 static BufferedImage bow(BufferedImage a,int v){
 var o=copy(a);boolean left=v==2;
 int tx=left?829:911,ty=left?179:900;
 int at=0;
 for(int y=61;y<=69;y++){
 int c=center(a),x=c;
 for(int d=0;d<37;d++){int j=c+(left?-d:d);if(ink(a.getRGB(j,y)))x=j;else if(abs(x-c)>4)break;}
 at+=x;}
 int shift=round(at/9f),cy=65;
 for(int y=-8;y<22;y++)for(int x=-16;x<=16;x++){
 int sx=tx+x*2,sy=ty+y*2;
 int c=plate.getRGB(sx,sy),r=c>>16&255,g=c>>8&255,b=c&255;
 if(left?(sx>862||sy<167||sy>221||sx<810||sx+sy>1051):(sx<883||sx>934||sy<887||sy>941||sx-sy< -18))continue;
 if(b-r>32||r-g>55&&b>g||b-g>32||max(r,max(g,b))<90)o.setRGB(shift+x,cy+y,c);}
 return o;}
 public static void main(String[] args)throws Exception{
 String d=args[0];load(d);System.setProperty("original","true");plate=ImageIO.read(new java.io.File("plate.png"));Files.createDirectories(Path.of("tiles"));
 var rows=Files.readAllLines(Path.of(d,"uniform-imagegen-v2/images.csv"));
 for(int i=1;i<=3880;i++){
 int k=(i-1)%5,v=(i-1)/5%8,j=(i-1)/5+1;
 String line=rows.get(i);String[] f=line.split(",",-1);
 boolean side=v==2||v==6,idle=i<=40,back=k==2&&(v==3||v==5)&&Integer.parseInt(f[6])>70;
 boolean chest=k==2&&side&&!idle&&!line.contains("bow-")&&!(v==6&&i>=393&&i<=1473);
 boolean upper=line.contains("upper"),foot=idle&&side&&k>=3;
 if(!upper&&!foot&&!chest&&!back)continue;
 var a=tile(d,i);var ref=tile(d,-j);var o=copy(a);String kind="";
 if(upper){o=align(a,ref,36,k==0?120:145,5);kind="align";}
 if(i==1831){
 // The far palm emerges from behind the shirt. Keep every existing hem pixel.
 for(int y=113;y<150;y++){
 int right=profile(o,y)[1];
 for(int x=right+1;x<196;x++){
 int c=ref.getRGB(x,y);
 if(y>=126&&ink(c))o.setRGB(x,y,c);
 }}}
 if(foot){o=leg(o,ref,v,k);kind="leg";}
 if(back){o=ref;kind="hide";}
 if(chest){o=bow(ref,v);kind="bow";}
 if(k==0)for(int y=120;y<=200;y++)for(int x=0;x<W;x++)if((i!=1831||x<=profile(a,y)[1])&&o.getRGB(x,y)!=a.getRGB(x,y))throw new Exception("hem");
 var frame=blank(W,H+32);var g=frame.createGraphics();g.drawImage(o,0,16,null);g.dispose();ImageIO.write(frame,"png",Path.of("tiles",i+".png").toFile());System.out.println(i+","+kind);
 }}}
