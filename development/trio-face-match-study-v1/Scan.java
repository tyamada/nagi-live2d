import java.awt.image.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Scan extends FacePlate{
 public static void main(String[] a)throws Exception{
  System.out.println("pose,view,top,span");
  for(String row:Files.readAllLines(Path.of("sources.csv")).subList(1,769)){
   var c=row.split(",");String id=c[0]+"-"+c[1];
   var im=ImageIO.read(Path.of(a[0],"trio-key-art-v6","full",id+".png").toFile());
   int w=im.getWidth(),h=im.getHeight(),top=0,l=w,r=0;
   while(top<h){int n=0;for(int i=0;i<w;i++)if(Audit.dark(im.getRGB(i,top)))n++;if(n>5)break;top++;}
   for(int y=top;y<h&&y-top<max(8,.61*(r-l));y++)for(int x=0;x<w;x++)if(Audit.dark(im.getRGB(x,y))){l=min(l,x);r=max(r,x);}
   System.out.println(c[0]+","+c[1]+","+top+","+(r-l));
  }
 }
}
