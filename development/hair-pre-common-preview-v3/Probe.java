import java.awt.image.*;
import java.util.*;
class Probe extends Angle{
 public static void main(String[] args)throws Exception{
  String v="right90";init(v);Update.init(v);Temple.initFit(v);
  var blank=new BufferedImage(ww,H,2);
  out("wave-000",blank);
  out("bow-040",blank);int[] a=canvas.getRGB(0,0,ww,H,null,0,ww);
  showUnderpaint=false;out("bow-040",blank);
  int count=0,x0=ww,x1=0,y0=H,y1=0;
  for(int j=0;j<a.length;j++)if(a[j]!=canvas.getRGB(j%ww,j/ww)){
   count++;x0=Math.min(x0,j%ww);x1=Math.max(x1,j%ww);y0=Math.min(y0,j/ww);y1=Math.max(y1,j/ww);
  }
  System.out.printf("right90 F40 underpaint %d x%d..%d y%d..%d%n",count,x0,x1,y0,y1);
 }
}
