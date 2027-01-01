import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
import java.nio.file.*;
import java.util.Locale;
class EyeWindow {
 public static void main(String[] a)throws Exception{
  var sheet=new BufferedImage(1276,796,1);
  var g=sheet.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  g.setColor(new Color(0x141c2a));g.fillRect(0,0,1276,796);
  g.setFont(new Font("SansSerif",1,19));g.setColor(Color.WHITE);
  g.drawString("NAGI    /    EYE DETAIL     F73 - F75",24,32);
  g.setFont(new Font("SansSerif",0,16));g.drawString("Mean absolute RGB error   /   face only",927,32);
  for(int i=0;i<6;i++){
   String sub=i<3?"":"free/";
   int f=73+i%3,y=84+i*120+(i>=3?6:0);
   for(int col=0;col<3;col++){
    String root=(col==0?a[0]+"/":"")+sub;
    var img=ImageIO.read(new File(root+String.format("turn-%03d.png",f)));
    String[] row=Files.readAllLines(Path.of(root+"frames.csv")).get(f+1).split(",");
    int x=24+414*col,u=166+(col==2?628:0);
    g.setColor(new Color(col==1?0x9af1dc:0xd4deec));
    g.drawString(col==2?"ImageGen    F72    /    "+(f==72?"same frame":"nearest key"):
      (i<3?"FULL":"FREE")+"   v"+(27+col)+"     F"+f+"     /     "+String.format(Locale.ROOT,"%.3f",Double.parseDouble(row[5])),x,y-9);
    g.drawImage(img,x,y,x+400,y+88,u,310,u+360,402,null);
   }
  }
  g.dispose();ImageIO.write(sheet,"png",new File("eye-window.png"));
 }
}
