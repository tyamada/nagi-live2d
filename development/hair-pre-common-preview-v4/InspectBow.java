import javax.imageio.ImageIO;
import java.awt.image.*;
import java.io.*;
class InspectBow extends Angle{
 public static void main(String[] args)throws Exception{
  String v="right90";init(v);Update.init(v);Temple.initFit(v);
  var blank=new BufferedImage(ww,H,2);
  out("wave-000",blank);
  for(int i=0;i<=80;i++){
   String id=String.format("bow-%03d",i);
   showUnderpaint=args[0].equals("old");
   out(id,blank);
   ImageIO.write(canvas.getSubimage(290,48,700,540),"png",new File(args[0]+"/"+id+".png"));
  }
 }
}
