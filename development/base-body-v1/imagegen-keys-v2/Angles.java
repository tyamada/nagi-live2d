import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
class Angles extends Inspect{
public static void main(String[] args)throws Exception{
var k=Path.of(args[0]); var rows=Files.readAllLines(k.resolve("manifest.csv"));var a=blank(1200,1200);var g=a.createGraphics();int i=0;
for(String p:"wave-035/back wave-035/left135 wave-039/right45 wave-039/back wave-039/left135 wave-039/left45 explain-026/right90 explain-035/right90 explain-056/right90".split(" ")){
for(String l:rows)if(l.startsWith(p.replace("/",",")+",")){
var f=k.resolve(l.split(",")[2]).toFile();System.out.println(p+" "+ImageIO.read(f).getWidth()+" "+ImageIO.read(f).getHeight());
int x=i%3*400,y=i/3*400;
for(int j=0;j<2;j++){var b=fit(j==0?f:k.resolve("../../trio-key-art-v6/full/"+p.replace("/","-")+".png").toFile(),j==0?320:0);g.drawImage(b,x+j*200,y+40,x+j*200+200,y+360,30,0,230,320,null);}i++;}}
ImageIO.write(a,"png",new File("angles.png"));}}
