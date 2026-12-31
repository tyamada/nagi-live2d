import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Bounds extends Check{
 public static void main(String[] args)throws Exception{
  var d=Path.of(args[0]);ImageIO.setUseCache(false);
  try(var out=new PrintWriter("bounds.csv")){
   out.println("id,x,y,w,h");
   for(int k=0;k<2;k++){
    var dir=k==0?d.resolve("base-body-v1/imagegen-keys-v47"):Path.of(".");
    var lines=Files.readAllLines(dir.resolve("manifest.csv"));
    for(int i=1;i<lines.size();i++){
     String f=lines.get(i).split(",")[k==0?2:4];
     if(k==1&&(f.startsWith("tiles/")||f.matches("../uniform-imagegen-v(?:[3-9]|10)/tiles/.*"))){out.println(i+",0,16,260,320");continue;}
     var a=ImageIO.read((k==1?d.resolve(f.substring(3)):dir.resolve(f)).toFile());
     int t=a.getHeight(),b=0,l=a.getWidth(),r=0;
     for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)if(ink(a.getRGB(x,y))){t=min(t,y);b=max(b,y);}
     for(int y=b-(b-t)/24;y<=b;y++)for(int x=0;x<a.getWidth();x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=max(r,x);}
     double h=b-t+1,w=h*260/320;
     out.println((k==0?-i:i)+","+((l+r-w)/2)+","+t+","+w+","+h);
    }
   }
  }
 }
}
