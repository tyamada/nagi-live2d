import java.io.*;
import javax.imageio.*;
class Panel extends Check{
 static int[] ids={2913,2953};
 public static void main(String[] args)throws Exception{
 load(args[0]);var out=blank(1080,600);var g=out.createGraphics();
 for(int j=0;j<3;j++){
 int id=2873+j*40,c=new int[]{135,134,169}[j],h=j==0?64:66;
 var a=tile(args[0],id);var b=tile(args[0],-(id+4)/5);
 int x=360*j;g.drawString("F"+(16+12*j),x+160,18);
 g.drawImage(b,x,26,x+180,266,c-70,0,c+50,160,null);
 g.drawImage(a,x+180,26,x+360,266,c-70,0,c+50,160,null);
 g.drawImage(a,x,275,x+360,595,c-23,h-13,c+22,h+27,null);}
 ImageIO.write(out,"png",new File(args[1]+".png"));}}
