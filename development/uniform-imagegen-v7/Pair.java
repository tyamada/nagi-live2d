import java.awt.image.*;
import javax.imageio.*;import java.nio.file.*;
import static java.lang.Math.*;
class Pair extends Check{
 static BufferedImage read(String d,int i,boolean old)throws Exception{
 System.setProperty("original",""+old);return tile(d,i);}
 static boolean fabric(int c,int k){
 int r=c>>16&255,g=c>>8&255,b=c&255;
 return k==1?b>165&&b-r>23&&g-r>10&&b>g:k==2?b>95&&b-g>21&&b>r: b>120&&b-g>26&&r>93||b-r>70&&g>145&&b-g<40;}
 static int diff(int a,int b){int n=0;for(int t=0;t<=16;t+=8)n+=abs((a>>t&255)-(b>>t&255));return n;}
 public static void main(String[] args)throws Exception{
 load(args[0]);String d=args[0];
 System.out.println("id,part,pixels,oldMeanRGBDelta,newMeanRGBDelta");
 for(int i:Panel.ids){
 int k=i%5;
 var a=read(d,i-40,true);var b=read(d,i,true);var c=read(d,i-40,false);var e=read(d,i,false);
 var mask=ImageIO.read(Path.of(d,"uniform-imagegen-v5/tiles/2913.png").toFile()).getSubimage(0,16,W,H);
 int n=0,old=0,now=0;
 int x1=i==2913?135:i==2953?134:130,x2=i==2913?134:i==2953?169:130;
 int y1=i==2913?64:66;
 for(int y=k==3?-7:k==1?54:118;y<(k==3?22:k==1?120:167);y++)
 for(int x=k==3?-10:-55;x<(k==3?11:55);x++){
 int v=k==3?y+y1:y,w=k==3?y+66:y;
 int l=a.getRGB(x+x1,v),r=b.getRGB(x+x2,w);
 if(!fabric(i==2913?l:mask.getRGB(x+x1,v),k)||!fabric(i==2913?mask.getRGB(x+x2,w):r,k))continue;
 n++;old+=diff(l,r);now+=diff(c.getRGB(x+x1,v),e.getRGB(x+x2,w));}
 System.out.printf(java.util.Locale.ROOT,"%d,%d,%d,%.2f,%.2f%n",i,k,n,old/(3.*n),now/(3.*n));}
 for(int i:Assemble.ids){
 var a=read(d,i,true);var b=read(d,i,false);
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){
 int l=a.getRGB(x,y),r=b.getRGB(x,y);
 if(ink(l)!=ink(r))throw new Exception("outline or hem "+i);
 }} }}
