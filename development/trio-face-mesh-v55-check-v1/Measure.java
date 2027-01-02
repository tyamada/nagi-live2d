import java.awt.image.*;
import java.io.*;
import javax.imageio.*;
import java.nio.file.*;
import static java.lang.Math.*;
class Measure{
 static BufferedImage a,b;
 static double score(double cx,double cy,double k,int step,int top,int bottom,boolean face){
  long sum=0,n=0;
  for(int y=top;y<bottom;y+=step)for(int x=145;x<375;x+=step){
   int c=a.getRGB(x,y),alpha=c>>>24;
   if(face&&alpha<250)continue;
   int d=b.getRGB((int)(cx+k*(x-259.5)),(int)(cy+k*(y-230.5)));
   for(int i=0;i<=16;i+=8)sum+=abs(((c>>i&255)*alpha+255*(255-alpha)+127)/255-(d>>i&255));
   n++;
  }
  return sum/(3.*n);
 }
 public static void main(String[] args)throws Exception{
  var out=new PrintWriter("viewer.csv");
  out.println("motion,frame,startMs,endMs,faceMAE,eyeBandMAE,mouthBandMAE");
  double cx=495.5,cy=400,k=1.083,best=999;
  for(String m:new String[]{"turn","mouth"}){
   var times=Files.readAllLines(Path.of(m+".csv"));
   for(int f=0;f<times.size()-1;f++){
    a=ImageIO.read(new File("refs/"+m+"-"+String.format("%03d",f)+".png"));
    b=ImageIO.read(new File(m+f+".jpg"));
    if(m.equals("turn")&&f==0){
     for(double u=494;u<=497;u+=.25)for(double v=398;v<=402;v+=.25)for(double z=1.07;z<1.1;z+=.001){
      double d=score(u,v,z,3,60,310,false);
      if(d<best){best=d;cx=u;cy=v;k=z;}
     }
     System.out.println(cx+" "+cy+" "+k);
    }
    out.printf("%s,%s,%.5f,%.5f,%.5f%n",m,times.get(f+1),score(cx,cy,k,1,0,462,true),score(cx,cy,k,1,181,211,true),score(cx,cy,k,1,240,278,true));
   }
  }
  out.close();
 }
}
