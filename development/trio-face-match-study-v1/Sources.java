import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
class Sources extends FacePlate{
 public static void main(String[] a)throws Exception{
  var b=new BufferedImage(1200,696,1);var g=b.createGraphics();g.setColor(new Color(32,45,67));g.fillRect(0,0,1200,696);g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",1,14));
  int i=0;
  for(String id:"wave-013 wave-041 shift-050 explain-023 mouth-020 mouth-053 mouth-013 mouth-028 mouth-036 mouth-045 mouth-048 mouth-009 turn-023 turn-024 turn-048 turn-072 bow-040 bow-056".split(" ")){
   var im=ImageIO.read(Path.of(a[0],"trio-key-art-v6","full",id+"-front.png").toFile());
   int x=i%6*200,y=i/6*232;
   g.drawString(id+"   "+im.getWidth()+" x "+im.getHeight(),x+6,y+20);
   g.drawImage(norm(im),x,y+28,null);i++;
  }
  g.dispose();ImageIO.write(b,"png",Path.of("candidates.png").toFile());
 }
}
