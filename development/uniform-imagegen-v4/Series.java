import java.io.*;
import javax.imageio.*;
class Series extends Check{
public static void main(String[] args)throws Exception{
load(args[0]);int[] ids={215,459,3880,2942,2947,367,397,1997,2922,2927,2932,3082,3087,3097,3432,3546};
var out=blank(1092,1160);var g=out.createGraphics();int n=0;
for(int id:ids){int x=n%2*546,y=n/2*145;int start=id==3880? -4:id<500?-1:-2;
for(int i=0;i<5;i++){int j=id+40*(start+i);var a=tile(args[0],j);int h=n<3?184:77;g.drawString(""+j,x+10,y+13);g.drawImage(a,x,y+15,x+108,y+145,74,h,186,h+136,null);x+=109;}n++;}
ImageIO.write(out,"png",new File(args[1]+".png"));}}
