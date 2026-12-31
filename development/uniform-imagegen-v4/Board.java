import java.io.*;
import javax.imageio.*;
class Board extends Check{
public static void main(String[] args)throws Exception{
load(args[0]);int[] ids={215,255,295,335,459,1179,1299,3880,2942,2947,367,397,1997,2922,2927,2932,3082,3087,3097,3432,3546,2073,2473,2893,2993};
var out=blank(1100,1350);var g=out.createGraphics();int n=0;
for(int id:ids){int x=n%5*220,y=n/5*270;g.drawString(""+id,x+10,y+14);
for(int i=0;i<2;i++){var a=tile(args[0],i==0?-((id+4)/5):id);g.drawImage(a,x+i*110,y+18,x+i*110+110,y+268,60,0,200,320,null);}n++;}
ImageIO.write(out,"png",new File(args[1]+".png"));}}
