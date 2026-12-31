import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.*;
class Continuity extends Check{
 static int left(BufferedImage a){
 int l=260;for(int y=43;y<127;y++)l=Math.min(l,profile(a,y)[0]);return l;
 }
 public static void main(String[]args)throws Exception{
 String d=args[0];load(d);var im=blank(1200,810);var g=im.createGraphics();int row=0;
 try(var o=new PrintWriter("reach.csv")){
 o.println("id,pose,bodyLeft,v10Left,v11Left,bodyStep,v10Step,v11Step");
 for(int id:new int[]{36,52}){
 int[] prev=null;
 for(int f=id;f<=(id==36?42:56);f++){int j=526+(f-38)*40;
 System.setProperty("prior","true");var old=tile(d,j);System.setProperty("prior","false");var z=tile(d,j);var ref=tile(d,-(j/5+1));
 int[] q={left(ref),left(old),left(z)};
 o.print(j+","+u[j].split(",")[2]);
 for(int v:q)o.print(","+v);
 for(int t=0;t<3;t++)o.print(","+(prev==null?"":Integer.toString(q[t]-prev[t])));
 o.println();prev=q;
 int x=row%4*300,y=row/4*270;
 g.setColor(Color.black);g.drawString(u[j].split(",")[2]+"  v47 / v11",x+12,y+15);
 g.drawImage(ref,x,y+20,x+300,y+140,5,36,205,116,null);
 g.drawImage(z,x,y+145,x+300,y+265,5,36,205,116,null);
 row++;}
 }}g.dispose();ImageIO.write(im,"png",new File("sequence.png"));}}
