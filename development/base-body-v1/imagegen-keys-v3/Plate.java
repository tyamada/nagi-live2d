import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
class Plate extends Inspect{
 static String[] names="wave-032 wave-033 wave-034 wave-035 wave-036 explain-014 explain-015 explain-016 explain-017 explain-018 explain-023 explain-024 explain-025 explain-026 explain-027".split(" ");
 public static void main(String[] args)throws Exception{
 var k=Path.of(args[0]);var a=blank(1100,1200);var g=a.createGraphics();int i=0;
 for(String p:names){
 String v=i<10?"right90":"front";int x=i%5*220,y=i/5*400;
 var r=Files.readAllLines(k.resolve("manifest.csv")).stream().filter(l->l.startsWith(p+","+v+",")).findFirst().get().split(",");
 for(int j=0;j<2;j++){var b=fit(j==0?k.resolve(r[2]).toFile():k.resolve("../../trio-key-art-v6/full/"+p+"-"+v+".png").toFile(),j==0?320:0);
 g.drawImage(b,x,y+j*200,x+220,y+j*200+200,20,0,240,200,null);}
 i++;} ImageIO.write(a,"png",new File("plate.png"));}}
