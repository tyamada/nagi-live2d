import java.io.*;
import javax.imageio.*;
import java.nio.file.*;
class Show extends Check{
 public static void main(String[] args)throws Exception{
 load(args[0]);var out=blank(1280,1250);var g=out.createGraphics();
 for(int t=0;t<97;t++)for(int j=0;j<4;j++){
 var a=tile(args[0],40*t+new int[]{13,18,28,33}[j]);
 int x=(t%5*4+j)*64,y=t/5*62,c=center(a);
 g.drawImage(a,x,y,x+63,y+61,c-32,41,c+32,103,null);}
 ImageIO.write(out,"png",new File(args[1]+".png"));}}
