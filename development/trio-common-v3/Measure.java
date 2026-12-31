import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
import java.util.*;
class Measure extends Wardrobe {
 static PrintWriter eyes;
 static boolean iris(int c){return switch(c){case 0xff372f43,0xfffffafa,0xff302741,0xff5c598e,0xffa09dd5->true;default->false;};}
 static void test(BufferedImage base)throws Exception{
  BufferedImage bare=new BufferedImage(592,794,1);
  var g=bare.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(base,0,0,592,793,null);g.dispose();
  var old=ImageIO.read(new File("../Common2/front/"+id+".png"));
  var now=ImageIO.read(new File("front/"+id+".png"));
  for(String s:sides){
   V c=proj(p("Eye."+s));int n=0,b=0,a=0;
   for(int y=(int)c.y()-17;y<=c.y()+17;y++)for(int x=(int)c.x()-28;x<=c.x()+28;x++){
    if(!iris(rgb[y*W+x]))continue;
    n++;int k=bare.getRGB(x/2,y/2);
    if(old.getRGB(x/2,y/2)==k)b++;
    if(now.getRGB(x/2,y/2)==k)a++;
   }
   if(n==0)throw new Error(id);
   eyes.printf("%s,%s,%d,%d,%d,%.6f,%.6f%n",id,s,n,b,a,1.*b/n,1.*a/n);
  }
 }
 static boolean skin(int c){int r=c>>16&255,g=c>>8&255;return r>170&&r-g>7&&g>100;}
 public static void main(String[] a)throws Exception{
  var ids=new ArrayList<String>();ids.add(a[0]);ids.add("front");
  for(int i=0;i<97;i++)ids.add(String.format("turn-%03d",i));
  eyes=new PrintWriter("eyes.csv");eyes.println("pose,eye,samples,before,after,ratio2,ratio3");
  Wardrobe.main(ids.toArray(new String[0]));eyes.close();
  try(var w=new PrintWriter("width.csv")){
   w.println("pose,source,heightRatio,skinSpanPer100");
   for(String line:Files.readAllLines(Path.of("head.csv"))){
    var t=line.split(",");if(!t[0].startsWith("mouth"))continue;
    int top=Integer.parseInt(t[4]),x=Integer.parseInt(t[6]),size=Integer.parseInt(t[7]);
    var im=ImageIO.read((t[3].equals("art")?Path.of(a[1],"full",t[0]+"-front.png"):Path.of(t[3].equals("before")?"../Common2/front":"front",t[0]+".png")).toFile());
    for(double h:new double[]{.79,.84,.89,.94,1.0}){
     double sum=0;
     for(int j=-2;j<=2;j++){
      int y=top+(int)Math.round(size*(h+j*.005)),l=x,r=x;
      for(int u=x-size*35/100;u<=x+size*35/100;u++)if(skin(Heads.col(im,u,y))){l=Math.min(l,u);r=Math.max(r,u);}
      sum+=(r-l+1)*20./size;
     }
     w.printf("%s,%s,%.2f,%.4f%n",t[0],t[3],h,sum);
    }
   }
  }
 }
}
