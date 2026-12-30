import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
class CheckAlpha{
 public static void main(String[] args)throws Exception{
 try(var w=new PrintWriter("alpha.csv")){
 w.println("frame,alphaDifferencePixels,visiblePixels");
 int j=0;
 for(String line:Files.readAllLines(Path.of("front.txt"))){
 String id=line.split(" ")[0];var a=ImageIO.read(Path.of(args[0],"frames",id+".png").toFile());var b=ImageIO.read(Path.of("frames",id+".png").toFile());
 int m=0,n=0;
 for(int y=0;y<a.getHeight();y++){
 var x=a.getRGB(0,y,1184,1,null,0,1184);var z=b.getRGB(0,y,1184,1,null,0,1184);
 for(int i=0;i<1184;i++){if(((x[i]^z[i])>>>24)!=0)m++;if(z[i]<0)n++;}
 }
 w.println(id+","+m+","+n);if(m>0||n==0)throw new Error(id+" "+m);j++;
 }System.out.println(j);
 }}
}
