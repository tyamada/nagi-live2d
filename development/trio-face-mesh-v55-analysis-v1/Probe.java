import javax.imageio.*;
import java.io.*;
import java.nio.file.*;
import java.awt.image.*;
import static java.lang.Math.*;
class Probe{
 static BufferedImage a,b;
 static double cost(int x0,int x1,int y0,int y1,double dx,double dy){
  double sum=0,n=0;
  for(int y=y0;y<y1;y++)for(int x=x0;x<x1;x++){
   int c=a.getRGB(x,y);if((c>>>24)<250)continue;
   int d=b.getRGB((int)(496.25+1.08*(x-259.5)+dx),(int)(400.5+1.08*(y-230.5)+dy));
   for(int i=0;i<24;i+=8)sum+=abs((c>>i&255)-(d>>i&255));n++;
  }
  return sum/(3*n);
 }
 public static void main(String[] args)throws Exception{
  var lines=Files.readAllLines(Path.of("controls.csv"));
  var out=new PrintWriter("alignment.csv");
  out.println("frame,yaw,region,raw,min,dx,dy");
  for(int f=0;f<97;f++){
   a=ImageIO.read(new File(String.format("refs/turn-%03d.png",f)));
   b=ImageIO.read(new File("turn"+f+".jpg"));
   double angle=Double.parseDouble(lines.get(f+1).split(",")[1]);
   int l=260+(int)round(angle*1.15);
   for(int j=0;j<4;j++){
    int x0=j==1?l:l-80,x1=j==0?l:l+80,y0=new int[]{181,181,151,218}[j],y1=new int[]{211,211,181,278}[j];
    double raw=cost(x0,x1,y0,y1,0,0),best=raw,u=0,v=0;
    for(double dx=-5;dx<=5;dx+=.5)for(double dy=-2;dy<=2;dy+=.5){
     double d=cost(x0,x1,y0,y1,dx,dy);
     if(d<best){best=d;u=dx;v=dy;}
    }
    out.printf("%d,%.5f,%s,%.3f,%.3f,%.1f,%.1f%n",f,angle,new String[]{"screenLeft","screenRight","brow","lower"}[j],raw,best,u,v);
   }
  }
  out.close();
 }
}
