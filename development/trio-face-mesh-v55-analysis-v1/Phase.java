import java.io.*;
import javax.imageio.*;
import java.nio.file.*;
import static java.lang.Math.*;
class Phase{
 static double lum(int c){return .2126*(c>>16&255)+.7152*(c>>8&255)+.0722*(c&255);}
 public static void main(String[] args)throws Exception{
  var out=new PrintWriter("phase.csv");
  out.println("scale,x,y,fitX,fitY,nearestX,nearestY,RminusB,luminance,margin,bilinearY,localMin,localMax,quarterShiftHits,nearest,bilinear,original");
  for(String line:Files.readAllLines(Path.of("viewer-gap.csv")).subList(1,295)){
   var r=line.split(",");int x=Integer.parseInt(r[3]),y=Integer.parseInt(r[4]);

   double k=Double.parseDouble(r[0]),u=Double.parseDouble(r[1])+k*(x-250),v=Double.parseDouble(r[2])+k*(y-349);
   var b=ImageIO.read(new File("zoom"+(k<2?1:k<3?2:3)+".jpg"));
   int i=(int)round(u),j=(int)round(v),c=b.getRGB(i,j),hits=0;
   double lo=255,hi=0,avg=0,rb=0;
   for(int t=-1;t<=1;t++)for(int h=-1;h<=1;h++){
    double l=lum(b.getRGB(i+t,j+h));lo=min(lo,l);hi=max(hi,l);
    int z=b.getRGB(i+t,j+h);rb+=((z>>16&255)-(z&255))*max(0,1-abs(i+t-u))*max(0,1-abs(j+h-v));
    avg+=l*max(0,1-abs(i+t-u))*max(0,1-abs(j+h-v));
    if(Corner.skin(b.getRGB((int)round(u+t*.25),(int)round(v+h*.25))))hits++;
   }
   out.printf("%.3f,%d,%d,%.3f,%.3f,%d,%d,%d,%.3f,%.3f,%.3f,%.3f,%.3f,%d,%s,%s,%s%n",k,x,y,u,v,i,j,(c>>16&255)-(c&255),lum(c),lum(c)-180,avg,lo,hi,hits,Corner.skin(c),avg>180&&rb>8,r[11]);
  }
  out.close();
 }
}
