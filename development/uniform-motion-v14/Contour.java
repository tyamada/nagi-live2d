import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
class Contour {
 public static void main(String[] args)throws Exception {
  ImageIO.setUseCache(false);
  var old=new HashMap<String,String>();
  for(String line:Files.readAllLines(Path.of(args[0],"manifest.csv"))){
   String[] f=line.split(",");old.put(f[3],f[4]);
  }
  try(var out=new PrintWriter("contour.csv")){
   out.println("pose,view,added,removed,changedRGBA,left,top,right,bottom");
   for(String line:Files.readAllLines(Path.of("manifest.csv"))){
    String[] f=line.split(",");String p=f[3];if(!p.startsWith("art/"))continue;
    int plus=0,minus=0,n=0,l=1184,t=1586,r=-1,b=-1;
    if(!old.get(p).equals(f[4])){
     var a=ImageIO.read(new File(args[0],p));var z=ImageIO.read(new File(p));
     for(int y=0;y<1586;y++){
      int[] h=a.getRGB(0,y,1184,1,null,0,1184),k=z.getRGB(0,y,1184,1,null,0,1184);
      for(int x=0;x<1184;x++)if(h[x]!=k[x]){
       n++;l=Math.min(l,x);r=Math.max(r,x);t=Math.min(y,t);b=y;
       if((h[x]>>>24)==0&&(k[x]>>>24)>0)plus++;
       if((k[x]>>>24)==0&&(h[x]>>>24)>0)minus++;
      }
     }
    }
    out.println(f[0]+","+f[2]+","+plus+","+minus+","+n+","+(n==0?",,,":l+","+t+","+r+","+b));
   }
  }
 }
}
