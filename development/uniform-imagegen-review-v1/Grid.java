import java.awt.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
class Grid extends Check{
 public static void main(String[] args)throws Exception{
 load(args[0]);var rows=Files.readAllLines(Path.of("images.csv"));
 for(String tag:new String[]{"rearBow","socks","shoes"}){
 boolean rib=tag.equals("rearBow");int cols=rib?7:14,h=rib?102:88,w=rib?140:80,z=0;
 var out=blank(w*cols,h*(rib?4:12));var g=out.createGraphics();g.setColor(Color.black);g.setFont(new Font("SansSerif",0,11));
 for(int i=1;i<rows.size();i++){
 String line=rows.get(i);if(rib?!line.contains(tag):!(line.contains("colorOrder")&&line.contains(","+tag+",")))continue;
 var a=tile(args[0],i);int x=z%cols*w,y=z/cols*h;g.drawString(""+i,x+8,y+10);
 if(rib)g.drawImage(a,x,y+12,x+w,y+h,74,26,186,98,null);
 else g.drawImage(a,x,y+12,x+w,y+h,73,175,187,320,null);
 z++;}
 ImageIO.write(out,"png",new File(tag+".png"));}}
}
