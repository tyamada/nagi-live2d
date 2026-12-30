import java.awt.*;
import java.io.*;
import java.awt.image.*;
import javax.imageio.*;
import java.nio.file.*;
class Proof extends Audit{
 public static void main(String[] args)throws Exception{
  var im=blank(3*592,2*445);var g=gfx(im);
  for(int m=0;m<6;m++){
   int f=Integer.parseInt(args[m*2]);String v=args[m*2+1];String id=String.format("%s-%03d.png",en[m],f);
   var a=ImageIO.read(new File("art/"+v+"-"+id));var b=ImageIO.read(new File(v+"/"+id));
   int x=m%3*592,y=m/3*445;
   g.drawImage(norm(a,m>=4,a.getHeight()>950),x,y+42,null);g.drawImage(norm(b,m>=4,true),x+296,y+42,null);
   g.setColor(new Color(0x173148));g.fillRect(x,y,592,42);g.setColor(Color.white);label(g,x+15,y+28,19,ja[m]+"    "+jp[java.util.Arrays.asList(vs).indexOf(v)]+"    F"+f+"       原画   /   映像");
  }
  g.dispose();ImageIO.write(im,"png",new File(args[12]+".png"));
 }
}
