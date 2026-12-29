import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.*;
class Verify19 {
 public static void main(String[] args)throws Exception{
 var img=ImageIO.read(new java.io.File("layers.png"));
 var colors=new HashMap<String,Integer>();
 for(var s:Files.readAllLines(Path.of("../hair-model-v60/locks.csv"))){
 var a=s.split(",");if(a[1].startsWith("B"))colors.put(a[0]+a[1],Integer.decode(a[2]));}
 var counts=new TreeMap<String,Integer>();
 for(var s:Files.readAllLines(Path.of("bands.csv"))){
 var a=s.split(",");if(!a[7].equals("1"))continue;
 int x=963+Integer.parseInt(a[2])-339,y=84+(a[0].equals("left90")?2:3)*735+Integer.parseInt(a[1])-69;
 var rgb=img.getRGB(x,y)&0xffffff;
 counts.merge(a[0]+(rgb==colors.get(a[0]+a[3])?" ok":rgb==0xeef2f5?" background":" other"),1,Integer::sum);}
 System.out.println(counts);
 }
}