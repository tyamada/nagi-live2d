import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
import java.util.*;
import java.nio.file.*;
class Cloth {
 static int col(BufferedImage im,int x,int y){return im.getRGB(x,y)&0xffffff;}
 static BufferedImage norm(BufferedImage im,int x,int t,int h){
  BufferedImage out=new BufferedImage(400,740,1);var g=out.createGraphics();g.setColor(Color.white);g.fillRect(0,0,400,740);
  double s=720./h;g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.translate(200-x*s,10-t*s);g.scale(s,s);g.drawImage(im,0,0,null);g.dispose();return out;
 }
 static boolean dark(BufferedImage a,int x,int y){
  int c=col(a,x,y+10);return (c>>16)<120&&((c>>8)&255)<115&&(c&255)<155;
 }
 static int edge(BufferedImage a,int x,int dir){
  if(dir==1){
   for(int y=480;y>350;y--)if(dark(a,x,y)&&dark(a,x,y-1))return y;
   return -1;
  }
  for(int y=350;y>190&&y<490;y+=dir)if(!dark(a,x,y)&&!dark(a,x,y+dir))return y-dir;
  return -1;
 }
 static int side(BufferedImage a,int y,int dir){
  for(int x=200;x>40&&x<360;x+=dir)if(!dark(a,x,y)&&!dark(a,x+dir,y))return x-dir;
  return -1;
 }
 static int mid(int[] a){Arrays.sort(a);return a[a.length/2];}
 static int height(BufferedImage a,int x,int d){
  int[] ys=new int[11];for(int i=0;i<11;i++)ys[i]=edge(a,x+i-5,d);
  return mid(ys);
 }
 static void measure(BufferedImage a,String key,String source,PrintWriter w){
  int l=side(a,350,-1),r=side(a,350,1),x=(l+r)/2;
  int top=height(a,x,-1),hem=height(a,x,1),len=hem-top;
  int[] widths=new int[3];int i=0;
  for(double t:new double[]{.04,.50,.90}){
   int y=top+(int)Math.round(t*len);widths[i++]=side(a,y,1)-side(a,y,-1)+1;
  }
  int low=top+(int)Math.round(.9*len);
  x=(side(a,low,1)+side(a,low,-1))/2;
  int offset=(int)(widths[2]*.40);
  double sag=hem-.5*(height(a,x-offset,1)+height(a,x+offset,1));
  if(top<195||hem<355||len<95||len>210||widths[0]<60||widths[2]>210)throw new Error(key+" "+source+" "+top+" "+hem+" "+sag);
  if(key.startsWith("bow")){w.println(key+","+source+","+top+","+hem+","+len+",,");return;}
  w.println(key+","+source+","+top+","+hem+","+len+","+widths[2]+","+sag);
 }
 public static void main(String[] args)throws Exception{
  var picks=Arrays.asList("wave-013","wave-041","explain-023","bow-040");
  var out=new BufferedImage(1440,1440,1);var g=out.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  try(var w=new PrintWriter("samples.csv")){
   w.println("pose,source,bandY,hemY,length,width90,sag");
   for(String row:Files.readAllLines(Path.of("../Common3/head.csv"))){
    String[] r=row.split(",");if(!r[2].equals("body")||r[3].equals("before"))continue;
    boolean art=r[3].equals("art");String id=r[0];
    var raw=ImageIO.read((art?Path.of(args[0],"trio-key-art-v6/full/"+id+"-front.png"):Path.of("../Common3/front",id+".png")).toFile());
    int t=Integer.parseInt(r[4]);var im=norm(raw,Integer.parseInt(r[6]),t,Integer.parseInt(r[5])-t);
    measure(im,id,art?"art":"v3",w);
    int j=picks.indexOf(id);if(j<0)continue;
    int x=j%2*720+(art?0:360),y=j/2*720;
    g.setColor(new Color(0x162b43));g.fillRect(x,y,360,720);
    g.setColor(Color.white);g.setFont(new Font("SansSerif",1,18));g.drawString(id+"    "+(art?"ART":"Common v3"),x+14,y+25);
    g.drawImage(im,x,y+36,x+358,y+718,111,116,290,457,null);
    for(int h=125;h<=425;h+=25){
     int v=y+36+2*(h-106);
     g.setColor(new Color(25,129,145,70));g.drawLine(x,v,x+357,v);
     g.setColor(new Color(21,66,84));g.setFont(new Font("SansSerif",1,12));g.drawString(""+h,x+3,v-1);
    }
   }
  }
  g.dispose();ImageIO.write(out,"png",new File("comparison.png"));
 }
}
