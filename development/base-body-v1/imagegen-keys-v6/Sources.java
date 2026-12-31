import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
class Sources extends Inspect{
 static String[] names="wave-032 wave-033 wave-034 wave-035 explain-013 explain-014 explain-015 explain-016".split(" ");
 public static void main(String[] args)throws Exception{
 var k=Path.of(args[0]);var a=blank(1040,1280);var g=a.createGraphics();int i=0;
 for(String p:names){
 int x=i%4*260,y=i/4*640;
 var r=Files.readAllLines(k.resolve("manifest.csv")).stream().filter(l->l.startsWith(p+",right90,")).findFirst().get().split(",");
 for(int j=0;j<3;j++){var b=fit(j==0?k.resolve(r[2]).toFile():k.resolve("../../trio-key-art-v6/"+(j==1?"full/"+p+"-right90":"anchors/"+p)+".png").toFile(),j==0?320:0);
 if(j==0)g.drawImage(b,x,y,null);else g.drawImage(b,x+(j-1)*130,y+320,x+j*130,y+640,35,0,225,320,null);}
 i++;} ImageIO.write(a,"png",new File("ref.png"));}}
