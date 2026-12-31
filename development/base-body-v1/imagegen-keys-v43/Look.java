import java.nio.file.*;import javax.imageio.*;import java.io.*;
class Look extends Build{
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));
 var a=blank(720,1650);var g=a.createGraphics();
 for(int f=49;f<=59;f++){
 var p="wave-0"+f;var b=get(p,v);System.out.println(f+" "+java.util.Arrays.toString(coords(nativeArt(f))));
 int y=(f-49)*150;
 for(int j=0;j<4;j++){var z=j==0?b:fit(root.resolve("../../trio-key-art-v6/"+(j==1?"anchors/"+p:"full/"+p+(j==2?"-left45":"-left90"))+".png").toFile(),0);
 g.drawImage(z,j*180,y,(j+1)*180,y+150,48,35,168,135,null);}}
 ImageIO.write(a,"png",new File("look.png"));}}
