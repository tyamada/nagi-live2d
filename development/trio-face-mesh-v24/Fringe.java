import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
class Fringe {
 public static void main(String[] args)throws Exception{
  try(var out=new PrintWriter("fringe.csv")){
   out.println("pose,reference,refChanged,upperFaceMAE,upperFaceStep,refStep,stepError,farEyeMAE");
   BufferedImage prev=null;String ref="";
   for(String line:java.nio.file.Files.readAllLines(java.nio.file.Path.of("frames.csv")).subList(1,98)){
    var r=line.split(",");int f=Integer.parseInt(r[1]);
    String pose=String.format("%s-%03d",r[0],f);
    var image=ImageIO.read(new File("hair-"+pose+".png"));
    long delta=0,a=0,b=0,e=0,far=0;int fx=f<48?152:406;
    for(int y=264;y<394;y++)for(int x=152;x<500;x++){
     int now=image.getRGB(x,y),key=image.getRGB(x+628,y);
     delta+=Film.diff(now,key);
     if(x>=fx&&x<fx+94&&y>=322)far+=Film.diff(now,key);
     if(f==0)continue;
     int old=prev.getRGB(x,y),last=prev.getRGB(x+628,y);
     a+=Film.diff(now,old);b+=Film.diff(key,last);
     for(int k=0;k<24;k+=8)e+=Math.abs(((now>>k)&255)-((old>>k)&255)-((key>>k)&255)+((last>>k)&255));
    }
    double n=348*130*3;
    out.printf(Locale.ROOT,"%s,%s,%s,%.4f,%s,%s%n",pose,r[2],f==0?"":!r[2].equals(ref),delta/n,f==0?",,":String.format(Locale.ROOT,"%.4f,%.4f,%.4f",a/n,b/n,e/n),r[0].equals("turn")&&f%48!=0?String.format(Locale.ROOT,"%.4f",far/(94.*72*3)):"");
    ref=r[2];prev=image;
   }
  }
 }
}
