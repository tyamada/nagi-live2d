import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
class Neighbors{
 public static void main(String[] args)throws Exception{
  var out=new BufferedImage(1090,440,1);var g=out.createGraphics();
  g.setColor(new Color(0x151c2c));g.fillRect(0,0,1090,440);g.setFont(new Font("SansSerif",1,15));
  try(var csv=new PrintWriter("neighbors.csv")){
   csv.println("edition,version,frame,referenceRGBMAE,frameChange,lumaChange");
   for(int i=0;i<4;i++){
    String sub=i<2?"":"free/";String ed=i<2?"FULL":"FREE";
    int v=27+i%2;
    BufferedImage prev=null;
    for(int f=0;f<=96;f++){
     var im=ImageIO.read(new File((v==27?args[0]+"/":"")+sub+String.format("hair-turn-%03d.png",f)));
     double luma=0;int err=0,change=0;
     for(int y=328;y<372;y++)for(int x=226;x<300;x++){
      int c=im.getRGB(x,y);err+=Film.diff(c,im.getRGB(x+628,y));
      if(prev!=null)luma+=Math.abs(Eyes.luma(c)-Eyes.luma(prev.getRGB(x,y)));if(prev!=null)change+=Film.diff(c,prev.getRGB(x,y));
     }
     csv.println(ed+","+v+","+f+","+err/(74.*44*3)+","+(prev==null?",":Double.toString(change/(74.*44*3))+","+Double.toString(luma/(74.*44))));
     prev=im;
     if(f<71||f>77)continue;
     int x=14+152*(f-71),y=110*i+18;
     g.setColor(new Color(0xa4edde));g.drawString(ed+" V"+v+"   F"+f,x,y);
     g.drawImage(im,x,y+6,x+148,y+88,226,328,300,369,null);
    }
   }
  }
  g.dispose();ImageIO.write(out,"png",new File("neighbors.png"));
 }
}
