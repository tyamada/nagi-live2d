import java.io.*;
import javax.imageio.*;
class Gap{
 public static void main(String[] args)throws Exception{
 System.out.println("version,part,y,gapPixels,skinStart,inkStart");
 for(String base:new String[]{args[0],"."}){
 var im=ImageIO.read(new File(base,"art/turn-084-front.png"));
 for(int y=221;y<=261;y++){
 if(y>232&&y<248)continue;
 int x=120;
 while(x<170 && (im.getRGB(x,y)>>16&255)<195)x++;
 int end=x;
 while(end<170 && (im.getRGB(end,y)>>16&255)>=195)end++;
 if(end<170)System.out.println((base.equals(".")?"v3":"v2")+","+(y<240?"brow":"eye")+","+y+","+(end-x)+","+x+","+end);
 }
 }
 }
}
