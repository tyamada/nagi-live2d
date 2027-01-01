import javax.imageio.*;
import java.io.*;
class Lip{
 public static void main(String[] args)throws Exception{
  try(var csv=new PrintWriter("lip72.csv")){
   csv.println("model,centerX,centerY,width,height");
   for(String k:new String[]{"v6","v7","reference"}){
    var img=ImageIO.read(new File((k.equals("v6")?args[0]+"/":"")+"turn-072.png"));
    int off=k.equals("reference")?628:0;
    int l=500,t=500,r=0,b=0;
    for(int y=477;y<499;y++)for(int x=361;x<452;x++){
     int c=img.getRGB(off+x,y);
     if((c>>8&255)<180&&(c>>16&255)>45){
      l=Math.min(x,l);t=Math.min(y,t);r=Math.max(x,r);b=Math.max(y,b);
     }
    }
    csv.println(k+","+(260+(l+r-652)/4.)+","+(60+(t+b-188)/4.)+","+(r-l+1)/2.+","+(b-t+1)/2.);
   }
  }
 }
}
