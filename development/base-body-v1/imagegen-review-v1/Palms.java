import java.io.*;
import javax.imageio.*;
import java.awt.*;
class Palms extends Inspect{
 public static void main(String[]args)throws Exception{
 var b=blank(1200,7*175);var g=b.createGraphics();
 var rows=java.nio.file.Files.readAllLines(java.nio.file.Path.of(args[0],"manifest.csv"));
 for(int i=0;i<70;i++){
 var r=rows.get(9+i*8).split(",");var a=fit(new File(args[0],r[2]),320);
 int x=i%10*120,y=i/10*175;
 g.drawImage(a.getSubimage(20,20,120,155),x,y+20,null);
 g.setColor(Color.black);g.drawString(i+" "+r[0],x+3,y+14);g.setColor(new Color(0,120,120,90));
 for(int k=30;k<175;k+=20)g.drawLine(x,y+k,x+119,y+k);
 for(int k=10;k<=110;k+=20)g.drawLine(x+k,y+20,x+k,y+174);
 }ImageIO.write(b,"png",new File("palms.png"));}
}
