import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
class Register{
 static double iris(BufferedImage im,int x0){
  int n=0,sum=0;
  for(int x=x0-31;x<=x0+31;x++)for(int y=350;y<388;y++){
   int c=im.getRGB(x,y),r=c>>16&255,g=c>>8&255,b=c&255;
   if(b-r>15&&b-g>14&&b>60){n++;sum+=x;}
  }
  return sum/(double)n;
 }
 static double chin(BufferedImage im,int x0){
  for(int y=581;y>538;y--){
   int n=0,sum=0;
   for(int x=x0-42;x<=x0+42;x++){
    int c=im.getRGB(x,y),r=c>>16&255,g=c>>8&255,b=c&255;
    if(r>221&&g>182&&r-b>18){n++;sum+=x;}
   }
   if(n>=4)return sum/(double)n;
  }
  throw new Error("chin");
 }
 public static void main(String[] args)throws Exception{
  try(var out=new PrintWriter("registration.csv")){
   out.println("edition,version,chin,refChin,left,right,refLeft,refRight,rawCenterGap,chinAlignedCenterGap,alignedEyeMAE");
   for(String sub:new String[]{"","free/"})for(int v=17;v<=18;v++){
    var im=ImageIO.read(new File((v==17?args[0]+"/":"")+sub+"turn-060.png"));
    double a=chin(im,370),b=chin(im,v==17?1060:1000)-628,l=iris(im,293),r=iris(im,445),L=iris(im,v==17?992:932)-628,R=iris(im,v==17?1144:1084)-628;
    int total=0;
    for(int x=186;x<466;x++)for(int y=316;y<394;y++){
     total+=Film.diff(im.getRGB(x,y),im.getRGB(x+628+(int)Math.round(b-a),y));
    }
    double gap=(L+R-l-r)/2;
    out.printf(java.util.Locale.ROOT,"%s,%d,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.3f%n",sub.isEmpty()?"full":"free",v,a,b,l,r,L,R,gap,gap-b+a,total/(280.*78*3));
   }
  }
 }
}
