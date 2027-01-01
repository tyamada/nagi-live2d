import javax.imageio.ImageIO;
import java.io.*;
class Gap{
 public static void main(String[] args)throws Exception{
 var im=ImageIO.read(new File("hair-turn-072.png"));
 try(var w=new PrintWriter("gap.csv")){
 w.println("source,x,y");
 for(int offset:new int[]{0,628})for(int y=346;y<=352;y++)for(int x=244;x<=257;x++){
 int c=im.getRGB(x+offset,y),r=c>>16&255,g=c>>8&255,b=c&255;
 if(.2126*r+.7152*g+.0722*b>180&&r>b+8)w.println((offset==0?"mesh":"reference")+","+x+","+y);
 }
 }
 }
}
