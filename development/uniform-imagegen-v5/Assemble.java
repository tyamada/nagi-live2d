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
 static double clip(double x){return max(0,min(1,x));}
 static int mix(int c,int d,double w){
 int o=0xff000000;for(int k=0;k<=16;k+=8)o|=(int)round((c>>k&255)*(1-w)+(d>>k&255)*w)<<k;return o;}
 static int tint(int c,double w){
 int r=c>>16&255,g=c>>8&255,b=c&255;
 int p=sample(plate,r<g?721:r>b-36?809:847,435);
 int v=(int)round(w*min(1.,(b-g)/65.)*min(1.,(b-100)/55.)*min(1.,((p&255)-(p>>8&255))/64.)*18);
 return 0xff000000|(max(0,r-v)<<16)|(max(0,g-v)<<8)|min(255,b+v/2);}
 static BufferedImage skirt(BufferedImage a,int id){
 var o=copy(a);boolean shift=id==3042;
 if(shift){
 for(int y=124;y<=175;y++)for(int x=74;x<=187;x++){
 int c=a.getRGB(x,y),r=c>>16&255,g=c>>8&255,b=c&255;
 double u=(x-131.)/(21+.32*(y-124));
 // Only redistribute the visible pleats inside the hands.
 double stretch=clip((y-130)/30.)*clip((176-y)/7.);
 if(b-g>29&&b>115&&abs(u)<.98&&y<=173){
 int q=sample(a,x-1.7*u*stretch,y);
 c=mix(c,q,clip((b-g-29)/36.)*clip(((q&255)-(q>>8&255)-26)/32.));
 o.setRGB(x,y,tint(c,.56*clip((y-124)/5.)*clip((174-y)/4.)));}}
 }else{
 for(int y=103;y<=175;y++)for(int x=145;x<=203;x++){
 double w=clip((y-103)/27.)*clip((176-y)/24.)*clip((x-145)/36.);
 int c=sample(a,x-w*(id==2927?4:5),y);
 int b=c&255,g=c>>8&255;
 if(b-g>25&&b>106&&x>149&&y>=117){
 c=tint(c,.58*clip((y-117)/6.)*clip((x-149)/4.));}
 o.setRGB(x,y,c);}}
 return o;}
 static BufferedImage bow(BufferedImage a,int i){
 boolean left=i%40==13;
 var o=copy(a);int t=(i-2841)/40;
 int cx=(left?new int[]{123,122,90,88,95}:new int[]{135,134,169,170,160})[t];
 int cy=new int[]{64,66,66,65,65}[t];
 for(int y=-7;y<=23;y++)for(int x=-10;x<=10;x++){
 int c=o.getRGB(cx+x,cy+y),out=c;
 double scale=new double[]{3.28,3.32,3.45,3.38,3.28}[t];
 if((c&255)-(c>>16&255)>50&&(c>>8&255)<143)continue;
 int sumR=0,sumG=0,sumB=0;
 for(int j=-1;j<=1;j++)for(int k=-1;k<=1;k++){
 double sx=1179+(left?1:-1)*(x*2.91+j),sy=228+y*scale+k;
 int p=sample(plate,sx,sy),r=p>>16&255,g=p>>8&255,b=p&255;
 if(sx<1162||sx>1202||sy<214||sy>279||sy>247&&sx>1190||!(b-g>27||b-r>42||max(r,max(g,b))<93))p=c;
 sumR+=p>>16&255;sumG+=p>>8&255;sumB+=p&255;}
 out=0xff000000|(sumR/9<<16)|(sumG/9<<8)|sumB/9;
 o.setRGB(cx+x,cy+y,out);}
 return o;}
 public static void main(String[] args)throws Exception{
 String d=args[0];load(d);System.setProperty("original","true");plate=ImageIO.read(new java.io.File("plate.png"));Files.createDirectories(Path.of("tiles"));
 for(int i:new int[]{2853,2873,2893,2913,2927,2933,2953,2967,2973,2993,3013,3033,3042}){
 var a=tile(d,i);var ref=tile(d,-((i+4)/5));var o=i%5==3?bow(ref,i):skirt(a,i);
 var frame=blank(W,H+32);var g=frame.createGraphics();g.drawImage(o,0,16,null);g.dispose();ImageIO.write(frame,"png",Path.of("tiles",i+".png").toFile());System.out.println(i+","+(i%5==3?"bow":i==3042?"shift":"lean"));}}
}
