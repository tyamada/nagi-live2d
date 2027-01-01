import java.util.*;
import java.io.*;
import javax.imageio.ImageIO;
class Eyes {
 public static void main(String[] args)throws Exception{
  try(var o=new PrintWriter("eyes.csv")){
   o.println("edition,frame,version,luma,referenceLuma,meanAbsLumaError,meanAbsRGBError");
   for(String sub:new String[]{"","free/"})for(int f:new int[]{23,24,72})for(int v=0;v<4;v++){
    var im=ImageIO.read(new File((v<2?args[0]+"/":"")+sub+(v%2==1?"hair-":"")+"turn-0"+f+".png"));
    double a=0,b=0,err=0,rgb=0,n=0;
    for(int y=332;y<388;y++)for(int x=(f==72?244:156);x<(f==72?387:205);x++){
     int p=im.getRGB(x,y),q=im.getRGB(x+628,y);
     double u=luma(p),w=luma(q);
     a+=u;b+=w;err+=Math.abs(u-w);rgb+=Film.diff(p,q);n++;
    }
    o.printf(Locale.ROOT,"%s,%d,%s,%.3f,%.3f,%.3f,%.3f%n",sub.isEmpty()?"full":"free",f,"v"+(19+v/2)+(v%2==1?"-fringe":""),a/n,b/n,err/n,rgb/n/3);
   }
  }
 }
 static double luma(int c){return .2126*(c>>16&255)+.7152*(c>>8&255)+.0722*(c&255);}
}
