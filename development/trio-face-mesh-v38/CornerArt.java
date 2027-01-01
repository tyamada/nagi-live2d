package nagi;
import java.awt.image.*;
import java.awt.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
class CornerArt{
 static BufferedImage reference(Path dev)throws Exception{
  var raw=ImageIO.read(dev.resolve("trio-key-art-v6/full/turn-072-front.png").toFile());
  var ref=new BufferedImage(520,462,2);var g=ref.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.translate(260,194);g.scale(.56,.56);g.translate(-608,-492);g.drawImage(raw,0,0,null);g.dispose();return ref;
 }
 static double bell(double dx,double dy,double w,double h){
  return Math.exp(-dx*dx/(w*w)-dy*dy/(h*h));
 }
 static BufferedImage build(Path dev, boolean compact)throws Exception{
  var ref=reference(dev);
  var art=new BufferedImage(18,14,2);
  for(int j=0;j<14;j++)for(int i=0;i<18;i++){
   int x=i+213,y=j+181;
   int rgb=ref.getRGB(x,y);
   // Continue the warm edge of the outer lash beneath the overlapping hair.
   if((rgb&255)>(rgb>>16&255)){
    if(x<214||x>222||y<184||y>189)continue;
    rgb=ref.getRGB(220,186);
   }
   double shade=bell(x-224,y-185,1.2,1.3)*6-bell(x-225,y-186,.79,.85)*22
       -bell(x-222,y-189,1.8,.75)*3+bell(x-224,y-189,.82,1)*1.5;
   // The coarse deformer exposes slightly more skin under the outer tip.
   if(compact)shade-=4.8*bell(x-221,y-189,.95,.72);
   int tone=(int)Math.round(shade);
   rgb+=tone*0x010101;
   double edge=Math.min(Math.min(x-216,230-x),Math.min(y-182,193-y));
   double alpha=Math.min(1,Math.max(0,edge*.5));
   // Taper the hidden end of the lash under the moving fringe.
   if(x<=218&&y>=185&&y<=189){
    alpha=Math.max(alpha,Math.min(1,Math.max(0,(x-213)*.5))*bell(0,y-187,1,1.35));
    rgb=ref.getRGB(220,186);
   }
   art.setRGB(i,j,((int)Math.round(255*alpha)<<24)|(rgb&0xffffff));
  }
  return art;
 }

 // Supersample the warm rim between the lash and the temple lock.
 static BufferedImage detail(BufferedImage src){
  var out=new BufferedImage(90,70,2);
  var g=out.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  g.drawImage(src,0,0,90,70,null);g.dispose();
  for(int j=0;j<70;j++)for(int i=0;i<90;i++){
   double x=180+(i+.5)/5.,y=181+(j+.5)/5.;
   double u=(x-190)/1.60;
   double upper=bell(x-191.28,y-186.27,.30,.24);
   double rim=Math.exp(-Math.pow(u,10)-Math.pow((y-188.72)/.235,2));
   double low=bell(x-190.76,y-189.2,.31,.23);
   double lift=29*upper+29*rim+32*low-15*bell(x-190.28,y-189.2,.26,.23)-15*bell(x-191.27,y-189.2,.28,.24);
   int c=out.getRGB(i,j),rgb=c&0xff000000;
   for(int bit=0;bit<=16;bit+=8)rgb|=Math.max(0,Math.min(255,((c>>bit)&255)+(int)Math.round(lift)))<<bit;
   out.setRGB(i,j,rgb);
  }
  // Keep the original registered texel centers for the 1x art.
  for(int y=0;y<14;y++)for(int x=0;x<18;x++)out.setRGB(5*x+2,5*y+2,src.getRGB(x,y));
  return out;
 }
}
