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
 static BufferedImage bow(BufferedImage a,int i){
 boolean left=i%40==13;
 var o=copy(a);int t=(i-2841)/40;
 int cx=(left?new int[]{123,122,90,88,95}:new int[]{135,134,169,170,160})[t];
 int cy=new int[]{64,66,66,65,65}[t];
 for(int y=-7;y<=23;y++)for(int x=-10;x<=10;x++){
 int c=o.getRGB(cx+x,cy+y),out=c;
 double scale=new double[]{3.28,3.38,3.45,3.38,3.28}[t];
 if((c&255)-(c>>16&255)>50&&(c>>8&255)<143)continue;
 int sumR=0,sumG=0,sumB=0;
 for(int j=-1;j<=1;j++)for(int k=-1;k<=1;k++){
 double sx=1179+(left?1:-1)*(x*2.91+j),sy=228+y*scale+k;
 int p=sample(ribbon,sx,sy),r=p>>16&255,g=p>>8&255,b=p&255;
 if(sx<1162||sx>1202||sy<214||sy>279||sy>247&&sx>1190||!(b-g>27||b-r>42||max(r,max(g,b))<93))p=c;
 sumR+=p>>16&255;sumG+=p>>8&255;sumB+=p&255;}
 out=0xff000000|(sumR/9<<16)|(sumG/9<<8)|sumB/9;
 o.setRGB(cx+x,cy+y,out);}
 return o;}
 static BufferedImage ribbon;
 static int[] ids={207,247,287,327,237,277,317,357,1917,1957,2922,2962,2932,2972,2942,2982,3022,3047,3057,3432,3472,3512,3552,3546,2913};
 static BufferedImage tones(BufferedImage a,int id,BufferedImage near){
 var o=copy(a);boolean shirt=id==3546;
 int end=shirt?120:id>2900&&id<3000?151:id==3022?164:167;
 for(int y=shirt?50:110;y<end;y++)for(int x=62;x<198;x++){
 int c=a.getRGB(x,y),r=c>>16&255,g=c>>8&255,b=c&255;
 if(!ink(c))continue;
 double w=clip((end-y)/7.)*clip((y-(shirt?50:110))/7.);
 int d=c;
 if(shirt&&b>170&&g>r+12&&b>g+7&&r>130){
 int p=plate.getRGB(900,183);
 int dr=max(0,min(12,r-(p>>16&255)+8));
 d=c-(dr<<16);w*=clip((b-r-19)/18.);}
 if(!shirt&&b-g>22&&b>104&&b-r>3){
 int p=plate.getRGB(r<g?315:r>b-38?473:422,507);
 double k=clip((b-g-22)/25.)*clip((b-104)/44.)*clip((b-r-3)/12.);
 int v=(int)round(k*max(0,min(15,((p&255)-(p>>8&255)-(b-g))*.55)));
 d=0xff000000|(max(0,r-v)<<16)|(max(0,g-v)<<8)|min(255,b+v/2);}
 int col=mix(c,d,w);
 int q=near.getRGB(x,y),qr=q>>16&255,qg=q>>8&255,qb=q&255;
 // Match only neighbouring tones in the same fabric, never move a line or hand.
 int dist=max(abs(r-qr),max(abs(g-qg),abs(b-qb)));
 if(shirt&&b>175&&r>125&&g>r+12&&b>g+7){
 col=(qb>175&&qr>125&&qg>qr+12&&qb>qg+7)?mix(c,q,.74*w*clip((28-dist)/12.)):c; col=mix(col,d,.35*w);
 }else if(!shirt&&b-g>22&&b>104&&b-r>3&&qb-qg>22&&qb>104&&qb-qr>3){
 col=mix(col,q,.46*w*clip((46-dist)/23.));}
 o.setRGB(x,y,col);}
 return o;}
 public static void main(String[] args)throws Exception{
 String d=args[0];load(d);System.setProperty("original","true");plate=ImageIO.read(new java.io.File("plate.png"));
 ribbon=ImageIO.read(Path.of(d,"uniform-imagegen-v5/plate.png").toFile());Files.createDirectories(Path.of("tiles"));
 for(int i:ids){
 var a=tile(d,i);var ref=tile(d,-((i+4)/5));int j=i<360?i%40+360:i<2000?1997:i==3546?3506:i>3400?3392:i>3040?i+40:2880+i%40;
 var o=i==2913?bow(ref,i):tones(a,i,tile(d,j));
 if(i==2913)for(int y=55;y<90;y++)for(int x=118;x<=148;x++)o.setRGB(x,y,mix(a.getRGB(x,y),o.getRGB(x,y),.56));
 if(i==3546)for(int y=120;y<H;y++)for(int x=0;x<W;x++)if(o.getRGB(x,y)!=a.getRGB(x,y))throw new Exception("hem");
 var frame=blank(W,H+32);var g=frame.createGraphics();g.drawImage(o,0,16,null);g.dispose();ImageIO.write(frame,"png",Path.of("tiles",i+".png").toFile());System.out.println(i+","+(i==2913?"bow":i==3546?"shirt":"pleat"));}}
}
