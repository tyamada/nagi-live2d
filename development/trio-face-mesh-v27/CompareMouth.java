import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
class CompareMouth {
 public static void main(String[] args)throws Exception{
  for(String sub:new String[]{"","free/"}){
   int equal=0;
   for(int f=0;f<63;f++){
    var file=sub+String.format("mouth-%03d.png",f);
    var a=ImageIO.read(new File(args[0]+"/"+file));
    var b=ImageIO.read(new File(file));
    if(Arrays.equals(a.getRGB(46,94,560,500,null,0,560),b.getRGB(46,94,560,500,null,0,560)))equal++;
   }
   System.out.println(sub+" matching mouth frames: "+equal);
  }
 }
}
