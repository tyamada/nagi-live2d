import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
import java.awt.image.*;
import java.awt.*;
class Contact{
 public static void main(String[]args)throws Exception{
 var base=Path.of(args[0]);var rows=Files.readAllLines(base.resolve("manifest.csv"));new File("poses").mkdir();
 for(int i=0;i<24;i++){
 var b=new BufferedImage(1344,1536,1);var g=b.createGraphics();g.setColor(Color.white);g.fillRect(0,0,1344,1536);
 for(int k=0;k<32;k++){
 var r=rows.get(9+32*i+k).split(",");var a=ImageIO.read(base.resolve(r[2]).toFile());int w=a.getWidth(),h=a.getHeight();
 g.drawImage(a,168*(k%8)+(168-w)/2,384*(k/8)+(384-h)/2,null);}
 g.dispose();ImageIO.write(b,"png",new File("poses/"+i+".png"));}}
}
