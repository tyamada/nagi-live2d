import javax.imageio.*;
import java.io.*;
class Detail{
 public static void main(String[] args)throws Exception{
  try(var csv=new PrintWriter("detail.csv")){
   csv.println("model,frame,region,mae,redDelta,greenDelta,blueDelta");
   for(String k:new String[]{"v5","v6"})for(int frame:new int[]{24,72}){
    var img=ImageIO.read(new File((k.equals("v5")?args[0]+"/":"")+"turn-0"+frame+".png"));
    int[] sum=new int[3];int n=0,err=0;
    for(int y=frame==72?477:398;y<(frame==72?499:457);y++)for(int x=frame==72?382:180;x<(frame==72?458:261);x++){
     for(int i=0;i<3;i++){
      int shift=16-8*i,d=(img.getRGB(x,y)>>shift&255)-(img.getRGB(x+628,y)>>shift&255);
      sum[i]+=d;err+=Math.abs(d);
     }
     n++;
    }
    csv.printf(java.util.Locale.ROOT,"%s,%d,%s,%.5f,%.5f,%.5f,%.5f%n",k,frame,frame==72?"lips":"nose",err/(3.*n),sum[0]*1./n,sum[1]*1./n,sum[2]*1./n);
   }
  }
 }
}
