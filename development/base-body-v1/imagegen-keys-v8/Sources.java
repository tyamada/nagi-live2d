import java.io.*;import java.nio.file.*;import javax.imageio.*;
class Sources extends Build{
 public static void main(String[] a)throws Exception{
 root=Path.of(a[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));
 var s=blank(1280,900);var g=s.createGraphics();int i=0;
 for(String p:"013 026 032 033 034".split(" ")){int j=0;
 for(String v:"front left45 left90 left135 back right135 right90 right45".split(" ")){
 var b=get("wave-"+p,v);g.drawImage(b,160*j,i*150,160*j+160,i*150+150,50,40,210,190,null);
 if(p.equals("033"))g.drawImage(fit(root.resolve("../../trio-key-art-v6/full/wave-033-"+v+".png").toFile(),0),160*j,750,160*j+160,900,50,40,210,190,null);
 j++;}i++;}ImageIO.write(s,"png",new File("ref.png"));}}
