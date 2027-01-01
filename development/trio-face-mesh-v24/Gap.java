import javax.imageio.ImageIO;
import java.io.*;
class Gap {
 public static void main(String[] args)throws Exception{
  try(var out=new PrintWriter("gap.csv");var mask=new PrintWriter("gap-locations.csv")){
   mask.println("edition,version,source,x,y");
   out.println("edition,version,brightPixels,referenceBrightPixels,maxBrightRun,referenceMaxRun");
   for(String sub:new String[]{"","free/"})for(int ver=23;ver<=24;ver++){
    var im=ImageIO.read(new File((ver==23?args[0]+"/":"")+sub+"hair-turn-072.png"));
    int[] area=new int[2],width=new int[2];
    for(int j=0;j<2;j++)for(int y=346;y<=352;y++){
     int run=0;
     for(int x=244;x<=257;x++){
      int c=im.getRGB(x+j*628,y);
      if(Eyes.luma(c)>180 && (c>>16&255)>(c&255)+8){
       mask.println((sub.isEmpty()?"full":"free")+","+ver+","+(j==0?"mesh":"reference")+","+x+","+y);
       area[j]++;width[j]=Math.max(width[j],++run);
      }else run=0;
     }
    }
    out.println((sub.isEmpty()?"full":"free")+","+ver+","+area[0]+","+area[1]+","+width[0]+","+width[1]);
   }
  }
 }
}
