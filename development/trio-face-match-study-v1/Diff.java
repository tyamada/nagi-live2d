import java.nio.file.*;
import javax.imageio.ImageIO;
class Diff extends FacePlate{
 public static void main(String[] a)throws Exception{
  System.out.println("view,frame,topMAE,lowerMAE");
  for(String v:"front left45 right45 left90 right90".split(" ")){
   var ref=norm(ImageIO.read(Path.of(a[0],"trio-key-art-v6","full","mouth-053-"+v+".png").toFile()));
   for(String f:"028 036 045 048 053".split(" ")){
    var im=norm(ImageIO.read(Path.of(a[0],"trio-key-art-v6","full","mouth-"+f+"-"+v+".png").toFile()));
    long hi=0,lo=0;
    for(int y=0;y<180;y++)for(int x=0;x<200;x++)for(int k=0;k<=16;k+=8){
     int val=Math.abs((im.getRGB(x,y)>>k&255)-(ref.getRGB(x,y)>>k&255));
     if(y<130)hi+=val;else lo+=val;
    }
    System.out.printf(java.util.Locale.ROOT,"%s,%s,%.3f,%.3f%n",v,f,hi/78000.,lo/30000.);
   }
  }
 }
}
