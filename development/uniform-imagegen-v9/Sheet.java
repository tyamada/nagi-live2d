import java.io.*;import java.awt.*;import javax.imageio.*;
class Sheet extends Check{
 public static void main(String[] args)throws Exception{
 String d=args[0];load(d);var im=blank(1200,900);var g=im.createGraphics();int j=0;
 for(int i:new int[]{1311,591,631,2711,1481,646,576,651}){
 for(int id:new int[]{-(i/5+1),i}){
 var a=tile(d,id);int x=j%4*300,y=j/4*225;g.drawImage(a,x,y,x+300,y+225,30,10,230,160,null);j++;
 }}g.dispose();ImageIO.write(im,"png",new File("reference.png"));
 }}
