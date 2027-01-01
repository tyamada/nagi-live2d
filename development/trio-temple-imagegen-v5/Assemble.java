import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.*;
class Assemble{
 static double smooth(double t){t=Math.min(1,Math.max(0,t));return t*t*(3-2*t);}
 public static void main(String[] args)throws Exception{
 File dir=new File(args.length>0?args[0]:"../trio-temple-imagegen-v4");
 var sheet=ImageIO.read(new File(dir,"idle.png"));
 var src=ImageIO.read(new File("left45.png"));
 var cell=sheet.getSubimage(443,0,444,443);
 var layer=new BufferedImage(444,443,1);
 var g=layer.createGraphics();
 g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
 // Align the replacement root to the upper curve; preserve the original midsection and tip.
 for(int y=90;y<204;y++){
 double t=1-smooth((y-125)/68.);
 g.setClip(0,y,444,1);
 var tr=java.awt.geom.AffineTransform.getTranslateInstance(10*t,7*t);
 tr.scale(444./src.getWidth(),443./src.getHeight());
 g.drawImage(src,tr,null);
 }
 g.dispose();
 for(int j=90;j<204;j++)for(int i=221;i<352;i++){
 double fade=smooth(Math.min(i-221,352-i)/16.)*smooth((j-90)/17.)*smooth((204-j)/32.);
 int b=cell.getRGB(i,j),c=layer.getRGB(i,j),out=0;
 for(int l=0;l<24;l+=8)out|=(int)Math.round(((b>>l)&255)*(1-fade)+((c>>l)&255)*fade)<<l;
 cell.setRGB(i,j,0xff000000|out);
 }
 ImageIO.write(sheet,"png",new File("idle.png"));
 }
}
