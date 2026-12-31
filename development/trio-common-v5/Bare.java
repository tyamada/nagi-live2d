import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.*;
class Bare {
 static void show(BufferedImage im)throws Exception{
  var out=new BufferedImage(504,620,1);
  var g=out.createGraphics();
  g.setColor(new Color(0xf4f6fa));g.fillRect(0,0,504,620);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.drawImage(im,0,0,504,620,466,57,718,367,null);g.dispose();
  ImageIO.write(out,"png",new File("bare.png"));
 }
}
