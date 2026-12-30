import java.io.*;import javax.imageio.*;
class Points{
public static void main(String[] args)throws Exception{
 for(String k:args){
 var im=ImageIO.read(new File(k+".png"));
 for(int x0:new int[]{6,452}){
 int sx=0,sy=0,n=0,xmin=999,xmax=0;
 for(int x=0;x<440;x++)for(int y=0;y<640;y++){
 int v=im.getRGB(x+x0,y+52);int r=v>>16&255,g=v>>8&255,b=v&255;
 boolean hit=r>160&&r-b>27&&g-b>4&&x<168&&y>70&&y<310;
 if(k.startsWith("shift"))hit=y>52&&y<62&&b<155;
 if(hit){sx+=x;sy+=y;n++;xmin=Math.min(xmin,x);xmax=Math.max(xmax,x);}
 }
 System.out.println(k+" "+x0+" "+n+" "+(sx*1./n)+" "+(sy*1./n)+" "+xmin+"-"+xmax);
 }
 }
}}
