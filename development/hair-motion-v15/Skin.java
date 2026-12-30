import java.io.*;
import java.awt.image.*;
import javax.imageio.*;
class Skin{
 public static void main(String[] args)throws Exception{
  System.out.println("version,frame,side,crownBasePixels,armChanged,torsoRows,rearBeyondRows,meanRearProjectionPx");
  for(String v:new String[]{args[0]+"/hair-motion-v14/",""})for(int frame:new int[]{16,28,40,56,64})for(String side:new String[]{"left90","right90"}){
   String file=String.format("bow-%03d-%s.png",frame,side);
   var im=ImageIO.read(new File(v+"art/"+file));var b=ImageIO.read(new File(args[0]+"/base-body-v1/motion-v5/art/"+file));
   int top=999,open=0,arm=0,n=0,ext=0,sum=0;
   for(int y=0;y<850;y++){
    int a=-1,c=-1;
    for(int j=0;j<1184;j++){
     int x=side.equals("left90")?j:1183-j;
     int base=b.getRGB(x,y),pic=im.getRGB(x,y);
     if((pic>>>24)>160)c=j;
     if((base>>>24)<245)continue;
     a=j;top=Math.min(top,y);
     if(y<top+54&&pic==base)open++;
     int r=base>>16&255,g=base>>8&255,bl=base&255;
     if(y>370&&y<570&&(r>150&&r-g>62&&g-bl<45||bl>120&&bl-r>60)&&pic!=base)arm++;
    }
    if(y>=455&&y<=610&&a>=0){n++;if(c>a+2){ext++;sum+=c-a;}}
   }
   System.out.println((v.isEmpty()?15:14)+","+frame+","+side+","+open+","+arm+","+n+","+ext+","+(sum/(double)Math.max(ext,1)));
  }
 }
}
