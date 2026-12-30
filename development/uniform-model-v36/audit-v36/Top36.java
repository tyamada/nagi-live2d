import java.io.*;import javax.imageio.*;
class Top{
 public static void main(String[]z)throws Exception{
 for(int v:new int[]{35,36})for(String n:new String[]{"left135","right135"}){
 var d=z[0]+v+"/";var a=ImageIO.read(new File(d+"projection/"+n+".png"));var b=ImageIO.read(new File(d+"shirt-layer/"+n+".png"));int blue=0,raw=0;
 for(int y=340;y<390;y++)for(int x=n.startsWith("left")?350:525;x<(n.startsWith("left")?440:612);x++){
 int p=a.getRGB(x,y);if((p>>>24)>185&&(b.getRGB(x,y)>>>24)<128){raw++;if((p&255)>(p>>16&255)+20)blue++;}}
 System.out.println(v+" "+n+" "+raw+" "+blue);
 }}}
