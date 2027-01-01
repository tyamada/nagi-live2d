import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
class Panels{
 public static void main(String[] args)throws Exception{
  var out=new BufferedImage(1560,1680,1);var g=Detail.start(out);
  int[] frames={0,4,5,16,17,18,24,31,48,62,72,73,78,79,84,92};
  for(int i=0;i<16;i++){
   int x=780*(i/8),y=210*(i%8);
   g.drawString("F"+frames[i]+"   /   Body                        Composite                   S1      S2      S3      S4",x+22,y+24);
   var pic=ImageIO.read(new File("side"+i+".png"));
   for(int j=0;j<3;j++)g.drawImage(pic,x+260*j,y+30,x+260*j+260,y+206,260*j,0,260*j+260,176,null);
  }
  ImageIO.write(out,"png",new File("locks.png"));
 }
}
