import java.io.*;
import javax.imageio.*;
class Panel extends Check{
 static int[] ids={367,397,1997,2922,2932,2942,3087,3097,3432,3546,2913,2953};
public static void main(String[] args)throws Exception{
load(args[0]);var out=blank(1200,1080);var g=out.createGraphics();int n=0;
for(int id:ids){int x=n%2*600,y=n/2*180;
for(int j=0;j<4;j++){int i=id-40+40*(j/2);
var a=tile(args[0],j%2==0?-(i+4)/5:i);int t=id%5==3?0:id%5==1?30:56,c=id%5==3?center(a):130;
g.drawString((j%2==0?"body ":"")+i,x+40,y+14);g.drawImage(a,x,y+17,x+150,y+180,c-75,t,c+75,t+163,null);x+=150;}n++;}
ImageIO.write(out,"png",new File(args[1]+".png"));}}
