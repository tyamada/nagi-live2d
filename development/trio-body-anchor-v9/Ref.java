import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import java.io.*;
import javax.imageio.ImageIO;
class Ref {
 static int[] fs={12,23,24,36,48,60,72,84};
 static BufferedImage image(Path root,int f)throws Exception{
  var im=ImageIO.read(root.resolve(String.format("trio-key-art-v6/full/turn-%03d-front.png",f)).toFile());
  int w=im.getWidth(),h=im.getHeight(),t=h,b=0;
  for(int j=0;j<h;j++){int a=0;for(int i=0;i<w;i++){int c=im.getRGB(i,j);if(c<0&&((c>>16&255)+(c>>8&255)+(c&255)<686))a++;}if(a>5){t=Math.min(t,j);b=j;}}
  double scale=(f==12||f==23||f==72)?542./w:1430./(b-t+1);
  var out=new BufferedImage(280,260,1);var g=out.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,280,260);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.drawImage(im,140-(int)Math.round(scale*w/2),10-(int)Math.round(scale*t),(int)Math.round(w*scale),(int)Math.round(h*scale),null);g.dispose();return out;
 }
 public static void main(String[] a)throws Exception{
  var out=new BufferedImage(1120,520,1);var g=out.createGraphics();
  for(int k=0;k<8;k++)g.drawImage(a.length==1?image(Path.of(a[0]),fs[k]):ImageIO.read(new File(String.format("turn-%03d.png",fs[k]))),280*(k%4),260*(k/4),null);
  ImageIO.write(out,"png",new File(a.length==1?"refgrid.png":"modgrid.png"));
 }
}
