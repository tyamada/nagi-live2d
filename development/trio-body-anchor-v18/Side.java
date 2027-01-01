import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
class Side extends Audit {
 public static void main(String[] a)throws Exception{
  var out=new BufferedImage(5*W,6*290,1);
  var g=out.createGraphics();g.setFont(new Font("SansSerif",1,16));
  int row=0;
  for(String v:new String[]{"right90","left90"}){
   int i=0;
   for(int f:new int[]{16,28,40,56,64}){
    String key="bow-%03d-%s.png".formatted(f,v);
    for(int j=0;j<3;j++){
     var file=j==0?Path.of(a[0],"trio-key-art-v6","full",key):Path.of(v+"-"+j+"-"+(i+1)+".png");
     int x=W*i,y=(row+j)*290;
     var img=norm(ImageIO.read(file.toFile()),false);
     g.setColor(new Color(28,48,64));g.fillRect(x,y,W,290);g.setColor(Color.WHITE);
     g.drawString(v+"   F"+f+"    "+new String[]{"Art","v17","v18"}[j],x+15,y+20);
     g.drawImage(img.getSubimage(0,0,W,262),x,y+28,null);
    }
    i++;
   }
   row+=3;
  }
  g.dispose();ImageIO.write(out,"png",new File("focus.png"));
 }
}
