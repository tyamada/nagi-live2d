import java.io.*;
import javax.imageio.ImageIO;
class Corner {
 public static void main(String[] args)throws Exception{
  try(var out=new PrintWriter("corner.csv")){
   out.println("edition,version,rgbMAE,darkIoU");
   for(String sub:new String[]{"","free/"})for(int v=14;v<=15;v++){
    var im=ImageIO.read(new File((v==14?args[0]+"/":"")+sub+"hair-turn-072.png"));
    int count=0,both=0,any=0,error=0;
    for(int y=332;y<371;y++)for(int x=247;x<303;x++){
     int a=im.getRGB(x,y),b=im.getRGB(x+628,y);
     boolean p=Eyes.luma(a)<65,q=Eyes.luma(b)<65;
     if(p&&q)both++;
     if(p||q)any++;
     error+=Film.diff(a,b);count++;
    }
    out.println((sub.isEmpty()?"full":"free")+","+v+","+error/(3.*count)+","+both/(double)any);
   }
  }
 }
}
