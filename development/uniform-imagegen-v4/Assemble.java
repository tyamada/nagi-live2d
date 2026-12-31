import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Assemble extends Check{
 static BufferedImage plate;
 static int sample(BufferedImage a,double x,double y){
 if(x<0||x>=a.getWidth()-1||y<0||y>=a.getHeight())return -1;
 int i=(int)x,j=(int)y,l=min(j+1,a.getHeight()-1);double t=x-i,v=y-j;int out=0xff000000;
 int A=a.getRGB(i,j),B=a.getRGB(i+1,j),C=a.getRGB(i,l),D=a.getRGB(i+1,l);
 for(int z=0;z<=16;z+=8)out|=(int)round(((A>>z&255)*(1-t)+(B>>z&255)*t)*(1-v)+((C>>z&255)*(1-t)+(D>>z&255)*t)*v)<<z;
 return out;}
 static BufferedImage copy(BufferedImage a){var o=blank(W,H);var g=o.createGraphics();g.drawImage(a,0,0,null);g.dispose();return o;}
 static BufferedImage bow(BufferedImage a,int v){
 var o=copy(a);boolean left=v==2;
 int tx=left?829:911,ty=left?179:900;
 int at=0;
 for(int y=61;y<=69;y++){
 int c=center(a),x=c;
 for(int d=0;d<37;d++){int j=c+(left?-d:d);if(ink(a.getRGB(j,y)))x=j;else if(abs(x-c)>4)break;}
 at+=x;}
 int shift=round(at/9f)-1,cy=65;
 for(int y=-8;y<22;y++)for(int x=-16;x<=16;x++){
 int sx=tx+round(x*1.78f),sy=ty+round(y*1.89f);
 int c=plate.getRGB(sx,sy),r=c>>16&255,g=c>>8&255,b=c&255;
 if(left?(sx>862||sy<167||sy>221||sx<810||sx+sy>1051):(sx<883||sx>934||sy<887||sy>941||sx-sy< -18))continue;
 if(b-r>32||r-g>55&&b>g||b-g>32||max(r,max(g,b))<90)o.setRGB(shift+x,cy+y,c);}
 return o;}
 static BufferedImage sheet;
 static double mid(BufferedImage a,int y){
 double n=0;for(int i=-5;i<=5;i++){int[] z=profile(a,y+i);n+=(6-abs(i))*(z[0]+z[1])/2.;}return n/36;}
 static int filtered(double x,double y){
 long s=0;
 for(int j=-1;j<=1;j++)for(int k=-1;k<=1;k++){
 int c=sample(sheet,x+k*1.25,y+j*1.25);
 s+=((c>>16&255L)<<24)+((c>>8&255)<<12)+(c&255);}
 return (int)(0xff000000|((s>>>24)/9<<16)|(((s>>12)&4095)/9<<8)|(s&4095)/9);}

 static BufferedImage foot(BufferedImage a,BufferedImage ref,int i){
 boolean side=i%40==15,sock=i%5==4;
 var o=copy(a);
 int start=sock?224:283;
 for(int y=192;y<start+5;y++){
 double t=min(1,(y-192)/22.);

 double dx=t*(mid(a,y)-mid(ref,y));
 for(int x=0;x<W;x++)o.setRGB(x,y,sample(a,x+dx,y));}
 for(int y=start;y<H;y++){
 double m=mid(ref,min(y,285));
 double sy=sock?886+(y-224)*362./95:side?1113+(y-283)*141./36:1104+(y-283)*159./36;
 for(int x=0;x<W;x++){
 double t=min(1,max(0,(y-(sock?281:287))/16.));
 double sx=side?224+(x-m)*3.85:sock?543+(x-m)*4.16:884+(x-m)*3.7;
 sx=sx*(1-t)+t*((side?179:sock?499:918)+(x-130)*(side?3.7:sock?4.22:4.14));
 int rgb=abs(x-130)>50?-1:filtered(sx,sy);
 if(y<start+5){
 double w=(y-start+1)/6.;int src=o.getRGB(x,y),dst=0xff000000;
 for(int bit=0;bit<=16;bit+=8)dst|=(int)round(w*(rgb>>bit&255)+(1-w)*(src>>bit&255))<<bit;
 rgb=dst;}
 o.setRGB(x,y,rgb);}}
 return o;}
 public static void main(String[] args)throws Exception{
 String d=args[0];load(d);System.setProperty("original","true");
 sheet=ImageIO.read(new java.io.File("plate.png"));
 plate=ImageIO.read(Path.of(d,"uniform-imagegen-v3/plate.png").toFile());
 Files.createDirectories(Path.of("tiles"));
 for(int i=1;i<=3880;i++){
 boolean shoe=i%40==15&&i>40&&i<2840||i%40==0&&i>3560,sock=i%40==19&&i>40&&i<1600;
 boolean ribbon=i%40==33&&i>1600&&i<2840;
 if(!shoe&&!sock&&!ribbon)continue;
 var a=tile(d,i);var ref=tile(d,-((i+4)/5));
 var o=ribbon?bow(ref,6):foot(a,ref,i);
 var frame=blank(W,H+32);var g=frame.createGraphics();g.drawImage(o,0,16,null);g.dispose();ImageIO.write(frame,"png",Path.of("tiles",i+".png").toFile());System.out.println(i+","+(shoe?"shoe":sock?"sock":"bow"));
 }}}
