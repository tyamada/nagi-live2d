import java.io.*;
import javax.imageio.*;
class Idle{
 public static void main(String[] args)throws Exception{
  var a=ImageIO.read(new File(args[0],"combined-wave-000.png"));var b=ImageIO.read(new File("combined-wave-000.png"));
  int n=0,max=0,vis=0,alpha=0;
  for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++){
   int p=a.getRGB(x,y),q=b.getRGB(x,y);if(p==q)continue;n++;
   if((p>>>24)!=(q>>>24))alpha++;if((p<0)!=(q<0))vis++;
   p=Inspect.blend(-1,p);q=Inspect.blend(-1,q);
   for(int i=0;i<24;i+=8)max=Math.max(max,Math.abs((p>>i&255)-(q>>i&255)));
  }
  System.out.println("changed,alpha,threshold,whiteMax");System.out.println(n+","+alpha+","+vis+","+max);
 }
}
