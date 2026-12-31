import java.io.*;
import javax.imageio.*;
import java.awt.*;
class Sheet extends Check{
 public static void main(String[] args)throws Exception{
 String d=args[0];load(d);
 for(int k=0;k<2;k++){
 var a=blank(k==0?1000:1080,k==0?900:720);var g=a.createGraphics();int n=0;
 for(int i:new int[]{526,606,1166}){
 for(int j:k==0?new int[]{-(i/5+1),i}:new int[]{i-40,i,i+40}){
 int x=k==0?n%2*500:n%3*360,y=k==0?n/2*300:n/3*240;
 g.drawImage(tile(d,j),x,y,x+(k==0?500:360),y+(k==0?300:240),20,25,220,145,null);n++;
 }}g.dispose();ImageIO.write(a,"png",new File(k==0?"ref.png":"neighbors.png"));}}}
