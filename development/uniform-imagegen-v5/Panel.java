import java.io.*;
import javax.imageio.*;
class Panel extends Check{
public static void main(String[] args)throws Exception{
load(args[0]);var out=blank(1400,1240);var g=out.createGraphics();int n=0;
for(int id:new int[]{2847,3042,2853,2873}){
for(int j=0;j<5;j++){
int i=id+j*40,x=j*280,y=n*310;
g.drawString(""+i,x+90,y+15);
for(int k=0;k<2;k++){
var a=tile(args[0],k==0?-(i+4)/5:i);int t=n<2?67:0,c=n<2?130:center(a);
g.drawImage(a,x+k*140,y+20,x+k*140+140,y+250,c-67,t,c+67,t+218,null);
}}n++;}
ImageIO.write(out,"png",new File(args[1]+".png"));}}
