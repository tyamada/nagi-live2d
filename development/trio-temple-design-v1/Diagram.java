import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
class Diagram{
 public static void main(String[]args)throws Exception{
  var im=new BufferedImage(1240,610,1);var g=im.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  Color[] c={new Color(0x243551),new Color(0xca5427),Color.GRAY,new Color(0x008274)};
  g.setColor(Color.WHITE);g.fillRect(0,0,1240,610);
  g.setFont(new Font("Meiryo",1,23));
  int[] fs={24,60,72,84};String[] labels={"現行の補完面","回転のみ","","回転＋ワープ（5度刻み）"};
  for(int i:new int[]{0,1,3}){
   g.setColor(c[i]);int x=55+(i==3?2:i)*377;g.fillRect(x,30,37,5);g.drawString(labels[i],x+52,41);
  }
  var data=Files.readAllLines(Path.of("outlines.csv"));
  for(int n=0;n<4;n++){
   int f=fs[n],x=155+310*n;
   g.setColor(c[0]);g.drawString("F"+f,x-30,101);
   g.setColor(new Color(0xf3f6fa));g.fillRoundRect(x-146,121,292,465,15,15);
   for(int i:new int[]{0,1,3}){
    var p=new Path2D.Double();
    for(String row:data)if(row.startsWith(f+","+i+",")){
     var a=row.split(",");double u=x+3.18*(Double.parseDouble(a[2])+(n==0?-61:61)),v=145+3.18*(Double.parseDouble(a[3])-102);
     if(p.getCurrentPoint()==null)p.moveTo(u,v);else p.lineTo(u,v);
    }
    p.closePath();g.setColor(c[i]);g.setStroke(i==0?new BasicStroke(6):i==1?new BasicStroke(3,1,1,1,new float[]{8,6},0):new BasicStroke(2.8f));g.draw(p);
   }
  }
  g.dispose();ImageIO.write(im,"png",new File("diagram.png"));
 }
}
