import java.io.*;
import java.awt.*;
import javax.imageio.*;
class Compare extends Check{
 public static void main(String[] args)throws Exception{
 String d=args[0];load(d);var im=blank(900,1000);var g=im.createGraphics();int row=0;
 for(int id:new int[]{1311,591,631,2711,541}){
 int x=0,y=200*row++;
 for(String mode:new String[]{"v47","v8","v9"}){
 System.setProperty("prior",""+mode.equals("v8"));
 var a=tile(d,mode.equals("v47")?-(id/5+1):id);
 g.drawImage(a,x,y+18,x+300,y+200,49,45,224,151,null);
 g.setColor(Color.DARK_GRAY);g.drawString(id+"   "+mode,x+10,y+14);x+=300;}
 }g.dispose();ImageIO.write(im,"png",new File("compare.png"));}}
