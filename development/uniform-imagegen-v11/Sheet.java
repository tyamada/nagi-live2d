import java.io.*;
import javax.imageio.*;
class Sheet extends Check{
 static int[] frames={36,37,38,39,40,41,42,52,53,54,55,56};
 public static void main(String[] args)throws Exception{
 String d=args[0];load(d);System.setProperty("prior","true");
 var a=blank(1200,1080);var g=a.createGraphics();int n=0;
 for(int f:frames){
 int i=526+(f-38)*40;
 for(int j:new int[]{-(i/5+1),i}){
 int x=n%4*300,y=n/4*180;
 g.drawImage(tile(d,j),x,y,x+300,y+180,0,34,180,142,null);n++;
 }}g.dispose();ImageIO.write(a,"png",new File("ref.png"));}}
