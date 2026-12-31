import java.io.*;import javax.imageio.*;import java.nio.file.*;
class Zoom extends Build{
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));
 var sheet=blank(1920,560);var g=sheet.createGraphics();
 for(int i=0;i<4;i++)for(int j=0;j<2;j++){
 String p="wave-0"+(45+i);
 var a=j==0?get(p,v):fit(new File("keys/"+p+"-left45.png"),320);
 g.drawImage(a,i*480,j*280,i*480+480,j*280+280,56,16,116,90,null);}
 ImageIO.write(sheet,"png",new File("zoom.png"));}}
