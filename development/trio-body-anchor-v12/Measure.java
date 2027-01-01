import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
class Measure {
 public static void main(String[] a)throws Exception{
  var out=new BufferedImage(1000,960,1);var g=out.createGraphics();
  int j=0;
  for(int f:Ref.fs){
   var im=ImageIO.read(new File(String.format("turn-%03d.png",f)));
   int x=j%2*500,y=j/2*240;
   g.drawImage(im,x,y,x+500,y+240,20,110,270,230,null);
   g.setColor(Color.WHITE);g.drawString("F"+f,x+2,y+15);
   for(int u=40;u<=260;u+=10){
    g.setColor(new Color(0,100,120,70));int t=x+2*(u-20);g.drawLine(t,y,t,y+240);g.setColor(Color.ORANGE);if(u%20==0)g.drawString(""+u,t-9,y+12);
   }
   for(int v=120;v<=220;v+=10){
    g.setColor(new Color(0,100,120,70));int t=y+2*(v-110);g.drawLine(x,t,x+500,t);g.setColor(Color.ORANGE);g.drawString(""+v,x,t);
   }
   j++;
  }
  ImageIO.write(out,"png",new File("grid.png"));
 }
}
