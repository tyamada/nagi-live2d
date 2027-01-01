import java.io.*;
import java.awt.*;
import java.awt.image.*;
import javax.imageio.ImageIO;
class Eye{
 public static void main(String[] args)throws Exception{
  String p="left90/turn-072";
  BufferedImage face=new BufferedImage(760,1016,BufferedImage.TYPE_3BYTE_BGR);
  var g=face.createGraphics();
  g.setColor(new Color(250,252,250));g.fillRect(0,0,760,1016);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  g.drawImage(ImageIO.read(new File(p+"-bare.png")),0,0,760,1016,null);g.dispose();
  int i=0;
  var sheet=new BufferedImage(960,320,1);var out=sheet.createGraphics();
  for(var image:new BufferedImage[]{face,ImageIO.read(new File("../Trio25/"+p+".png")),ImageIO.read(new File(p+".png"))}){
   int visible=0;
   for(int y=130;y<142;y++)for(int x=331;x<345;x++){
    if(face.getRGB(x,y)==image.getRGB(x,y))visible++;
   }
   System.out.println(i+" identical pixels "+visible+" / 168");
   out.drawImage(image,320*i,0,320*i+320,320,318,116,358,156,null);i++;
  }
  out.dispose();ImageIO.write(sheet,"png",new File("eye.png"));
 }
}
